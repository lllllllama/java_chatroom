package util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * 配置文件工具类
 * 提供配置文件读取和管理功能
 */
public class ConfigUtil {

    private static Properties properties = new Properties();
    private static final String DEFAULT_CONFIG_FILE = "config.properties";

    // 静态初始化块
    static {
        loadDefaultConfig();
    }

    /**
     * 加载默认配置文件
     */
    private static void loadDefaultConfig() {
        try (InputStream input = ConfigUtil.class.getClassLoader().getResourceAsStream(DEFAULT_CONFIG_FILE)) {
            if (input != null) {
                properties.load(input);
                System.out.println("默认配置文件加载成功: " + DEFAULT_CONFIG_FILE);
            } else {
                System.out.println("默认配置文件未找到: " + DEFAULT_CONFIG_FILE);
            }
        } catch (IOException ex) {
            System.err.println("加载默认配置文件失败: " + ex.getMessage());
        }
    }

    /**
     * 加载指定的配置文件
     */
    public static void loadConfig(String configFile) {
        try (InputStream input = ConfigUtil.class.getClassLoader().getResourceAsStream(configFile)) {
            if (input != null) {
                Properties newProps = new Properties();
                newProps.load(input);
                // 合并配置，新配置覆盖旧配置
                properties.putAll(newProps);
                System.out.println("配置文件加载成功: " + configFile);
            } else {
                System.err.println("配置文件未找到: " + configFile);
            }
        } catch (IOException ex) {
            System.err.println("加载配置文件失败: " + ex.getMessage());
        }
    }

    /**
     * 获取字符串配置值
     */
    public static String getString(String key) {
        return properties.getProperty(key);
    }

    /**
     * 获取字符串配置值，如果不存在则返回默认值
     */
    public static String getString(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * 获取整数配置值
     */
    public static int getInt(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("配置项不存在: " + key);
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("配置项格式错误，应为整数: " + key + " = " + value);
        }
    }

    /**
     * 获取整数配置值，如果不存在或格式错误则返回默认值
     */
    public static int getInt(String key, int defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            System.err.println("配置项格式错误，使用默认值: " + key + " = " + value + " -> " + defaultValue);
            return defaultValue;
        }
    }

    /**
     * 获取长整数配置值
     */
    public static long getLong(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("配置项不存在: " + key);
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("配置项格式错误，应为长整数: " + key + " = " + value);
        }
    }

    /**
     * 获取长整数配置值，如果不存在或格式错误则返回默认值
     */
    public static long getLong(String key, long defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            System.err.println("配置项格式错误，使用默认值: " + key + " = " + value + " -> " + defaultValue);
            return defaultValue;
        }
    }

    /**
     * 获取布尔配置值
     */
    public static boolean getBoolean(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("配置项不存在: " + key);
        }
        return Boolean.parseBoolean(value);
    }

    /**
     * 获取布尔配置值，如果不存在则返回默认值
     */
    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }

    /**
     * 获取双精度浮点数配置值
     */
    public static double getDouble(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("配置项不存在: " + key);
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("配置项格式错误，应为数字: " + key + " = " + value);
        }
    }

    /**
     * 获取双精度浮点数配置值，如果不存在或格式错误则返回默认值
     */
    public static double getDouble(String key, double defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            System.err.println("配置项格式错误，使用默认值: " + key + " = " + value + " -> " + defaultValue);
            return defaultValue;
        }
    }

    /**
     * 检查配置项是否存在
     */
    public static boolean containsKey(String key) {
        return properties.containsKey(key);
    }

    /**
     * 设置配置项
     */
    public static void setProperty(String key, String value) {
        properties.setProperty(key, value);
    }

    /**
     * 获取所有配置项
     */
    public static Properties getAllProperties() {
        return new Properties(properties);
    }

    /**
     * 打印所有配置项
     */
    public static void printAllProperties() {
        System.out.println("=== 当前配置项 ===");
        for (String key : properties.stringPropertyNames()) {
            System.out.println(key + " = " + properties.getProperty(key));
        }
        System.out.println("==================");
    }

    /**
     * 从系统环境变量获取配置值
     */
    public static String getFromEnvironment(String key) {
        return System.getenv(key);
    }

    /**
     * 从系统属性获取配置值
     */
    public static String getFromSystemProperty(String key) {
        return System.getProperty(key);
    }

    /**
     * 优先级获取配置值：系统属性 > 环境变量 > 配置文件 > 默认值
     */
    public static String getValueWithPriority(String key, String defaultValue) {
        // 1. 系统属性
        String value = System.getProperty(key);
        if (value != null) {
            return value;
        }

        // 2. 环境变量
        value = System.getenv(key);
        if (value != null) {
            return value;
        }

        // 3. 配置文件
        value = properties.getProperty(key);
        if (value != null) {
            return value;
        }

        // 4. 默认值
        return defaultValue;
    }

    /**
     * 重新加载配置文件
     */
    public static void reload() {
        properties.clear();
        loadDefaultConfig();
    }
}