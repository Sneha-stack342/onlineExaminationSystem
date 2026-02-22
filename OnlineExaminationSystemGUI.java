import javax.swing.*;
import java.awt.*;

public class OnlineExaminationSystemGUI {

    static String username = "student";
    static String password = "1234";

    static int currentQuestion = 0;
    static int score = 0;
    static int timeLeft = 3600; // 1 hour timer (3600 seconds)

    static String[] questions = {
            "What is Java?",
            "OOP stands for?",
            "Which keyword is used for inheritance?",
            "What is JVM?",
            "Which method is entry point of Java?",
            "Which package is used for GUI?",
            "Which keyword is used to create object?",
            "Which exception occurs when dividing by zero?",
            "Which loop executes at least once?",
            "Which keyword prevents inheritance?"
    };

    static String[][] options = {
            {"Programming Language", "OS", "Database", "Browser"},
            {"Object Oriented Programming", "Open Office Project", "Order Of Processing", "None"},
            {"extends", "implement", "inherit", "super"},
            {"Java Virtual Machine", "Java Variable Machine", "Java Version Method", "None"},
            {"main()", "start()", "run()", "init()"},
            {"javax.swing", "java.io", "java.util", "java.net"},
            {"new", "create", "make", "object"},
            {"ArithmeticException", "NullPointerException", "IOException", "None"},
            {"do-while", "for", "while", "if"},
            {"final", "static", "abstract", "super"}
    };

    static int[] answers = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0};

    static int[] userAnswers = new int[10]; // store user selections

    static JLabel questionLabel;
    static JRadioButton[] optionButtons = new JRadioButton[4];
    static ButtonGroup group;
    static JLabel timerLabel;

    public static void main(String[] args) {
        for (int i = 0; i < userAnswers.length; i++) {
            userAnswers[i] = -1; // no answer selected initially
        }
        showLogin();
    }

    // ================= LOGIN =================
    static void showLogin() {

    JFrame frame = new JFrame("Online Examination System - Login");
    frame.setSize(500, 350);
    frame.setLocationRelativeTo(null);
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    // Main panel
    JPanel mainPanel = new JPanel();
    mainPanel.setLayout(new BorderLayout());
    mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

    // Title
    JLabel titleLabel = new JLabel("ONLINE EXAMINATION SYSTEM", JLabel.CENTER);
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
    titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 30, 10));
    mainPanel.add(titleLabel, BorderLayout.NORTH);

    // Form panel (center)
    JPanel formPanel = new JPanel(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(10, 10, 10, 10);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JLabel userLabel = new JLabel("Username:");
    userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

    JTextField userField = new JTextField(20);
    userField.setPreferredSize(new Dimension(200, 30));

    JLabel passLabel = new JLabel("Password:");
    passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

    JPasswordField passField = new JPasswordField(20);
    passField.setPreferredSize(new Dimension(200, 30));

    JButton loginBtn = new JButton("Login");
    loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    loginBtn.setPreferredSize(new Dimension(200, 35));

    // Username
    gbc.gridx = 0; gbc.gridy = 0;
    formPanel.add(userLabel, gbc);

    gbc.gridx = 1;
    formPanel.add(userField, gbc);

    // Password
    gbc.gridx = 0; gbc.gridy = 1;
    formPanel.add(passLabel, gbc);

    gbc.gridx = 1;
    formPanel.add(passField, gbc);

    // Button
    gbc.gridx = 0; gbc.gridy = 2;
    gbc.gridwidth = 2;
    gbc.anchor = GridBagConstraints.CENTER;
    formPanel.add(loginBtn, gbc);

    mainPanel.add(formPanel, BorderLayout.CENTER);

    frame.add(mainPanel);

    // Login Logic
    loginBtn.addActionListener(e -> {
        if (userField.getText().equals(username) &&
                new String(passField.getPassword()).equals(password)) {
            frame.dispose();
            startExam();
        } else {
            JOptionPane.showMessageDialog(frame,
                    "Invalid Username or Password",
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    });

    frame.setVisible(true);
}

        
    // ================= EXAM =================
    static void startExam() {
        JFrame examFrame = new JFrame("Online Exam");
        examFrame.setSize(600, 400);
        examFrame.setLayout(new BorderLayout());

        timerLabel = new JLabel("Time Left: 3600s", SwingConstants.CENTER);
        examFrame.add(timerLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(6, 1));

        questionLabel = new JLabel();
        centerPanel.add(questionLabel);

        group = new ButtonGroup();

        for (int i = 0; i < 4; i++) {
            optionButtons[i] = new JRadioButton();
            group.add(optionButtons[i]);
            centerPanel.add(optionButtons[i]);
        }

        examFrame.add(centerPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();

        JButton prevBtn = new JButton("Previous");
        JButton nextBtn = new JButton("Next");
        JButton submitBtn = new JButton("Submit");

        buttonPanel.add(prevBtn);
        buttonPanel.add(nextBtn);
        buttonPanel.add(submitBtn);

        examFrame.add(buttonPanel, BorderLayout.SOUTH);

        loadQuestion();

        // TIMER
        Timer timer = new Timer(1000, e -> {
            timeLeft--;
            int minutes = timeLeft / 60;
            int seconds = timeLeft % 60;
            timerLabel.setText("Time Left: " + minutes + "m " + seconds + "s");

            if (timeLeft <= 0) {
                ((Timer) e.getSource()).stop();
                finishExam(examFrame);
            }
        });
        timer.start();

        nextBtn.addActionListener(e -> {
            saveAnswer();
            if (currentQuestion < questions.length - 1) {
                currentQuestion++;
                loadQuestion();
            }
        });

        prevBtn.addActionListener(e -> {
            saveAnswer();
            if (currentQuestion > 0) {
                currentQuestion--;
                loadQuestion();
            }
        });

        submitBtn.addActionListener(e -> {
            saveAnswer();
            timer.stop();
            finishExam(examFrame);
        });

        examFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        examFrame.setVisible(true);
    }

    // ================= LOAD QUESTION =================
    static void loadQuestion() {
        questionLabel.setText("Q" + (currentQuestion + 1) + ": " + questions[currentQuestion]);
        group.clearSelection();

        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(options[currentQuestion][i]);
        }

        if (userAnswers[currentQuestion] != -1) {
            optionButtons[userAnswers[currentQuestion]].setSelected(true);
        }
    }

    // ================= SAVE ANSWER =================
    static void saveAnswer() {
        for (int i = 0; i < 4; i++) {
            if (optionButtons[i].isSelected()) {
                userAnswers[currentQuestion] = i;
            }
        }
    }

    // ================= FINISH =================
    static void finishExam(JFrame frame) {
        frame.dispose();
        score = 0;

        for (int i = 0; i < questions.length; i++) {
            if (userAnswers[i] == answers[i]) {
                score++;
            }
        }

        JOptionPane.showMessageDialog(null,
                "Exam Finished!\nYour Score: " + score + "/" + questions.length);
    }
}