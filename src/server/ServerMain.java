package server;

import util.ConfigUtil;

/**
 * 服务器启动入口类
 * 提供服务器的启动和配置功能
 */
public class ServerMain {

    public static void main(String[] args) {
        System.out.println("Java多线程网络聊天室服务器");
        System.out.println("正在启动服务器...\n");

        try {
            // 加载配置文件
            System.out.println("加载配置文件...");
            ConfigUtil.loadConfig("config/server.properties");
            ConfigUtil.loadConfig("database/db_config.properties");

            // 显示配置信息
            displayConfiguration();

            // 验证数据库连接
            System.out.println("\n验证数据库连接...");
            if (!util.DatabaseUtil.testConnection()) {
                System.err.println("❌ 数据库连接失败！");
                System.err.println("请检查数据库配置并确保MySQL服务正在运行");
                return;
            }
            System.out.println("✅ 数据库连接成功");

            // 创建并启动服务器
            int port = ConfigUtil.getInt("server.port", 8888);
            int maxConnections = ConfigUtil.getInt("server.max_connections", 100);

            System.out.println("\n启动服务器...");
            System.out.println("监听端口: " + port);
            System.out.println("最大连接数: " + maxConnections);

            ChatServer server = new ChatServer(port, maxConnections);

            // 添加关闭钩子
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\n=========================================");
                System.out.println("服务器正在关闭...");
                server.stop();
                System.out.println("服务器已关闭");
                System.out.println("=========================================");
            }, "Shutdown-Hook"));

            // 启动服务器
            server.start();

        } catch (Exception e) {
            System.err.println("服务器启动失败: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * 显示当前配置信息
     */
    private static void displayConfiguration() {
        System.out.println("=== 当前配置 ===");
        System.out.println("服务器端口: " + ConfigUtil.getInt("server.port", 8888));
        System.out.println("最大连接数: " + ConfigUtil.getInt("server.max_connections", 100));
        System.out.println("数据库URL: " + ConfigUtil.getString("db.url"));
        System.out.println("数据库用户名: " + ConfigUtil.getString("db.username"));
        System.out.println("===============");
    }
}