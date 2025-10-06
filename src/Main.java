import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.net.InetAddress;
import java.util.Arrays;

public class Main {
    private JFrame frame;
    private JTextArea outputArea;
    private JTextField inputField;
    private JLabel promptLabel;
    private String currentDirectory = "/home/user";
    private String username;
    private String hostname;

    public Main() {
        initializeOSData();
        initializeGUI();
    }

    private void initializeOSData() {
        // Получение имени пользователя и хоста
        username = System.getProperty("user.name");
        try {
            hostname = InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            hostname = "unknown";
        }
    }

    private void initializeGUI() {
        // Создание основного окна
        frame = new JFrame("Эмулятор - [" + username + "@" + hostname + "]");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 500);
        frame.setLayout(new BorderLayout());

        // Панель для вывода
        JPanel outputPanel = new JPanel(new BorderLayout());
        outputPanel.setBackground(Color.BLACK);

        // Область вывода
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setBackground(Color.BLACK);
        outputArea.setForeground(Color.GREEN);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        outputPanel.add(scrollPane, BorderLayout.CENTER);

        // Панель ввода
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBackground(Color.BLACK);
        inputPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Метка с приглашением
        promptLabel = new JLabel(getPrompt());
        promptLabel.setForeground(Color.GREEN);
        promptLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        promptLabel.setBackground(Color.BLACK);
        promptLabel.setOpaque(true);

        // Поле ввода
        inputField = new JTextField();
        inputField.setBackground(Color.BLACK);
        inputField.setForeground(Color.WHITE);
        inputField.setFont(new Font("Monospaced", Font.PLAIN, 12));
        inputField.setCaretColor(Color.WHITE);
        inputField.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));

        inputPanel.add(promptLabel, BorderLayout.WEST);
        inputPanel.add(inputField, BorderLayout.CENTER);

        // Добавление компонентов
        frame.add(outputPanel, BorderLayout.CENTER);
        frame.add(inputPanel, BorderLayout.SOUTH);

        // Обработчик ввода
        inputField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                processCommand(inputField.getText());
                inputField.setText("");
            }
        });

        // Приветственное сообщение
        appendOutput("Добро пожаловать в эмулятор терминала!\n");
        appendOutput("Доступные команды: ls, cd, exit\n");
        appendOutput("Введите команду:\n\n");
        appendOutput(getPrompt());

        // Фокус на поле ввода
        inputField.requestFocusInWindow();
    }

    private String getPrompt() {
        return username + "@" + hostname + ":" + currentDirectory + "$ ";
    }

    private void appendOutput(String text) {
        outputArea.append(text);
        outputArea.setCaretPosition(outputArea.getDocument().getLength());
    }

    private void processCommand(String input) {
        if (input.trim().isEmpty()) {
            appendOutput(getPrompt());
            updatePrompt();
            return;
        }

        // Парсинг команды и аргументов
        String[] parts = input.trim().split("\\s+");
        String command = parts[0];
        String[] args = Arrays.copyOfRange(parts, 1, parts.length);

        appendOutput(input + "\n");

        // Обработка команд
        switch (command) {
            case "ls":
                executeLs(args);
                break;
            case "cd":
                executeCd(args);
                break;
            case "exit":
                executeExit(args);
                break;
            default:
                appendOutput("Ошибка: неизвестная команда '" + command + "'\n");
        }

        updatePrompt();
    }

    private void updatePrompt() {
        promptLabel.setText(getPrompt());
        frame.revalidate();
    }

    private void executeLs(String[] args) {
        appendOutput("Команда: ls\n");
        appendOutput("Аргументы: " + String.join(" ", args) + "\n");

        // Заглушка для вывода файлов
        if (args.length == 0) {
            appendOutput("file1.txt  file2.txt  directory1  directory2\n");
        } else if (args.length == 1 && "-l".equals(args[0])) {
            appendOutput("total 4\n");
            appendOutput("-rw-r--r-- 1 user user  123 Jan 1 10:00 file1.txt\n");
            appendOutput("-rw-r--r-- 1 user user  456 Jan 1 10:01 file2.txt\n");
            appendOutput("drwxr-xr-x 2 user user 4096 Jan 1 10:02 directory1\n");
        } else {
            appendOutput("file1.txt  file2.txt  " + String.join(" ", args) + "\n");
        }
        appendOutput("\n");
    }

    private void executeCd(String[] args) {
        appendOutput("Команда: cd\n");

        if (args.length == 0) {
            // cd без аргументов - переход в домашнюю директорию
            currentDirectory = "/home/" + username;
            appendOutput("Переход в домашнюю директорию\n");
        } else if (args.length == 1) {
            if ("..".equals(args[0])) {
                // Обработка перехода на уровень выше
                if (!"/".equals(currentDirectory)) {
                    String[] parts = currentDirectory.split("/");
                    if (parts.length > 1) {
                        currentDirectory = String.join("/", Arrays.copyOf(parts, parts.length - 1));
                        if (currentDirectory.isEmpty()) {
                            currentDirectory = "/";
                        }
                    } else {
                        currentDirectory = "/";
                    }
                }
                appendOutput("Переход в директорию: " + currentDirectory + "\n");
            } else if (args[0].startsWith("/")) {
                // Абсолютный путь
                currentDirectory = args[0];
                appendOutput("Переход в директорию: " + currentDirectory + "\n");
            } else {
                // Относительный путь
                if ("/".equals(currentDirectory)) {
                    currentDirectory = "/" + args[0];
                } else {
                    currentDirectory = currentDirectory + "/" + args[0];
                }
                appendOutput("Переход в директорию: " + currentDirectory + "\n");
            }
        } else {
            appendOutput("Ошибка: слишком много аргументов для команды cd\n");
        }
        appendOutput("\n");
    }

    private void executeExit(String[] args) {
        appendOutput("Команда: exit\n");
        appendOutput("Аргументы: " + String.join(" ", args) + "\n");
        appendOutput("Завершение работы эмулятора...\n");

        // Завершение работы с задержкой
        Timer timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    public void show() {
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        // Демонстрация работы прототипа
        System.out.println("Запуск эмулятора терминала...");

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new Main().show();
            }
        });
    }
}