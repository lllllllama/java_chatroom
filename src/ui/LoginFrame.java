package ui;

import client.ChatClient;
import util.ConfigUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * 登录界面
 * 提供用户登录和注册功能
 */
public class LoginFrame extends JFrame {
    private ChatClient chatClient;
    private MainChatFrame mainChatFrame;

    // 界面组件
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JCheckBox rememberPasswordCheckBox;
    private JCheckBox autoLoginCheckBox;

    // 配置参数
    private JTextField serverHostField;
    private JTextField serverPortField;
    private JButton connectButton;
    private JLabel connectionStatusLabel;

    public LoginFrame() {
        initializeClient();
        initializeUI();
        loadConfig();
        setupEventHandlers();
    }

    /**
     * 初始化客户端
     */
    private void initializeClient() {
        String serverHost = ConfigUtil.getString("client.server_host", "localhost");
        int serverPort = ConfigUtil.getInt("client.server_port", 8888);
        chatClient = new ChatClient(serverHost, serverPort);
    }

    /**
     * 初始化用户界面
     */
    private void initializeUI() {
        setTitle("Java聊天室 - 登录");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 标题
        JLabel titleLabel = new JLabel("Java多线程网络聊天室", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(51, 122, 183));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 创建登录面板
        JPanel loginPanel = createLoginPanel();
        mainPanel.add(loginPanel, BorderLayout.CENTER);

        // 创建服务器配置面板
        JPanel serverPanel = createServerPanel();
        mainPanel.add(serverPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    /**
     * 创建登录面板
     */
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 用户名
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("用户名:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        usernameField = new JTextField(15);
        panel.add(usernameField, gbc);

        // 密码
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("密码:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        passwordField = new JPasswordField(15);
        panel.add(passwordField, gbc);

        // 记住密码
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        rememberPasswordCheckBox = new JCheckBox("记住密码");
        panel.add(rememberPasswordCheckBox, gbc);

        // 自动登录
        gbc.gridy = 3;
        autoLoginCheckBox = new JCheckBox("自动登录");
        panel.add(autoLoginCheckBox, gbc);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        loginButton = new JButton("登录");
        loginButton.setPreferredSize(new Dimension(80, 30));
        loginButton.setBackground(new Color(51, 122, 183));
        loginButton.setForeground(Color.WHITE);

        registerButton = new JButton("注册");
        registerButton.setPreferredSize(new Dimension(80, 30));

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        gbc.gridy = 4;
        gbc.insets = new Insets(20, 5, 5, 5);
        panel.add(buttonPanel, gbc);

        return panel;
    }

    /**
     * 创建服务器配置面板
     */
    private JPanel createServerPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("服务器配置"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);

        // 服务器地址
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("服务器:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        serverHostField = new JTextField(12);
        panel.add(serverHostField, gbc);

        // 端口
        gbc.gridx = 2;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("端口:"), gbc);

        gbc.gridx = 3;
        gbc.anchor = GridBagConstraints.WEST;
        serverPortField = new JTextField(5);
        panel.add(serverPortField, gbc);

        // 连接按钮
        gbc.gridx = 4;
        connectButton = new JButton("连接");
        connectButton.setPreferredSize(new Dimension(60, 25));
        panel.add(connectButton, gbc);

        // 连接状态
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 5;
        gbc.anchor = GridBagConstraints.CENTER;
        connectionStatusLabel = new JLabel("未连接", JLabel.CENTER);
        connectionStatusLabel.setForeground(Color.RED);
        panel.add(connectionStatusLabel, gbc);

        return panel;
    }

    /**
     * 设置事件处理器
     */
    private void setupEventHandlers() {
        // 登录按钮
        loginButton.addActionListener(e -> handleLogin());

        // 注册按钮
        registerButton.addActionListener(e -> handleRegister());

        // 连接按钮
        connectButton.addActionListener(e -> handleConnect());

        // 回车键登录
        KeyListener enterKeyListener = new KeyListener() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleLogin();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {}

            @Override
            public void keyTyped(KeyEvent e) {}
        };

        usernameField.addKeyListener(enterKeyListener);
        passwordField.addKeyListener(enterKeyListener);

        // 客户端事件监听器
        setupClientListeners();
    }

    /**
     * 设置客户端事件监听器
     */
    private void setupClientListeners() {
        chatClient.setConnectionListener(new ChatClient.ConnectionListener() {
            @Override
            public void onConnected() {
                SwingUtilities.invokeLater(() -> {
                    connectionStatusLabel.setText("已连接");
                    connectionStatusLabel.setForeground(Color.GREEN);
                    connectButton.setText("断开");
                    serverHostField.setEnabled(false);
                    serverPortField.setEnabled(false);
                });
            }

            @Override
            public void onDisconnected() {
                SwingUtilities.invokeLater(() -> {
                    connectionStatusLabel.setText("未连接");
                    connectionStatusLabel.setForeground(Color.RED);
                    connectButton.setText("连接");
                    serverHostField.setEnabled(true);
                    serverPortField.setEnabled(true);
                });
            }
        });

        chatClient.setMessageListener(message -> SwingUtilities.invokeLater(() -> {
            switch (message.getType()) {
                case LOGIN_RESPONSE:
                    handleLoginResponse(message);
                    break;
                case REGISTER_RESPONSE:
                    handleRegisterResponse(message);
                    break;
            }
        }));
    }

    /**
     * 处理连接
     */
    private void handleConnect() {
        if (chatClient.isConnected()) {
            // 断开连接
            chatClient.disconnect();
        } else {
            // 连接
            String host = serverHostField.getText().trim();
            String portStr = serverPortField.getText().trim();

            if (host.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入服务器地址", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (portStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入端口号", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int port = Integer.parseInt(portStr);
                if (port < 1 || port > 65535) {
                    JOptionPane.showMessageDialog(this, "端口号必须在1-65535之间", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 创建新的客户端实例
                chatClient = new ChatClient(host, port);
                setupClientListeners();

                if (chatClient.connect()) {
                    saveConfig();
                } else {
                    JOptionPane.showMessageDialog(this, "连接服务器失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "端口号必须是数字", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 处理登录
     */
    private void handleLogin() {
        if (!chatClient.isConnected()) {
            JOptionPane.showMessageDialog(this, "请先连接到服务器", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名", "错误", JOptionPane.ERROR_MESSAGE);
            usernameField.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入密码", "错误", JOptionPane.ERROR_MESSAGE);
            passwordField.requestFocus();
            return;
        }

        // 发送登录请求
        if (chatClient.login(username, password)) {
            chatClient.setCurrentUsername(username);
            loginButton.setEnabled(false);
            loginButton.setText("登录中...");
        }
    }

    /**
     * 处理注册
     */
    private void handleRegister() {
        RegisterFrame registerFrame = new RegisterFrame(this, chatClient);
        registerFrame.setVisible(true);
        this.setVisible(false);
    }

    /**
     * 处理登录响应
     */
    private void handleLoginResponse(model.ChatMessage message) {
        loginButton.setEnabled(true);
        loginButton.setText("登录");

        String content = message.getContent();
        if (content.startsWith("SUCCESS:")) {
            // 登录成功
            JOptionPane.showMessageDialog(this, "登录成功！", "提示", JOptionPane.INFORMATION_MESSAGE);

            // 保存配置
            saveConfig();

            // 打开主聊天界面
            mainChatFrame = new MainChatFrame(chatClient);
            mainChatFrame.setVisible(true);
            this.dispose();
        } else {
            // 登录失败
            JOptionPane.showMessageDialog(this, content.substring(6), "登录失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 处理注册响应
     */
    private void handleRegisterResponse(model.ChatMessage message) {
        String content = message.getContent();
        if (content.startsWith("SUCCESS:")) {
            JOptionPane.showMessageDialog(this, "注册成功！请使用新账号登录", "提示", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, content.substring(6), "注册失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 加载配置
     */
    private void loadConfig() {
        serverHostField.setText(ConfigUtil.getString("client.server_host", "localhost"));
        serverPortField.setText(ConfigUtil.getString("client.server_port", "8888"));
        usernameField.setText(ConfigUtil.getString("client.saved_username", ""));

        if (ConfigUtil.getBoolean("client.remember_password", false)) {
            rememberPasswordCheckBox.setSelected(true);
            String savedPassword = ConfigUtil.getString("client.saved_password", "");
            passwordField.setText(savedPassword);
        }

        if (ConfigUtil.getBoolean("client.auto_login", false)) {
            autoLoginCheckBox.setSelected(true);
            // 自动登录（需要等待连接）
            SwingUtilities.invokeLater(() -> {
                Timer autoLoginTimer = new Timer(1000, e -> {
                    if (chatClient.isConnected()) {
                        handleLogin();
                    }
                });
                autoLoginTimer.setRepeats(false);
                autoLoginTimer.start();
            });
        }
    }

    /**
     * 保存配置
     */
    private void saveConfig() {
        ConfigUtil.setProperty("client.server_host", serverHostField.getText());
        ConfigUtil.setProperty("client.server_port", serverPortField.getText());
        ConfigUtil.setProperty("client.saved_username", usernameField.getText());
        ConfigUtil.setProperty("client.remember_password", String.valueOf(rememberPasswordCheckBox.isSelected()));
        ConfigUtil.setProperty("client.auto_login", String.valueOf(autoLoginCheckBox.isSelected()));

        if (rememberPasswordCheckBox.isSelected()) {
            ConfigUtil.setProperty("client.saved_password", new String(passwordField.getPassword()));
        } else {
            ConfigUtil.setProperty("client.saved_password", "");
        }
    }

    public ChatClient getChatClient() {
        return chatClient;
    }
}