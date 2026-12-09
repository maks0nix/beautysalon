package com.beautysalon.client.ui;

import com.beautysalon.client.api.ApiClient;
import com.beautysalon.client.model.UserInfo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

public class LoginFrame extends JFrame {

    private final ApiClient apiClient;

    private JTextField loginField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JLabel statusLabel;

    public LoginFrame(ApiClient apiClient) {
        DarkTheme.install();
        this.apiClient = apiClient;

        setTitle("Салон красоты");
        setSize(540, 700);
        setMinimumSize(new Dimension(500, 660));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        createInterface();
    }

    /**
     * Builds the login card with GridBagLayout.
     * Every field and button uses the same grid cell and horizontal fill,
     * so all left and right edges line up exactly.
     */
    private void createInterface() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(DarkTheme.BACKGROUND);
        root.setBorder(new EmptyBorder(22, 22, 22, 22));

        DarkTheme.RoundedPanel card = new DarkTheme.RoundedPanel(
                DarkTheme.SURFACE, DarkTheme.BORDER, 30
        );
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(34, 42, 32, 42));
        card.setPreferredSize(new Dimension(440, 620));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridwidth = 1;
        c.weightx = 1.0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        int row = 0;

        // Decorative symbol
        JLabel ornament = new JLabel("✦", SwingConstants.CENTER);
        ornament.setFont(new Font("SansSerif", Font.PLAIN, 34));
        ornament.setForeground(DarkTheme.ACCENT_HOVER);
        addRow(card, ornament, c, row++, 0, 0);

        // Main title
        JLabel title = new JLabel("Салон красоты", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(DarkTheme.TEXT);
        addRow(card, title, c, row++, 9, 0);

        // Subtitle
        JLabel subtitle = new JLabel("Добро пожаловать!", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 17));
        subtitle.setForeground(DarkTheme.MUTED);
        addRow(card, subtitle, c, row++, 5, 0);

        // Space between header and form
        addRow(card, Box.createVerticalStrut(25), c, row++, 0, 0);

        // Login label and field
        JLabel loginLabel = createFieldLabel("Логин");
        addRow(card, loginLabel, c, row++, 0, 6);

        loginField = new JTextField();
        DarkTheme.styleTextField(loginField);
        loginField.setPreferredSize(new Dimension(340, 48));
        loginField.setMinimumSize(new Dimension(100, 48));
        addRow(card, loginField, c, row++, 0, 18);

        // Password label and field
        JLabel passwordLabel = createFieldLabel("Пароль");
        addRow(card, passwordLabel, c, row++, 0, 6);

        passwordField = new JPasswordField();
        DarkTheme.stylePasswordField(passwordField);
        passwordField.setPreferredSize(new Dimension(340, 48));
        passwordField.setMinimumSize(new Dimension(100, 48));
        addRow(card, passwordField, c, row++, 0, 24);

        // Login button
        loginButton = new DarkTheme.RoundedButton(
                "Войти", DarkTheme.ButtonStyle.PRIMARY
        );
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 15));
        loginButton.setPreferredSize(new Dimension(340, 52));
        loginButton.setMinimumSize(new Dimension(100, 52));
        addRow(card, loginButton, c, row++, 0, 12);
        loginButton.addActionListener(e -> login());

        // Registration button
        registerButton = new DarkTheme.RoundedButton(
                "Зарегистрироваться", DarkTheme.ButtonStyle.SECONDARY
        );
        registerButton.setFont(new Font("SansSerif", Font.BOLD, 15));
        registerButton.setPreferredSize(new Dimension(340, 52));
        registerButton.setMinimumSize(new Dimension(100, 52));
        addRow(card, registerButton, c, row++, 0, 12);
        registerButton.addActionListener(e -> showRegistrationDialog());

        // Status / error message
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(DarkTheme.DANGER);
        addRow(card, statusLabel, c, row, 0, 0);

        GridBagConstraints rootConstraints = new GridBagConstraints();
        rootConstraints.gridx = 0;
        rootConstraints.gridy = 0;
        rootConstraints.anchor = GridBagConstraints.CENTER;
        root.add(card, rootConstraints);

        add(root);
        getRootPane().setDefaultButton(loginButton);
    }

    /** Adds a component to the same full-width column in the card. */
    private void addRow(
            JPanel panel,
            Component component,
            GridBagConstraints base,
            int row,
            int topInset,
            int bottomInset) {

        GridBagConstraints c = (GridBagConstraints) base.clone();
        c.gridy = row;
        c.insets = new Insets(topInset, 0, bottomInset, 0);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        panel.add(component, c);
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.LEFT);
        label.setForeground(DarkTheme.MUTED);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        return label;
    }

    private void login() {
        String username = loginField.getText().trim();
        char[] password = passwordField.getPassword();

        if (username.isEmpty() || password.length == 0) {
            statusLabel.setText("Заполните логин и пароль.");
            Arrays.fill(password, '\0');
            return;
        }

        setControlsEnabled(false);
        statusLabel.setForeground(DarkTheme.MUTED);
        statusLabel.setText("Выполняется вход...");

        SwingWorker<UserInfo, Void> worker = new SwingWorker<>() {
            @Override
            protected UserInfo doInBackground() throws Exception {
                return apiClient.login(username, password);
            }

            @Override
            protected void done() {
                try {
                    UserInfo user = get();
                    dispose();
                    new DashboardFrame(apiClient, user).setVisible(true);

                } catch (Exception e) {
                    showStatusError(e);
                    passwordField.setText("");
                    passwordField.requestFocus();
                } finally {
                    Arrays.fill(password, '\0');
                    setControlsEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void showRegistrationDialog() {
        JTextField newLoginField = new JTextField(20);
        JTextField fullNameField = new JTextField(20);
        JTextField phoneField = new JTextField(20);
        JPasswordField newPasswordField = new JPasswordField(20);
        JPasswordField confirmPasswordField = new JPasswordField(20);

        DarkTheme.styleTextField(newLoginField);
        DarkTheme.styleTextField(fullNameField);
        DarkTheme.styleTextField(phoneField);
        DarkTheme.stylePasswordField(newPasswordField);
        DarkTheme.stylePasswordField(confirmPasswordField);

        JPanel form = new JPanel(new GridLayout(5, 2, 12, 14));
        form.setBackground(DarkTheme.SURFACE);
        form.setBorder(new EmptyBorder(12, 12, 12, 12));
        form.setPreferredSize(new Dimension(430, 250));

        addRegistrationField(form, "Логин:", newLoginField);
        addRegistrationField(form, "ФИО:", fullNameField);
        addRegistrationField(form, "Телефон (необязательно):", phoneField);
        addRegistrationField(form, "Пароль:", newPasswordField);
        addRegistrationField(form, "Повторите пароль:", confirmPasswordField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Регистрация клиента",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            clearPasswordFields(newPasswordField, confirmPasswordField);
            return;
        }

        String newLogin = newLoginField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String phone = phoneField.getText().trim();
        char[] password = newPasswordField.getPassword();
        char[] confirmation = confirmPasswordField.getPassword();

        if (newLogin.isEmpty() || fullName.isEmpty()) {
            showRegistrationError("Заполните логин и ФИО.");
            clearPasswordFields(newPasswordField, confirmPasswordField);
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
            return;
        }

        if (newLogin.length() > 50 || fullName.length() > 120 || phone.length() > 30) {
            showRegistrationError("Проверьте длину введённых данных.");
            clearPasswordFields(newPasswordField, confirmPasswordField);
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
            return;
        }

        if (password.length < 8 || password.length > 72) {
            showRegistrationError("Пароль должен содержать от 8 до 72 символов.");
            clearPasswordFields(newPasswordField, confirmPasswordField);
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
            return;
        }

        if (!Arrays.equals(password, confirmation)) {
            showRegistrationError("Пароли не совпадают.");
            clearPasswordFields(newPasswordField, confirmPasswordField);
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
            return;
        }

        setControlsEnabled(false);
        statusLabel.setForeground(DarkTheme.MUTED);
        statusLabel.setText("Создаём аккаунт...");

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                apiClient.register(newLogin, password, fullName, phone);
                return null;
            }

            @Override
            protected void done() {
                Arrays.fill(password, '\0');
                Arrays.fill(confirmation, '\0');
                clearPasswordFields(newPasswordField, confirmPasswordField);

                try {
                    get();
                    loginField.setText(newLogin);
                    passwordField.setText("");
                    statusLabel.setForeground(DarkTheme.SUCCESS);
                    statusLabel.setText("Регистрация успешна. Теперь войдите.");

                    JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            "Аккаунт успешно создан! Теперь войдите, используя свой логин и пароль.",
                            "Регистрация завершена",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    passwordField.requestFocus();

                } catch (Exception e) {
                    showStatusError(e);
                } finally {
                    setControlsEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void addRegistrationField(
            JPanel panel,
            String labelText,
            JComponent field) {

        JLabel label = createFieldLabel(labelText);
        panel.add(label);
        panel.add(field);
    }

    private void clearPasswordFields(
            JPasswordField first,
            JPasswordField second) {

        first.setText("");
        second.setText("");
    }

    private void showRegistrationError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Проверьте данные",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void showStatusError(Exception exception) {
        Throwable error = exception;

        if (exception instanceof ExecutionException && exception.getCause() != null) {
            error = exception.getCause();
        }

        String message = error.getMessage();
        if (message == null || message.isBlank()) {
            message = "Не удалось выполнить запрос.";
        }

        statusLabel.setForeground(DarkTheme.DANGER);
        statusLabel.setText(message);
    }

    private void setControlsEnabled(boolean enabled) {
        loginButton.setEnabled(enabled);
        registerButton.setEnabled(enabled);
        loginField.setEnabled(enabled);
        passwordField.setEnabled(enabled);
    }
}
