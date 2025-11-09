package client;

import util.ConfigUtil;

/**
 * 客户端启动入口类
 * 提供客户端的启动和基本功能测试
 */
public class ClientMain {

    public static void main(String[] args) {
        System.out.println("Java多线程网络聊天室客户端");
        System.out.println("正在启动客户端...\n");

        try {
            // 加载配置文件
            System.out.println("加载配置文件...");
            ConfigUtil.loadConfig("config/client.properties");

            // 获取配置参数
            String serverHost = ConfigUtil.getString("client.server_host", "localhost");
            int serverPort = ConfigUtil.getInt("client.server_port", 8888);

            // 显示配置信息
            displayConfiguration(serverHost, serverPort);

            // 创建客户端
            ChatClient client = new ChatClient(serverHost, serverPort);

            // 设置事件监听器
            setupEventListeners(client);

            // 启动测试界面
            startTestInterface(client);

        } catch (Exception e) {
            System.err.println("客户端启动失败: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * 显示配置信息
     */
    private static void displayConfiguration(String serverHost, int serverPort) {
        System.out.println("=== 当前配置 ===");
        System.out.println("服务器地址: " + serverHost);
        System.out.println("服务器端口: " + serverPort);
        System.out.println("===============");
    }

    /**
     * 设置事件监听器
     */
    private static void setupEventListeners(ChatClient client) {
        // 连接状态监听器
        client.setConnectionListener(new ChatClient.ConnectionListener() {
            @Override
            public void onConnected() {
                System.out.println("✅ 已连接到服务器");
            }

            @Override
            public void onDisconnected() {
                System.out.println("❌ 与服务器断开连接");
            }
        });

        // 消息监听器
        client.setMessageListener(new ChatClient.MessageListener() {
            @Override
            public void onMessageReceived(model.ChatMessage message) {
                // 在这里可以处理各种类型的消息
                switch (message.getType()) {
                    case PRIVATE_MESSAGE:
                        System.out.println("[私聊] " + message.getSender() + ": " + message.getContent());
                        break;
                    case GROUP_MESSAGE:
                        System.out.println("[群聊] " + message.getRoom() + " - " + message.getSender() + ": " + message.getContent());
                        break;
                    case SYSTEM_MESSAGE:
                        System.out.println("[系统] " + message.getContent());
                        break;
                    case ONLINE_USERS:
                        System.out.println("[在线用户] " + message.getContent());
                        break;
                    case ROOM_LIST_RESPONSE:
                        System.out.println("[聊天室列表] " + message.getContent());
                        break;
                    default:
                        System.out.println("[其他] " + message.getType() + ": " + message.getContent());
                        break;
                }
            }
        });
    }

    /**
     * 启动测试界面（命令行模式）
     */
    private static void startTestInterface(ChatClient client) {
        java.util.Scanner scanner = new java.util.Scanner(System.in);

        System.out.println("\n=== 命令行测试界面 ===");
        System.out.println("可用命令:");
        System.out.println("  connect     - 连接到服务器");
        System.out.println("  disconnect  - 断开连接");
        System.out.println("  login <username> <password> - 登录");
        System.out.println("  register <username> <password> [nickname] [email] - 注册");
        System.out.println("  pm <receiver> <message> - 发送私聊消息");
        System.out.println("  gm <room> <message> - 发送群聊消息");
        System.out.println("  join <room> - 加入聊天室");
        System.out.println("  leave <room> - 离开聊天室");
        System.out.println("  rooms - 获取聊天室列表");
        System.out.println("  users - 获取在线用户列表");
        System.out.println("  history <target> <isGroup> [limit] - 获取历史消息");
        System.out.println("  quit - 退出程序");
        System.out.println("=====================");

        while (true) {
            System.out.print("\n> ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            String[] parts = input.split("\\s+", 3);
            String command = parts[0].toLowerCase();

            switch (command) {
                case "connect":
                    if (client.connect()) {
                        System.out.println("连接成功");
                    } else {
                        System.out.println("连接失败");
                    }
                    break;

                case "disconnect":
                    client.disconnect();
                    break;

                case "login":
                    if (parts.length >= 3) {
                        if (client.login(parts[1], parts[2])) {
                            System.out.println("登录请求已发送");
                            client.setCurrentUsername(parts[1]);
                        } else {
                            System.out.println("发送登录请求失败");
                        }
                    } else {
                        System.out.println("用法: login <username> <password>");
                    }
                    break;

                case "register":
                    if (parts.length >= 3) {
                        String nickname = parts.length > 3 ? parts[3] : parts[1];
                        String email = parts.length > 4 ? parts[4] : null;
                        if (client.register(parts[1], parts[2], nickname, email)) {
                            System.out.println("注册请求已发送");
                        } else {
                            System.out.println("发送注册请求失败");
                        }
                    } else {
                        System.out.println("用法: register <username> <password> [nickname] [email]");
                    }
                    break;

                case "pm":
                    if (parts.length >= 3) {
                        if (client.sendPrivateMessage(parts[1], parts[2])) {
                            System.out.println("私聊消息已发送");
                        } else {
                            System.out.println("发送私聊消息失败");
                        }
                    } else {
                        System.out.println("用法: pm <receiver> <message>");
                    }
                    break;

                case "gm":
                    if (parts.length >= 3) {
                        if (client.sendGroupMessage(parts[1], parts[2])) {
                            System.out.println("群聊消息已发送");
                        } else {
                            System.out.println("发送群聊消息失败");
                        }
                    } else {
                        System.out.println("用法: gm <room> <message>");
                    }
                    break;

                case "join":
                    if (parts.length >= 2) {
                        if (client.joinRoom(parts[1])) {
                            System.out.println("加入聊天室请求已发送");
                        } else {
                            System.out.println("发送加入聊天室请求失败");
                        }
                    } else {
                        System.out.println("用法: join <room>");
                    }
                    break;

                case "leave":
                    if (parts.length >= 2) {
                        if (client.leaveRoom(parts[1])) {
                            System.out.println("离开聊天室请求已发送");
                        } else {
                            System.out.println("发送离开聊天室请求失败");
                        }
                    } else {
                        System.out.println("用法: leave <room>");
                    }
                    break;

                case "rooms":
                    if (client.requestRoomList()) {
                        System.out.println("聊天室列表请求已发送");
                    } else {
                        System.out.println("发送聊天室列表请求失败");
                    }
                    break;

                case "users":
                    if (client.requestUserList()) {
                        System.out.println("用户列表请求已发送");
                    } else {
                        System.out.println("发送用户列表请求失败");
                    }
                    break;

                case "history":
                    if (parts.length >= 3) {
                        boolean isGroup = Boolean.parseBoolean(parts[2]);
                        int limit = parts.length > 3 ? Integer.parseInt(parts[3]) : 50;
                        if (client.requestMessageHistory(parts[1], isGroup, limit)) {
                            System.out.println("历史消息请求已发送");
                        } else {
                            System.out.println("发送历史消息请求失败");
                        }
                    } else {
                        System.out.println("用法: history <target> <isGroup> [limit]");
                    }
                    break;

                case "quit":
                case "exit":
                    client.disconnect();
                    System.out.println("再见！");
                    scanner.close();
                    return;

                default:
                    System.out.println("未知命令: " + command);
                    break;
            }
        }
    }
}