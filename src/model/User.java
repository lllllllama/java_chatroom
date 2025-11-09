package model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * 用户实体类
 * 表示聊天系统中的用户信息
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;                    // 用户ID
    private String username;           // 用户名
    private String password;           // 密码（加密后的）
    private String nickname;           // 昵称
    private String email;              // 邮箱
    private String avatar;             // 头像URL
    private Timestamp createTime;      // 创建时间
    private Timestamp lastLogin;       // 最后登录时间
    private UserStatus status;         // 用户状态

    // 用户状态枚举
    public enum UserStatus {
        ONLINE("在线"),
        OFFLINE("离线"),
        BUSY("忙碌"),
        INVISIBLE("隐身");

        private final String description;

        UserStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // 默认构造函数
    public User() {
        this.status = UserStatus.OFFLINE;
    }

    // 构造函数
    public User(int id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.status = UserStatus.OFFLINE;
    }

    // 构造函数（用于注册）
    public User(String username, String password, String nickname, String email) {
        this.username = username;
        this.password = password;
        this.nickname = nickname;
        this.email = email;
        this.status = UserStatus.OFFLINE;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNickname() {
        return nickname != null ? nickname : username;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }

    public Timestamp getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(Timestamp lastLogin) {
        this.lastLogin = lastLogin;
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
    }

    // 便捷方法：从字符串状态设置状态
    public void setStatusFromString(String statusStr) {
        try {
            this.status = UserStatus.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            this.status = UserStatus.OFFLINE;
        }
    }

    // 判断用户是否在线
    public boolean isOnline() {
        return status == UserStatus.ONLINE;
    }

    // 判断用户是否忙碌
    public boolean isBusy() {
        return status == UserStatus.BUSY;
    }

    // 判断用户是否隐身
    public boolean isInvisible() {
        return status == UserStatus.INVISIBLE;
    }

    // 获取显示名称
    public String getDisplayName() {
        return nickname != null && !nickname.trim().isEmpty() ? nickname : username;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        User user = (User) obj;
        return id == user.id || (username != null && username.equals(user.username));
    }

    @Override
    public int hashCode() {
        return id != 0 ? Integer.hashCode(id) : (username != null ? username.hashCode() : 0);
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", nickname='" + nickname + '\'' +
                ", status=" + status +
                '}';
    }
}