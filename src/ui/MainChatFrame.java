package ui;

import client.ChatClient;
import model.ChatMessage;
import model.MessageType;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 主聊天界面
 * 提供聊天、用户列表、聊天室等功能
 */
public class MainChatFrame extends JFrame {
    private final ChatClient chatClient;

    // 主要组件
    private JTabbedPane chatTabbedPane;
    private JTextArea messageArea;
    private JTextField messageField;
    private JButton sendButton;
    private JList<String> userList;
    private DefaultListModel<String> userListModel;
    private JComboBox<String> roomComboBox;
    private DefaultComboBoxModel<String> roomComboBoxModel;

    // 菜单和工具栏
    private JMenuBar menuBar;
    private JMenu fileMenu;
    private JMenu toolsMenu;
    private JMenu helpMenu;
    private JMenuItem logoutMenuItem;
    private JMenuItem exitMenuItem;
    private JMenuItem joinRoomMenuItem;
    private JMenuItem leaveRoomMenuItem;
    private JMenuItem refreshListMenuItem;
    private JMenuItem aboutMenuItem;

    // 状态栏
    private JLabel statusLabel;
    private JLabel userCountLabel;
    private JLabel roomCountLabel;

    // 当前用户信息
    private String currentUsername;
    private String currentRoom = "大厅";

    public MainChatFrame(ChatClient chatClient) {
        this.chatClient = chatClient;
        this.currentUsername = chatClient.getCurrentUsername();
        initializeUI();
        setupEventHandlers();
        setupClientListeners();
        refreshData();
    }

    /**
     * 初始化用户界面
     */
    private void initializeUI() {
        setTitle("Java聊天室 - " + currentUsername);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(800, 600));

        // 创建菜单栏
        createMenuBar();

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout());

        // 创建工具栏
        JToolBar toolBar = createToolBar();
        mainPanel.add(toolBar, BorderLayout.NORTH);

        // 创建中央面板
        JPanel centerPanel = new JPanel(new BorderLayout());

        // 创建聊天标签页
        chatTabbedPane = new JTabbedPane();
        createChatTabs();
        centerPanel.add(chatTabbedPane, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // 创建右侧面板（用户列表）
        JPanel rightPanel = createRightPanel();
        mainPanel.add(rightPanel, BorderLayout.EAST);

        // 创建底部面板（消息输入和状态栏）
        JPanel bottomPanel = createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    /**
     * 创建菜单栏
     */
    private void createMenuBar() {
        menuBar = new JMenuBar();

        // 文件菜单
        fileMenu = new JMenu("文件");
        logoutMenuItem = new JMenuItem("注销");
        exitMenuItem = new JMenuItem("退出");
        fileMenu.add(logoutMenuItem);
        fileMenu.addSeparator();
        fileMenu.add(exitMenuItem);

        // 工具菜单
        toolsMenu = new JMenu("工具");
        joinRoomMenuItem = new JMenuItem("加入聊天室");
        leaveRoomMenuItem = new JMenuItem("离开聊天室");
        refreshListMenuItem = new JMenuItem("刷新列表");
        toolsMenu.add(joinRoomMenuItem);
        toolsMenu.add(leaveRoomMenuItem);
        toolsMenu.addSeparator();
        toolsMenu.add(refreshListMenuItem);

        // 帮助菜单
        helpMenu = new JMenu("帮助");
        aboutMenuItem = new JMenuItem("关于");
        helpMenu.add(aboutMenuItem);

        menuBar.add(fileMenu);
        menuBar.add(toolsMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    /**
     * 创建工具栏
     */
    private JToolBar createToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);

        // 聊天室选择
        toolBar.add(new JLabel("聊天室:"));
        roomComboBoxModel = new DefaultComboBoxModel<>();
        roomComboBox = new JComboBox<>(roomComboBoxModel);
        roomComboBox.setPreferredSize(new Dimension(150, 25));
        toolBar.add(roomComboBox);

        toolBar.addSeparator();

        // 刷新按钮
        JButton refreshButton = new JButton("刷新");
        refreshButton.setIcon(createColorIcon(Color.BLUE, 16, 16));
        refreshButton.setToolTipText("刷新用户列表和聊天室列表");
        toolBar.add(refreshButton);

        toolBar.addSeparator();

        // 清空聊天记录按钮
        JButton clearButton = new JButton("清空");
        clearButton.setIcon(createColorIcon(Color.ORANGE, 16, 16));
        clearButton.setToolTipText("清空当前聊天记录");
        toolBar.add(clearButton);

        return toolBar;
    }

    /**
     * 创建聊天标签页
     */
    private void createChatTabs() {
        // 大厅标签页
        JPanel lobbyPanel = createChatPanel("大厅");
        chatTabbedPane.addTab("大厅", lobbyPanel);

        // 私聊标签页（初始为空）
        chatTabbedPane.addTab("+ 私聊", createPlaceholderPanel());
    }

    /**
     * 创建聊天面板
     */
    private JPanel createChatPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout());

        // 消息显示区域
        messageArea = new JTextArea();
        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        messageArea.setBackground(Color.WHITE);

        JScrollPane messageScrollPane = new JScrollPane(messageArea);
        messageScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        messageScrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), title, TitledBorder.LEFT, TitledBorder.TOP));

        panel.add(messageScrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 创建占位符面板
     */
    private JPanel createPlaceholderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel label = new JLabel("双击用户开始私聊", JLabel.CENTER);
        label.setForeground(Color.GRAY);
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    /**
     * 创建右侧面板
     */
    private JPanel createRightPanel() {
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setPreferredSize(new Dimension(200, 0));
        rightPanel.setBorder(BorderFactory.createEtchedBorder());

        // 用户列表标题
        JLabel userListLabel = new JLabel("在线用户", JLabel.CENTER);
        userListLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        userListLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        rightPanel.add(userListLabel, BorderLayout.NORTH);

        // 用户列表
        userListModel = new DefaultListModel<>();
        userList = new JList<>(userListModel);
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userList.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        JScrollPane userListScrollPane = new JScrollPane(userList);
        rightPanel.add(userListScrollPane, BorderLayout.CENTER);

        return rightPanel;
    }

    /**
     * 创建底部面板
     */
    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());

        // 消息输入面板
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("消息输入"));

        messageField = new JTextField();
        messageField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        messageField.setToolTipText("按回车发送消息");

        sendButton = new JButton("发送");
        sendButton.setPreferredSize(new Dimension(80, 30));
        sendButton.setBackground(new Color(51, 122, 183));
        sendButton.setForeground(Color.WHITE);

        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        bottomPanel.add(inputPanel, BorderLayout.CENTER);

        // 状态栏
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createLoweredBevelBorder());

        statusLabel = new JLabel("就绪");
        userCountLabel = new JLabel("用户: 0");
        roomCountLabel = new JLabel("聊天室: 0");

        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(userCountLabel, BorderLayout.CENTER);
        statusPanel.add(roomCountLabel, BorderLayout.EAST);

        bottomPanel.add(statusPanel, BorderLayout.SOUTH);

        return bottomPanel;
    }

    /**
     * 设置事件处理器
     */
    private void setupEventHandlers() {
        // 发送消息
        sendButton.addActionListener(e -> sendMessage());
        messageField.addKeyListener(new KeyListener() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    sendMessage();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {}

            @Override
            public void keyTyped(KeyEvent e) {}
        });

        // 用户列表双击私聊
        userList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    startPrivateChat();
                }
            }
        });

        // 聊天室选择
        roomComboBox.addActionListener(e -> {
            String selectedRoom = (String) roomComboBox.getSelectedItem();
            if (selectedRoom != null && !selectedRoom.equals(currentRoom)) {
                switchRoom(selectedRoom);
            }
        });

        // 菜单项事件
        logoutMenuItem.addActionListener(e -> logout());
        exitMenuItem.addActionListener(e -> exitApplication());
        joinRoomMenuItem.addActionListener(e -> showJoinRoomDialog());
        leaveRoomMenuItem.addActionListener(e -> leaveCurrentRoom());
        refreshListMenuItem.addActionListener(e -> refreshData());
        aboutMenuItem.addActionListener(e -> showAboutDialog());

        // 工具栏按钮事件
        for (Component comp : ((JToolBar) getContentPane().getComponent(0)).getComponents()) {
            if (comp instanceof JButton) {
                JButton button = (JButton) comp;
                button.addActionListener(e -> {
                    if (button.getText().equals("刷新")) {
                        refreshData();
                    } else if (button.getText().equals("清空")) {
                        clearCurrentChat();
                    }
                });
            }
        }
    }

    /**
     * 设置客户端事件监听器
     */
    private void setupClientListeners() {
        chatClient.setMessageListener(message -> SwingUtilities.invokeLater(() -> {
            switch (message.getType()) {
                case PRIVATE_MESSAGE:
                    handlePrivateMessage(message);
                    break;
                case GROUP_MESSAGE:
                    handleGroupMessage(message);
                    break;
                case SYSTEM_MESSAGE:
                    handleSystemMessage(message);
                    break;
                case ONLINE_USERS:
                    handleOnlineUsers(message);
                    break;
                case ROOM_LIST_RESPONSE:
                    handleRoomList(message);
                    break;
                case MESSAGE_DELIVERED:
                    handleMessageDelivered(message);
                    break;
                case USER_STATUS_CHANGE:
                    handleUserStatusChange(message);
                    break;
            }
        }));
    }

    /**
     * 发送消息
     */
    private void sendMessage() {
        String content = messageField.getText().trim();
        if (content.isEmpty()) {
            return;
        }

        String selectedRoom = (String) roomComboBox.getSelectedItem();
        if (selectedRoom == null) {
            return;
        }

        boolean success;
        if (selectedRoom.startsWith("@")) {
            // 私聊
            String receiver = selectedRoom.substring(1);
            success = chatClient.sendPrivateMessage(receiver, content);
        } else {
            // 群聊
            success = chatClient.sendGroupMessage(selectedRoom, content);
        }

        if (success) {
            messageField.setText("");
            statusLabel.setText("消息已发送");
        } else {
            statusLabel.setText("发送失败");
        }
    }

    /**
     * 开始私聊
     */
    private void startPrivateChat() {
        String selectedUser = userList.getSelectedValue();
        if (selectedUser == null || selectedUser.equals(currentUsername)) {
            return;
        }

        String privateChatTitle = "@" + selectedUser;

        // 检查是否已有该私聊标签页
        for (int i = 0; i < chatTabbedPane.getTabCount(); i++) {
            if (chatTabbedPane.getTitleAt(i).equals(privateChatTitle)) {
                chatTabbedPane.setSelectedIndex(i);
                return;
            }
        }

        // 创建新的私聊标签页
        JPanel privateChatPanel = createChatPanel(selectedUser);
        chatTabbedPane.insertTab(privateChatTitle, null, privateChatPanel, null, chatTabbedPane.getTabCount() - 1);
        chatTabbedPane.setSelectedIndex(chatTabbedPane.getTabCount() - 2);
    }

    /**
     * 切换聊天室
     */
    private void switchRoom(String roomName) {
        currentRoom = roomName;
        statusLabel.setText("当前聊天室: " + currentRoom);

        // 清空消息区域
        messageArea.setText("");

        // 请求历史消息
        if (!roomName.startsWith("@")) {
            chatClient.requestMessageHistory(roomName, true, 50);
        }
    }

    /**
     * 处理私聊消息
     */
    private void handlePrivateMessage(ChatMessage message) {
        String sender = message.getSender();
        String privateChatTitle = "@" + sender;

        // 查找或创建私聊标签页
        int tabIndex = -1;
        for (int i = 0; i < chatTabbedPane.getTabCount(); i++) {
            if (chatTabbedPane.getTitleAt(i).equals(privateChatTitle)) {
                tabIndex = i;
                break;
            }
        }

        if (tabIndex == -1) {
            // 创建新的私聊标签页
            JPanel privateChatPanel = createChatPanel(sender);
            chatTabbedPane.insertTab(privateChatTitle, null, privateChatPanel, null, chatTabbedPane.getTabCount() - 1);
            tabIndex = chatTabbedPane.getTabCount() - 2;
        }

        // 添加消息到对应的聊天面板
        addMessageToTab(tabIndex, formatMessage(message));

        // 如果不在当前标签页，闪烁提醒
        if (chatTabbedPane.getSelectedIndex() != tabIndex) {
            chatTabbedPane.setForegroundAt(tabIndex, Color.RED);
        }
    }

    /**
     * 处理群聊消息
     */
    private void handleGroupMessage(ChatMessage message) {
        String roomName = message.getRoom();

        // 查找对应的聊天室标签页
        int tabIndex = -1;
        for (int i = 0; i < chatTabbedPane.getTabCount(); i++) {
            if (chatTabbedPane.getTitleAt(i).equals(roomName)) {
                tabIndex = i;
                break;
            }
        }

        if (tabIndex == -1) {
            return; // 未找到对应的聊天室
        }

        addMessageToTab(tabIndex, formatMessage(message));

        // 如果不在当前标签页，闪烁提醒
        if (chatTabbedPane.getSelectedIndex() != tabIndex) {
            chatTabbedPane.setForegroundAt(tabIndex, Color.RED);
        }
    }

    /**
     * 处理系统消息
     */
    private void handleSystemMessage(ChatMessage message) {
        // 在当前标签页显示系统消息
        int currentIndex = chatTabbedPane.getSelectedIndex();
        if (currentIndex >= 0 && currentIndex < chatTabbedPane.getTabCount() - 1) {
            addMessageToTab(currentIndex, "[系统] " + message.getContent());
        }
    }

    /**
     * 处理在线用户列表
     */
    private void handleOnlineUsers(ChatMessage message) {
        String[] users = message.getContent().split(",");
        userListModel.clear();

        for (String user : users) {
            if (!user.trim().isEmpty() && !user.equals(currentUsername)) {
                userListModel.addElement(user.trim());
            }
        }

        userCountLabel.setText("用户: " + userListModel.getSize());
    }

    /**
     * 处理聊天室列表
     */
    private void handleRoomList(ChatMessage message) {
        String[] rooms = message.getContent().split(";");

        // 清空并重新填充聊天室列表
        roomComboBoxModel.removeAllElements();

        for (String roomInfo : rooms) {
            if (!roomInfo.isEmpty()) {
                String[] parts = roomInfo.split(",");
                if (parts.length >= 2) {
                    roomComboBoxModel.addElement(parts[1]); // 添加聊天室名称
                }
            }
        }

        roomCountLabel.setText("聊天室: " + roomComboBoxModel.getSize());
    }

    /**
     * 处理消息送达确认
     */
    private void handleMessageDelivered(ChatMessage message) {
        statusLabel.setText(message.getContent());
    }

    /**
     * 处理用户状态变更
     */
    private void handleUserStatusChange(ChatMessage message) {
        String[] parts = message.getContent().split(":");
        if (parts.length == 2) {
            String username = parts[0];
            String status = parts[1];

            if ("online".equals(status)) {
                userListModel.addElement(username);
            } else if ("offline".equals(status)) {
                userListModel.removeElement(username);
            }

            userCountLabel.setText("用户: " + userListModel.getSize());
        }
    }

    /**
     * 格式化消息
     */
    private String formatMessage(ChatMessage message) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        String time = sdf.format(new Date(message.getSendTime().getTime()));

        if (message.getType() == MessageType.PRIVATE_MESSAGE) {
            return String.format("[%s] %s: %s", time, message.getSender(), message.getContent());
        } else if (message.getType() == MessageType.GROUP_MESSAGE) {
            return String.format("[%s] %s: %s", time, message.getSender(), message.getContent());
        }

        return message.getContent();
    }

    /**
     * 添加消息到指定标签页
     */
    private void addMessageToTab(int tabIndex, String message) {
        Component component = chatTabbedPane.getComponentAt(tabIndex);
        if (component instanceof JPanel) {
            JPanel panel = (JPanel) component;
            JScrollPane scrollPane = (JScrollPane) panel.getComponent(0);
            JTextArea textArea = (JTextArea) scrollPane.getViewport().getView();

            textArea.append(message + "\n");
            textArea.setCaretPosition(textArea.getDocument().getLength());
        }
    }

    /**
     * 刷新数据
     */
    private void refreshData() {
        statusLabel.setText("正在刷新...");

        chatClient.requestUserList();
        chatClient.requestRoomList();

        // 重置标签页颜色
        for (int i = 0; i < chatTabbedPane.getTabCount(); i++) {
            chatTabbedPane.setForegroundAt(i, Color.BLACK);
        }
    }

    /**
     * 清空当前聊天
     */
    private void clearCurrentChat() {
        int currentIndex = chatTabbedPane.getSelectedIndex();
        if (currentIndex >= 0 && currentIndex < chatTabbedPane.getTabCount() - 1) {
            Component component = chatTabbedPane.getComponentAt(currentIndex);
            if (component instanceof JPanel) {
                JPanel panel = (JPanel) component;
                JScrollPane scrollPane = (JScrollPane) panel.getComponent(0);
                JTextArea textArea = (JTextArea) scrollPane.getViewport().getView();
                textArea.setText("");
            }
        }
    }

    /**
     * 注销
     */
    private void logout() {
        int result = JOptionPane.showConfirmDialog(
            this,
            "确定要注销吗？",
            "确认注销",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (result == JOptionPane.YES_OPTION) {
            chatClient.disconnect();
            dispose();

            // 重新打开登录界面
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });
        }
    }

    /**
     * 退出应用
     */
    private void exitApplication() {
        int result = JOptionPane.showConfirmDialog(
            this,
            "确定要退出聊天室吗？",
            "确认退出",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (result == JOptionPane.YES_OPTION) {
            chatClient.disconnect();
            System.exit(0);
        }
    }

    /**
     * 显示加入聊天室对话框
     */
    private void showJoinRoomDialog() {
        String roomName = JOptionPane.showInputDialog(
            this,
            "请输入要加入的聊天室名称:",
            "加入聊天室",
            JOptionPane.QUESTION_MESSAGE
        );

        if (roomName != null && !roomName.trim().isEmpty()) {
            if (chatClient.joinRoom(roomName.trim())) {
                statusLabel.setText("正在加入聊天室: " + roomName);
            }
        }
    }

    /**
     * 离开当前聊天室
     */
    private void leaveCurrentRoom() {
        String selectedRoom = (String) roomComboBox.getSelectedItem();
        if (selectedRoom != null && !selectedRoom.equals("大厅")) {
            int result = JOptionPane.showConfirmDialog(
                this,
                "确定要离开聊天室 '" + selectedRoom + "' 吗？",
                "确认离开",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );

            if (result == JOptionPane.YES_OPTION) {
                if (chatClient.leaveRoom(selectedRoom)) {
                    statusLabel.setText("正在离开聊天室: " + selectedRoom);
                }
            }
        }
    }

    /**
     * 显示关于对话框
     */
    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
            "Java多线程网络聊天室 v1.0\n\n" +
            "技术栈:\n" +
            "• Java多线程\n" +
            "• Socket网络编程\n" +
            "• JDBC数据库操作\n" +
            "• Swing图形界面\n\n" +
            "作者: Claude AI Assistant",
            "关于",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * 创建彩色图标
     */
    private Icon createColorIcon(Color color, int width, int height) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(color);
                g.fillRect(x, y, width, height);
            }

            @Override
            public int getIconWidth() {
                return width;
            }

            @Override
            public int getIconHeight() {
                return height;
            }
        };
    }
}