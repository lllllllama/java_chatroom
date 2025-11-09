package server;

import util.DatabaseUtil;
import util.ConfigUtil;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 聊天服务器主类
 * 负责监听客户端连接和管理客户端处理器
 */
public class ChatServer {
    private final int port;
    private final int maxConnections;
    private ServerSocket serverSocket;
    private final ExecutorService threadPool;
    private final DatabaseManager databaseManager;
    private final MessageRouter messageRouter;
    private volatile boolean running;

    // 服务器统计
    private int totalConnections;
    private int activeConnections;

    public ChatServer(int port, int maxConnections) {
        this.port = port;
        this.maxConnections = maxConnections;
        this.threadPool = Executors.newCachedThreadPool();
        this.databaseManager = new DatabaseManager();
        this.messageRouter = new MessageRouter(databaseManager);
        this.running = false;
        this.totalConnections = 0;
        this.activeConnections = 0;
    }

    /**
     * 启动服务器
     */
    public void start() {
        if (running) {
            System.out.println("服务器已在运行中");
            return;
        }

        try {
            // 测试数据库连接
            if (!DatabaseUtil.testConnection()) {
                System.err.println("数据库连接失败，服务器启动终止");
                return;
            }

            // 创建服务器socket
            serverSocket = new ServerSocket(port);
            running = true;

            System.out.println("=========================================");
            System.out.println("       Java多线程网络聊天室服务器       ");
            System.out.println("=========================================");
            System.out.println("服务器启动成功！");
            System.out.println("监听端口: " + port);
            System.out.println("最大连接数: " + maxConnections);
            System.out.println("线程池类型: 缓存线程池");
            System.out.println("数据库连接: " + (DatabaseUtil.testConnection() ? "正常" : "异常"));
            System.out.println("=========================================");

            // 启动服务器状态监控线程
            startStatusMonitor();

            // 主循环：接受客户端连接
            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    handleNewConnection(clientSocket);
                } catch (IOException e) {
                    if (running) {
                        System.err.println("接受客户端连接时发生错误: " + e.getMessage());
                    }
                }
            }

        } catch (IOException e) {
            System.err.println("服务器启动失败: " + e.getMessage());
        } finally {
            shutdown();
        }
    }

    /**
     * 处理新的客户端连接
     */
    private void handleNewConnection(Socket clientSocket) {
        if (activeConnections >= maxConnections) {
            System.out.println("连接数已达上限，拒绝新连接: " + clientSocket.getRemoteSocketAddress());
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("关闭被拒绝的连接失败: " + e.getMessage());
            }
            return;
        }

        totalConnections++;
        activeConnections++;

        System.out.println("新客户端连接: " + clientSocket.getRemoteSocketAddress() +
                " (总连接数: " + totalConnections + ", 活跃连接: " + activeConnections + ")");

        // 创建客户端处理器并提交到线程池
        ClientHandler clientHandler = new ClientHandler(clientSocket, messageRouter, databaseManager);
        threadPool.submit(clientHandler);
    }

    /**
     * 启动服务器状态监控线程
     */
    private void startStatusMonitor() {
        Thread monitorThread = new Thread(() -> {
            while (running) {
                try {
                    // 每30秒输出一次服务器状态
                    Thread.sleep(30000);
                    printServerStatus();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });

        monitorThread.setDaemon(true);
        monitorThread.setName("ServerStatusMonitor");
        monitorThread.start();
    }

    /**
     * 打印服务器状态信息
     */
    private void printServerStatus() {
        System.out.println("\n=== 服务器状态 ===");
        System.out.println("运行状态: " + (running ? "运行中" : "已停止"));
        System.out.println("总连接数: " + totalConnections);
        System.out.println("活跃连接数: " + activeConnections);
        System.out.println("线程池状态: " + threadPool.toString());
        System.out.println("数据库连接池: " + DatabaseUtil.getPoolStatus());

        // 输出消息路由器统计
        var stats = messageRouter.getServerStats();
        System.out.println("在线用户数: " + stats.get("onlineUserCount"));
        System.out.println("活跃聊天室数: " + stats.get("activeRoomCount"));
        System.out.println("==================\n");
    }

    /**
     * 停止服务器
     */
    public void stop() {
        System.out.println("正在停止服务器...");
        running = false;

        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("关闭服务器socket失败: " + e.getMessage());
        }

        shutdown();
    }

    /**
     * 关闭服务器并清理资源
     */
    private void shutdown() {
        running = false;

        System.out.println("正在关闭服务器资源...");

        try {
            // 关闭消息路由器
            messageRouter.shutdown();

            // 关闭线程池
            threadPool.shutdown();
            if (!threadPool.awaitTermination(10, TimeUnit.SECONDS)) {
                System.err.println("线程池未能在10秒内关闭，强制关闭");
                threadPool.shutdownNow();
            }

            // 关闭数据库连接池
            DatabaseUtil.shutdown();

            System.out.println("服务器已完全关闭");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            threadPool.shutdownNow();
            System.err.println("关闭服务器时被中断");
        }
    }

    /**
     * 检查服务器是否正在运行
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * 获取服务器端口
     */
    public int getPort() {
        return port;
    }

    /**
     * 获取最大连接数
     */
    public int getMaxConnections() {
        return maxConnections;
    }

    /**
     * 获取当前活跃连接数
     */
    public int getActiveConnections() {
        return activeConnections;
    }

    /**
     * 获取总连接数
     */
    public int getTotalConnections() {
        return totalConnections;
    }

    /**
     * 获取消息路由器
     */
    public MessageRouter getMessageRouter() {
        return messageRouter;
    }

    /**
     * 获取数据库管理器
     */
    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    // 更新连接数的方法
    public void incrementActiveConnections() {
        activeConnections++;
    }

    public void decrementActiveConnections() {
        activeConnections = Math.max(0, activeConnections - 1);
    }

    /**
     * 主方法 - 启动服务器
     */
    public static void main(String[] args) {
        // 加载配置
        ConfigUtil.loadConfig("config/server.properties");

        // 获取配置参数
        int port = ConfigUtil.getInt("server.port", 8888);
        int maxConnections = ConfigUtil.getInt("server.max_connections", 100);

        // 创建并启动服务器
        ChatServer server = new ChatServer(port, maxConnections);

        // 添加关闭钩子
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n接收到关闭信号，正在关闭服务器...");
            server.stop();
        }));

        // 启动服务器
        server.start();
    }
}