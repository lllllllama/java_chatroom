package ui;

import client.ChatClient;
import util.MessageUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * 注册界面
 * 提供用户注册功能
 */
public class RegisterFrame extends JFrame {
    private LoginFrame loginFrame;
    private ChatClient chatClient;

    // 界面组件
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField nicknameField;
    private JTextField emailField;
    private JButton registerButton;
    private JButton cancelButton;

    public RegisterFrame(LoginFrame loginFrame, ChatClient chatClient) {
        this.loginFrame = loginFrame;
        this.chatClient = chatClient;
        initializeUI();
        setupEventHandlers();
    }

    /**
     * 初始化用户界面
     */
    private void initializeUI() {
        setTitle("用户注册");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(450, 400);
        setLocationRelativeTo(loginFrame);
        setResizable(false);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 标题
        JLabel titleLabel = new JLabel("创建新账户", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(51, 122, 183));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 创建注册表单面板
        JPanel formPanel = createFormPanel();
        mainPanel.add(formPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    /**
     * 创建注册表单面板
     */
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 用户名
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("用户名*:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        usernameField = new JTextField(20);
        usernameField.setToolTipText("3-50个字符，只能包含字母、数字和下划线");
        panel.add(usernameField, gbc);

        // 密码
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("密码*:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        passwordField = new JPasswordField(20);
        passwordField.setToolTipText("请输入密码");
        panel.add(passwordField, gbc);

        // 确认密码
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("确认密码*:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        confirmPasswordField = new JPasswordField(20);
        confirmPasswordField.setToolTipText("请再次输入密码");
        panel.add(confirmPasswordField, gbc);

        // 昵称
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("昵称:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        nicknameField = new JTextField(20);
        nicknameField.setToolTipText("可选，不填写则使用用户名");
        panel.add(nicknameField, gbc);

        // 邮箱
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("邮箱:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        emailField = new JTextField(20);
        emailField.setToolTipText("可选，可用于找回密码");
        panel.add(emailField, gbc);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));

        registerButton = new JButton("注册");
        registerButton.setPreferredSize(new Dimension(80, 30));
        registerButton.setBackground(new Color(51, 122, 183));
        registerButton.setForeground(Color.WHITE);

        cancelButton = new JButton("取消");
        cancelButton.setPreferredSize(new Dimension(80, 30));

        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);

        gbc.gridy = 5;
        gbc.insets = new Insets(20, 5, 5, 5);
        panel.add(buttonPanel, gbc);

        // 说明文字
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JLabel noteLabel = new JLabel("<html><div style='text-align: center; color: #666; font-size: 12px;'>" +
                "标*的字段为必填项<br>" +
                "用户名：3-50个字符，只能包含字母、数字和下划线</div></html>");
        panel.add(noteLabel, gbc);

        return panel;
    }

    /**
     * 设置事件处理器
     */
    private void setupEventHandlers() {
        // 注册按钮
        registerButton.addActionListener(e -> handleRegister());

        // 取消按钮
        cancelButton.addActionListener(e -> {
            loginFrame.setVisible(true);
            this.dispose();
        });

        // 回车键注册
        KeyListener enterKeyListener = new KeyListener() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleRegister();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {}

            @Override
            public void keyTyped(KeyEvent e) {}
        };

        usernameField.addKeyListener(enterKeyListener);
        passwordField.addKeyListener(enterKeyListener);
        confirmPasswordField.addKeyListener(enterKeyListener);
        nicknameField.addKeyListener(enterKeyListener);
        emailField.addKeyListener(enterKeyListener);

        // 窗口关闭事件
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                loginFrame.setVisible(true);
                dispose();
            }
        });

        // 实时验证用户名
        usernameField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                validateUsername();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                validateUsername();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                validateUsername();
            }
        });

        // 设置消息监听器
        chatClient.setMessageListener(message -> SwingUtilities.invokeLater(() -> {
            if (message.getType() == model.MessageType.REGISTER_RESPONSE) {
                handleRegisterResponse(message);
            }
        }));
    }

    /**
     * 验证用户名
     */
    private void validateUsername() {
        String username = usernameField.getText().trim();
        if (username.isEmpty()) {
            usernameField.setToolTipText("请输入用户名");
            return;
        }

        if (username.length() < 3 || username.length() > 50) {
            usernameField.setToolTipText("用户名长度必须在3-50个字符之间");
            usernameField.setBorder(BorderFactory.createLineBorder(Color.ORANGE, 2));
            return;
        }

        if (!MessageUtil.isValidUsername(username)) {
            usernameField.setToolTipText("用户名只能包含字母、数字和下划线");
            usernameField.setBorder(BorderFactory.createLineBorder(Color.ORANGE, 2));
            return;
        }

        usernameField.setToolTipText("用户名格式正确");
        usernameField.setBorder(BorderFactory.createLineBorder(Color.GREEN, 2));
    }

    /**
     * 处理注册
     */
    private void handleRegister() {
        if (!chatClient.isConnected()) {
            JOptionPane.showMessageDialog(this, "请先连接到服务器", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 获取输入信息
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String confirmPassword = new String(confirmPasswordField.getPassword()).trim();
        String nickname = nicknameField.getText().trim();
        String email = emailField.getText().trim();

        // 验证输入
        String errorMessage = validateInput(username, password, confirmPassword, nickname, email);
        if (errorMessage != null) {
            JOptionPane.showMessageDialog(this, errorMessage, "输入错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 发送注册请求
        if (chatClient.register(username, password, nickname.isEmpty() ? username : nickname, email)) {
            registerButton.setEnabled(false);
            registerButton.setText("注册中...");
        }
    }

    /**
     * 验证输入信息
     */
    private String validateInput(String username, String password, String confirmPassword, String nickname, String email) {
        // 验证用户名
        if (username.isEmpty()) {
            return "请输入用户名";
        }

        if (!MessageUtil.isValidUsername(username)) {
            return "用户名格式不正确，只能包含3-50个字母、数字和下划线";
        }

        // 验证密码
        if (password.isEmpty()) {
            return "请输入密码";
        }

        if (password.length() < 6) {
            return "密码长度不能少于6个字符";
        }

        if (!password.equals(confirmPassword)) {
            return "两次输入的密码不一致";
        }

        // 验证昵称
        if (!nickname.isEmpty() && nickname.length() > 50) {
            return "昵称长度不能超过50个字符";
        }

        // 验证邮箱
        if (!email.isEmpty()) {
            String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
            if (!email.matches(emailRegex)) {
                return "邮箱格式不正确";
            }
        }

        return null; // 验证通过
    }

    /**
     * 处理注册响应
     */
    private void handleRegisterResponse(model.ChatMessage message) {
        registerButton.setEnabled(true);
        registerButton.setText("注册");

        String content = message.getContent();
        if (content.startsWith("SUCCESS:")) {
            // 注册成功
            JOptionPane.showMessageDialog(this, "注册成功！请使用新账号登录", "注册成功", JOptionPane.INFORMATION_MESSAGE);

            // 将用户名填入登录界面
            loginFrame.getUsernameField().setText(usernameField.getText().trim());

            // 返回登录界面
            loginFrame.setVisible(true);
            this.dispose();
        } else {
            // 注册失败
            JOptionPane.showMessageDialog(this, content.substring(6), "注册失败", JOptionPane.ERROR_MESSAGE);
        }
    }
}