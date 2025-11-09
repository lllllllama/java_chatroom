package util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日期时间工具类
 * 提供日期格式化、转换等常用方法
 */
public class DateUtil {

    // 常用日期格式
    public static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd";
    public static final String DEFAULT_TIME_FORMAT = "HH:mm:ss";
    public static final String DEFAULT_DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String COMPACT_DATETIME_FORMAT = "yyyyMMddHHmmss";
    public static final String CHINESE_DATETIME_FORMAT = "yyyy年MM月dd日 HH:mm:ss";
    public static final String CHINESE_DATE_FORMAT = "yyyy年MM月dd日";
    public static final String CHINESE_TIME_FORMAT = "HH时mm分ss秒";

    // 线程安全的日期格式化器
    private static final ThreadLocal<SimpleDateFormat> dateFormatter = new ThreadLocal<SimpleDateFormat>() {
        @Override
        protected SimpleDateFormat initialValue() {
            return new SimpleDateFormat(DEFAULT_DATE_FORMAT);
        }
    };

    private static final ThreadLocal<SimpleDateFormat> timeFormatter = new ThreadLocal<SimpleDateFormat>() {
        @Override
        protected SimpleDateFormat initialValue() {
            return new SimpleDateFormat(DEFAULT_TIME_FORMAT);
        }
    };

    private static final ThreadLocal<SimpleDateFormat> datetimeFormatter = new ThreadLocal<SimpleDateFormat>() {
        @Override
        protected SimpleDateFormat initialValue() {
            return new SimpleDateFormat(DEFAULT_DATETIME_FORMAT);
        }
    };

    private static final ThreadLocal<SimpleDateFormat> chineseDatetimeFormatter = new ThreadLocal<SimpleDateFormat>() {
        @Override
        protected SimpleDateFormat initialValue() {
            return new SimpleDateFormat(CHINESE_DATETIME_FORMAT);
        }
    };

    /**
     * 格式化日期
     */
    public static String formatDate(Date date) {
        if (date == null) {
            return "";
        }
        return dateFormatter.get().format(date);
    }

    /**
     * 格式化时间
     */
    public static String formatTime(Date date) {
        if (date == null) {
            return "";
        }
        return timeFormatter.get().format(date);
    }

    /**
     * 格式化日期时间
     */
    public static String formatDateTime(Date date) {
        if (date == null) {
            return "";
        }
        return datetimeFormatter.get().format(date);
    }

    /**
     * 格式化为中文日期时间
     */
    public static String formatChineseDateTime(Date date) {
        if (date == null) {
            return "";
        }
        return chineseDatetimeFormatter.get().format(date);
    }

    /**
     * 自定义格式格式化日期
     */
    public static String format(Date date, String pattern) {
        if (date == null || pattern == null) {
            return "";
        }
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        return sdf.format(date);
    }

    /**
     * 解析日期字符串
     */
    public static Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            return dateFormatter.get().parse(dateStr);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * 解析时间字符串
     */
    public static Date parseTime(String timeStr) {
        if (timeStr == null || timeStr.trim().isEmpty()) {
            return null;
        }
        try {
            return timeFormatter.get().parse(timeStr);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * 解析日期时间字符串
     */
    public static Date parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            return null;
        }
        try {
            return datetimeFormatter.get().parse(dateTimeStr);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * 自定义格式解析日期字符串
     */
    public static Date parse(String dateStr, String pattern) {
        if (dateStr == null || dateStr.trim().isEmpty() || pattern == null) {
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(pattern);
            return sdf.parse(dateStr);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * 获取当前时间戳
     */
    public static long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    /**
     * 获取当前日期
     */
    public static Date getCurrentDate() {
        return new Date();
    }

    /**
     * 格式化时间戳为可读格式
     */
    public static String formatTimestamp(long timestamp) {
        return formatDateTime(new Date(timestamp));
    }

    /**
     * 格式化时间戳为友好格式（如：刚刚、5分钟前、1小时前等）
     */
    public static String formatTimeFriendly(long timestamp) {
        long now = System.currentTimeMillis();
        long diff = now - timestamp;

        if (diff < 0) {
            return formatDateTime(new Date(timestamp));
        }

        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (seconds < 60) {
            return "刚刚";
        } else if (minutes < 60) {
            return minutes + "分钟前";
        } else if (hours < 24) {
            return hours + "小时前";
        } else if (days < 7) {
            return days + "天前";
        } else {
            return formatDateTime(new Date(timestamp));
        }
    }

    /**
     * 检查日期字符串是否为有效格式
     */
    public static boolean isValidDate(String dateStr) {
        return parseDate(dateStr) != null;
    }

    /**
     * 检查日期时间字符串是否为有效格式
     */
    public static boolean isValidDateTime(String dateTimeStr) {
        return parseDateTime(dateTimeStr) != null;
    }

    /**
     * 获取今天的开始时间（00:00:00）
     */
    public static Date getTodayStart() {
        Date now = new Date();
        String todayStr = formatDate(now) + " 00:00:00";
        return parseDateTime(todayStr);
    }

    /**
     * 获取今天的结束时间（23:59:59）
     */
    public static Date getTodayEnd() {
        Date now = new Date();
        String todayStr = formatDate(now) + " 23:59:59";
        return parseDateTime(todayStr);
    }
}