// 导入必要的Java包
import java.io.*;      // 输入输出流处理
import java.net.*;     // 网络编程相关类
import java.util.*;     // 集合框架
import java.util.concurrent.*; // 并发编程工具类

/**
 * 简化的聊天服务器演示程序
 *
 * 功能说明：
 * 1. 监听指定端口，接受客户端连接
 * 2. 为每个客户端创建独立的处理线程
 * 3. 实现消息广播功能，支持多用户群聊
 * 4. 展示Java多线程和网络编程的核心概念
 *
 * 技术要点：
 * - 使用ServerSocket监听客户端连接
 * - 使用线程池管理并发连接
 * - 使用ConcurrentHashMap保证线程安全
 * - 实现客户端加入/离开通知机制
 */
public class SimpleChatServer {
    // 服务器监听端口号，客户端连接时需要使用相同端口
    private static final int PORT = 8888;

    // 使用线程安全的Set存储所有在线的客户端处理器
    // ConcurrentHashMap.newKeySet()创建了一个线程安全的Set实现
    private static Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();

    // 线程池：用于管理客户端连接的处理线程
    // CachedThreadPool会根据需要动态创建线程，适合连接数不固定的场景
    private static ExecutorService threadPool = Executors.newCachedThreadPool();

    /**
     * 服务器主入口方法
     *
     * 执行流程：
     * 1. 创建ServerSocket监听指定端口
     * 2. 进入无限循环等待客户端连接
     * 3. 为每个新连接创建ClientHandler处理器
     * 4. 将处理器添加到客户端集合中
     * 5. 提交给线程池异步处理
     *
     * @param args 命令行参数（本例中未使用）
     */
    public static void main(String[] args) {
        System.out.println("🚀 简化版聊天服务器启动中...");

        // 使用try-with-resources语句自动管理ServerSocket资源
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("✅ 服务器已启动，监听端口: " + PORT);
            System.out.println("💡 使用方法: telnet localhost " + PORT);
            System.out.println("👥 等待客户端连接...\n");

            // 无限循环：持续接受新的客户端连接
            while (true) {
                // accept()方法会阻塞直到有客户端连接
                // 返回一个与客户端通信的Socket对象
                Socket clientSocket = serverSocket.accept();
                System.out.println("🔗 新客户端连接: " + clientSocket.getInetAddress());

                // 为新连接的客户端创建专用的处理器对象
                ClientHandler handler = new ClientHandler(clientSocket);

                // 将客户端处理器添加到线程安全的集合中
                // 这样就可以向所有客户端广播消息
                clients.add(handler);

                // 将客户端处理任务提交给线程池
                // 线程池会分配一个线程来处理这个客户端的所有通信
                threadPool.execute(handler);
            }
        } catch (IOException e) {
            // 捕获并处理服务器启动或运行时的IO异常
            System.err.println("❌ 服务器启动失败: " + e.getMessage());
        }
    }

    /**
     * 客户端处理器内部类
     *
     * 职责说明：
     * 1. 处理单个客户端的所有网络通信
     * 2. 负责接收和发送消息
     * 3. 管理用户连接状态
     * 4. 实现消息广播功能
     *
     * 设计要点：
     * - 实现Runnable接口，支持线程池执行
     * - 每个客户端对应一个独立的Handler实例
     * - 使用IO流进行消息收发
     */
    static class ClientHandler implements Runnable {
        // 与客户端通信的Socket对象
        private Socket socket;

        // 向客户端发送消息的输出流（自动刷新）
        private PrintWriter out;

        // 从客户端接收消息的输入流
        private BufferedReader in;

        // 当前客户端的用户名
        private String username;

        /**
         * 构造函数：初始化客户端处理器
         *
         * @param socket 与客户端通信的Socket连接
         */
        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        /**
         * 客户端处理线程的主执行方法
         *
         * 执行流程：
         * 1. 初始化输入输出流
         * 2. 发送欢迎消息并获取用户名
         * 3. 广播用户加入通知
         * 4. 进入消息处理循环
         * 5. 处理用户离开时的清理工作
         *
         * 线程安全说明：
         * - 每个客户端有独立的处理线程
         * - broadcastMessage方法会遍历clients集合（线程安全）
         * - cleanup方法会从集合中移除当前客户端
         */
        @Override
        public void run() {
            try {
                // 初始化网络通信流
                // PrintWriter用于向客户端发送消息，第二个参数true表示自动刷新缓冲区
                out = new PrintWriter(socket.getOutputStream(), true);

                // BufferedReader用于读取客户端发送的消息
                // InputStreamReader将字节流转换为字符流
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // 发送欢迎消息和用户名提示
                out.println("🎉 欢迎来到简化版聊天室!");
                out.println("📝 请输入您的用户名:");

                // 读取客户端输入的用户名
                username = in.readLine();

                // 用户名验证：如果为空或null，生成一个随机用户名
                if (username == null || username.trim().isEmpty()) {
                    username = "匿名用户" + (int)(Math.random() * 1000);
                }

                // 在服务器控制台显示用户加入信息
                System.out.println("👤 " + username + " 加入了聊天室");

                // 向所有其他客户端广播用户加入消息（不发给当前用户）
                broadcastMessage("📢 " + username + " 加入了聊天室", this);

                // 消息处理循环：持续读取客户端消息
                String message;
                while ((message = in.readLine()) != null) {
                    // 检查退出命令（不区分大小写）
                    if ("exit".equalsIgnoreCase(message.trim())) {
                        break; // 退出循环，执行清理工作
                    }

                    // 在服务器控制台显示收到的消息
                    System.out.println("💬 " + username + ": " + message);

                    // 将用户消息广播给所有其他客户端
                    broadcastMessage(username + ": " + message, this);
                }

            } catch (IOException e) {
                // 处理网络通信异常（如客户端突然断开连接）
                System.err.println("⚠️ 客户端连接异常: " + e.getMessage());
            } finally {
                // 无论正常退出还是异常退出，都要执行清理工作
                cleanup();
            }
        }

        /**
         * 清理客户端连接资源
         *
         * 清理内容：
         * 1. 广播用户离开消息
         * 2. 从客户端集合中移除当前客户端
         * 3. 关闭所有网络IO流和Socket连接
         *
         * 注意事项：
         * - 必须在finally块中调用，确保资源正确释放
         * - 关闭顺序很重要：先关闭流，再关闭Socket
         * - 异常处理要安全，不能影响其他客户端
         */
        private void cleanup() {
            // 从客户端集合中移除当前客户端（先移除，避免广播时发送给自己）
            clients.remove(this);

            try {
                // 如果用户已经成功登录，广播离开消息
                if (username != null) {
                    System.out.println("👋 " + username + " 离开了聊天室");
                    broadcastMessage("📢 " + username + " 离开了聊天室", null);
                }
            } catch (Exception e) {
                System.err.println("⚠️ 广播离开消息时出错: " + e.getMessage());
            }

            // 按顺序关闭网络资源
            try {
                if (out != null) {
                    out.close();
                }
            } catch (Exception e) {
                System.err.println("⚠️ 关闭输出流时出错: " + e.getMessage());
            }

            try {
                if (in != null) {
                    in.close();
                }
            } catch (Exception e) {
                System.err.println("⚠️ 关闭输入流时出错: " + e.getMessage());
            }

            try {
                if (socket != null && !socket.isClosed()) {
                    socket.close();
                }
            } catch (Exception e) {
                System.err.println("⚠️ 关闭Socket时出错: " + e.getMessage());
            }
        }

        /**
         * 消息广播方法
         *
         * 功能说明：
         * 1. 遍历所有在线客户端
         * 2. 向除发送者外的所有客户端发送消息
         * 3. 实现群聊功能的核心机制
         *
         * @param message 要广播的消息内容
         * @param sender 消息发送者（不接收自己发送的消息）
         *
         * 线程安全说明：
         * - clients集合是ConcurrentHashMap.newKeySet()，线程安全
         * - 遍历过程中如果有客户端断开，不会影响其他客户端
         * - 每个客户端有独立的PrintWriter，互不干扰
         */
        private void broadcastMessage(String message, ClientHandler sender) {
            // 遍历所有在线客户端
            for (ClientHandler client : clients) {
                // 不向消息发送者发送消息（避免用户看到自己发送的消息）
                if (client != sender && client.out != null) {
                    try {
                        // 向其他客户端发送消息
                        client.out.println(message);
                        // 检查输出流是否有错误
                        if (client.out.checkError()) {
                            System.err.println("⚠️ 向客户端发送消息失败");
                        }
                    } catch (Exception e) {
                        System.err.println("⚠️ 广播消息时出错: " + e.getMessage());
                    }
                }
            }
        }
    }
}