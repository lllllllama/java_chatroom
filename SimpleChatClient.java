// 导入必要的Java包
import java.io.*;      // 输入输出流处理
import java.net.*;     // 网络编程相关类
import java.util.Scanner; // 控制台输入处理

/**
 * 简化的聊天客户端演示程序
 *
 * 功能说明：
 * 1. 连接到聊天服务器
 * 2. 支持双向消息通信
 * 3. 使用多线程实现异步消息接收
 * 4. 提供命令行界面进行聊天
 *
 * 技术要点：
 * - Socket网络编程：建立与服务器的连接
 * - 多线程处理：独立线程接收服务器消息
 * - IO流操作：使用BufferedReader和PrintWriter进行消息收发
 * - 异步通信：发送和接收互不阻塞
 *
 * 使用方法：
 * 1. 确保服务器已启动
 * 2. 运行此程序
 * 3. 输入消息进行聊天
 * 4. 输入"exit"退出程序
 */
public class SimpleChatClient {
    // 服务器主机地址（默认为本地主机）
    private static final String SERVER_HOST = "localhost";

    // 服务器端口号（必须与服务器监听端口一致）
    private static final int SERVER_PORT = 8888;

      /**
     * 客户端主入口方法
     *
     * 执行流程：
     * 1. 建立与服务器的Socket连接
     * 2. 初始化网络IO流和控制台输入
     * 3. 启动独立的消息接收线程
     * 4. 进入消息发送循环
     * 5. 处理用户输入和退出命令
     *
     * 异步通信设计：
     * - 主线程：处理用户输入和消息发送
     * - 接收线程：异步接收服务器消息
     * - 守护线程：确保程序能正常退出
     *
     * @param args 命令行参数（本例中未使用）
     */
    public static void main(String[] args) {
        System.out.println("🚀 正在连接到聊天服务器...");

        // 使用try-with-resources自动管理所有网络资源
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("✅ 连接成功!");

            // 创建并启动消息接收线程
            // 这是实现异步通信的关键：发送和接收互不阻塞
            Thread receiverThread = new Thread(() -> {
                try {
                    String message;
                    // 持续读取服务器发送的消息
                    while ((message = in.readLine()) != null) {
                        // 在新行显示接收到的消息
                        System.out.println("\n" + message);
                        // 重新显示输入提示符
                        System.out.print("💬 您的消息: ");
                    }
                } catch (IOException e) {
                    // 连接断开时的友好提示
                    System.err.println("⚠️ 连接已断开");
                }
            });

            // 设置为守护线程：当主线程结束时，这个线程也会自动结束
            receiverThread.setDaemon(true);
            receiverThread.start();

            // 主线程进入消息发送循环
            System.out.print("💬 您的消息: ");
            while (scanner.hasNextLine()) {
                // 读取用户输入的消息
                String message = scanner.nextLine();

                // 检查退出命令（不区分大小写）
                if ("exit".equalsIgnoreCase(message.trim())) {
                    break; // 退出循环，程序结束
                }

                // 将消息发送给服务器
                out.println(message);

                // 继续等待用户输入
                System.out.print("💬 您的消息: ");
            }

        } catch (ConnectException e) {
            // 连接被拒绝异常：服务器未启动或网络不可达
            System.err.println("❌ 无法连接到服务器，请确保服务器已启动");
        } catch (IOException e) {
            // 其他网络IO异常
            System.err.println("❌ 连接错误: " + e.getMessage());
        }

        // 程序结束提示
        System.out.println("👋 客户端已退出");
    }
}