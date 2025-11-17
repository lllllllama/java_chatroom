// 导入必要的Java包
import javax.swing.*;     // Swing GUI组件库
import java.awt.*;        // 抽象窗口工具包
import java.awt.event.*;  // 事件处理相关类
import java.io.*;         // 输入输出流处理
import java.net.*;        // 网络编程相关类

/**
 * 简化的GUI聊天客户端
 *
 * 功能说明：
 * 1. 提供图形化的聊天界面
 * 2. 支持与聊天服务器的连接和通信
 * 3. 实现实时消息显示和发送
 * 4. 提供用户友好的连接管理
 *
 * 技术要点：
 * - Swing GUI框架：构建图形用户界面
 * - 事件驱动编程：按钮点击、键盘输入等事件处理
 * - 网络通信：Socket连接和消息收发
 * - 多线程处理：独立线程接收服务器消息
 * - 线程安全：使用SwingUtilities.invokeLater更新UI
 *
 * 界面布局：
 * - 顶部：连接配置区域（用户名、连接按钮）
 * - 中部：聊天消息显示区域（带滚动条）
 * - 底部：消息输入和发送区域
 *
 * 使用说明：
 * 1. 输入用户名
 * 2. 点击"连接"按钮连接服务器
 * 3. 在消息框中输入聊天内容
 * 4. 点击"发送"按钮或按回车发送消息
 * 5. 点击"断开"按钮退出聊天
 */
public class SimpleChatGUI extends JFrame {
    // 聊天消息显示区域
    private JTextArea chatArea;

    // 消息输入框
    private JTextField messageField;

    // 用户名输入框
    private JTextField usernameField;

    // 连接/断开按钮
    private JButton connectButton;

    // 发送消息按钮
    private JButton sendButton;

    // 与服务器通信的Socket连接
    private Socket socket;

    // 向服务器发送消息的输出流
    private PrintWriter out;

    // 从服务器接收消息的输入流
    private BufferedReader in;

    // 连接状态标识符：true表示已连接，false表示未连接
    private boolean connected = false;

    /**
     * 构造函数：初始化GUI界面
     *
     * 初始化流程：
     * 1. 设置窗口基本属性（标题、大小、关闭行为）
     * 2. 创建和初始化所有GUI组件
     * 3. 设置界面布局
     * 4. 配置事件监听器
     */
    public SimpleChatGUI() {
        // 设置窗口标题
        setTitle("🎨 简化版聊天室 GUI");

        // 设置窗口大小（宽度600像素，高度400像素）
        setSize(600, 400);

        // 设置窗口关闭操作：点击关闭按钮时退出程序
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 设置窗口居中显示
        setLocationRelativeTo(null);

        // 按顺序初始化组件、布局和事件处理
        initComponents();  // 创建所有GUI组件
        setupLayout();     // 设置界面布局
        setupEvents();     // 配置事件监听器
    }

    /**
     * 初始化所有GUI组件
     *
     * 组件说明：
     * - chatArea：聊天消息显示区域，不可编辑
     * - messageField：消息输入框，支持回车发送
     * - usernameField：用户名输入框，默认生成随机用户名
     * - connectButton：连接/断开按钮，支持状态切换
     * - sendButton：发送消息按钮，连接后才可用
     */
    private void initComponents() {
        // 创建聊天消息显示区域
        chatArea = new JTextArea();
        chatArea.setEditable(false);                                    // 设置为不可编辑
        chatArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));          // 设置字体
        chatArea.setBackground(new Color(240, 248, 255));               // 设置背景色（浅蓝色）

        // 创建消息输入框
        messageField = new JTextField();
        messageField.setFont(new Font("微软雅黑", Font.PLAIN, 14));        // 设置字体

        // 创建用户名输入框，默认生成随机用户名
        usernameField = new JTextField("用户" + (int)(Math.random() * 1000));
        usernameField.setFont(new Font("微软雅黑", Font.PLAIN, 14));        // 设置字体

        // 创建连接按钮
        connectButton = new JButton("🔗 连接");

        // 创建发送按钮
        sendButton = new JButton("📤 发送");
        sendButton.setEnabled(false);                                    // 初始状态不可用

        // 设置连接按钮样式（蓝色主题）
        connectButton.setBackground(new Color(100, 149, 237));            // 背景色：蓝色
        connectButton.setForeground(Color.WHITE);                         // 前景色：白色

        // 设置发送按钮样式（绿色主题）
        sendButton.setBackground(new Color(60, 179, 113));              // 背景色：绿色
        sendButton.setForeground(Color.WHITE);                           // 前景色：白色
    }

    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));

        // 顶部连接面板
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        JPanel connectPanel = new JPanel(new BorderLayout(5, 5));
        connectPanel.add(new JLabel("👤 用户名:"), BorderLayout.WEST);
        connectPanel.add(usernameField, BorderLayout.CENTER);
        connectPanel.add(connectButton, BorderLayout.EAST);

        topPanel.add(connectPanel, BorderLayout.NORTH);

        // 聊天区域
        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("💬 聊天消息"));
        topPanel.add(scrollPane, BorderLayout.CENTER);

        // 底部发送面板
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        bottomPanel.add(new JLabel("📝 消息:"), BorderLayout.WEST);
        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * 设置事件监听器
     *
     * 事件说明：
     * - connectButton：点击时切换连接/断开状态
     * - sendButton：点击时发送消息
     * - messageField：按回车键时发送消息
     * - Window关闭：关闭窗口时断开连接
     */
    private void setupEvents() {
        // 连接按钮事件监听器
        connectButton.addActionListener(e -> {
            if (!connected) {
                connectToServer();      // 如果未连接，则连接服务器
            } else {
                disconnectFromServer(); // 如果已连接，则断开连接
            }
        });

        // 发送按钮事件监听器
        sendButton.addActionListener(e -> sendMessage());

        // 消息输入框回车键事件监听器
        messageField.addActionListener(e -> sendMessage());

        // 窗口关闭事件监听器
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                disconnectFromServer(); // 关闭窗口时自动断开连接
            }
        });
    }

    private void connectToServer() {
        try {
            socket = new Socket("localhost", 8888);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // 发送用户名
            String username = usernameField.getText().trim();
            if (username.isEmpty()) {
                username = "匿名用户" + (int)(Math.random() * 1000);
            }
            out.println(username);

            connected = true;
            connectButton.setText("🔌 断开");
            connectButton.setBackground(new Color(220, 20, 60));
            sendButton.setEnabled(true);
            usernameField.setEnabled(false);
            messageField.requestFocus();

            appendMessage("✅ 连接成功! 欢迎来到聊天室!\n", Color.BLUE);

            // 启动消息接收线程
            new Thread(this::receiveMessages).start();

        } catch (IOException e) {
            appendMessage("❌ 连接失败: " + e.getMessage() + "\n", Color.RED);
        }
    }

    private void disconnectFromServer() {
        try {
            if (connected && out != null) {
                out.println("exit");
            }
        } catch (Exception e) {
            System.err.println("⚠️ 发送退出命令时出错: " + e.getMessage());
        }

        // 关闭所有资源
        try {
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("⚠️ 关闭连接时出错: " + e.getMessage());
        }

        connected = false;
        connectButton.setText("🔗 连接");
        connectButton.setBackground(new Color(100, 149, 237));
        sendButton.setEnabled(false);
        usernameField.setEnabled(true);

        appendMessage("👋 已断开连接\n", Color.GRAY);
    }

    private void sendMessage() {
        if (!connected || out == null) return;

        String message = messageField.getText().trim();
        if (!message.isEmpty()) {
            out.println(message);
            messageField.setText("");
            messageField.requestFocus();
        }
    }

    /**
     * 接收服务器消息的方法（在独立线程中运行）
     *
     * 功能说明：
     * 1. 持续读取服务器发送的消息
     * 2. 根据消息类型设置不同的显示颜色
     * 3. 使用SwingUtilities.invokeLater确保线程安全
     * 4. 处理连接断开的情况
     *
     * 线程安全说明：
     * - 此方法在独立线程中运行，不能直接操作Swing组件
     * - 必须使用SwingUtilities.invokeLater在EDT中更新UI
     * - connected变量确保线程安全的状态检查
     *
     * 消息类型处理：
     * - 加入消息：绿色显示
     * - 离开消息：灰色显示
     * - 普通消息：黑色显示
     * - 连接断开：橙色警告
     */
    private void receiveMessages() {
        try {
            String message;
            // 持续读取服务器消息，直到连接断开或程序退出
            while ((message = in.readLine()) != null && connected) {
                final String msg = message; // 必须使用final变量在lambda表达式中

                // 使用SwingUtilities.invokeLater确保在事件分发线程中更新UI
                // 这是Swing编程中的线程安全最佳实践
                SwingUtilities.invokeLater(() -> {
                    // 根据消息内容设置不同的显示颜色
                    if (msg.contains("加入了聊天室")) {
                        // 用户加入消息：绿色显示
                        appendMessage(msg + "\n", new Color(0, 128, 0));
                    } else if (msg.contains("离开了聊天室")) {
                        // 用户离开消息：灰色显示
                        appendMessage(msg + "\n", Color.GRAY);
                    } else {
                        // 普通聊天消息：黑色显示
                        appendMessage(msg + "\n", Color.BLACK);
                    }
                });
            }
        } catch (IOException e) {
            // 处理连接异常
            if (connected) { // 只有在连接状态下才显示断开消息
                SwingUtilities.invokeLater(() -> {
                    appendMessage("⚠️ 连接已断开\n", Color.ORANGE);
                });
            }
        }
    }

    private void appendMessage(String message, Color color) {
        try {
            // 保存当前颜色
            Color originalColor = chatArea.getForeground();
            // 设置新颜色并添加消息
            chatArea.setForeground(color);
            chatArea.append(message);
            // 恢复原始颜色
            chatArea.setForeground(originalColor);
            // 自动滚动到最新消息
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        } catch (Exception e) {
            System.err.println("⚠️ 添加消息时出错: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SimpleChatGUI().setVisible(true);
        });
    }
}