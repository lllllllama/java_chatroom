package ui;

import client.ChatClient;
import util.ConfigUtil;

import javax.swing.*;

/**
 * 聊天应用程序启动类
 * 负责启动Swing图形界面版本
 */
public class ChatApplication {

    private static ChatApplication instance;
    private LoginFrame loginFrame;

    public static void main(String[] args) {
        // 设置系统外观
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("无法设置系统外观: " + e.getMessage());
        }

        // 在事件调度线程中启动应用
        SwingUtilities.invokeLater(() -> {
            instance = new ChatApplication();
            instance.start();
        });
    }

    /**
     * 启动应用程序
     */
    private void start() {
        try {
            // 加载配置
            loadConfiguration();

            // 创建登录界面
            loginFrame = new LoginFrame();
            loginFrame.setVisible(true);

        } catch (Exception e) {
            System.err.println("启动聊天应用程序失败: " + e.getMessage());
            e.printStackTrace();

            // 显示错误对话框
            JOptionPane.showMessageDialog(null,
                "启动聊天应用程序失败: " + e.getMessage() + "\n\n请检查Java环境和配置文件。",
                "启动错误",
                JOptionPane.ERROR_MESSAGE);

            System.exit(1);
        }
    }

    /**
     * 加载配置
     */
    private void loadConfiguration() {
        try {
            // 加载客户端配置
            ConfigUtil.loadConfig("config/client.properties");
            System.out.println("已加载客户端配置文件");
        } catch (Exception e) {
            System.out.println("未找到客户端配置文件，使用默认配置");
        }

        try {
            // 加载数据库配置
            ConfigUtil.loadConfig("database/db_config.properties");
            System.out.println("已加载数据库配置文件");
        } catch (Exception e) {
            System.out.println("未找到数据库配置文件，使用默认配置");
        }
    }

    /**
     * 获取应用程序实例
     */
    public static ChatApplication getInstance() {
        return instance;
    }

    /**
     * 显示登录界面
     */
    public void showLoginFrame() {
        if (loginFrame != null) {
            loginFrame.setVisible(true);
        } else {
            loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        }
    }

    /**
     * 隐藏登录界面
     */
    public void hideLoginFrame() {
        if (loginFrame != null) {
            loginFrame.setVisible(false);
        }
    }

    /**
     * 退出应用程序
     */
    public void exit() {
        int result = JOptionPane.showConfirmDialog(
            null,
            "确定要退出Java聊天室吗？",
            "退出确认",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (result == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}