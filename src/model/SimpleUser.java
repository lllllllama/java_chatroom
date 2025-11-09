package model;

/**
 * 简化的用户模型类 - 用于演示
 */
public class User {
    private String username;
    private String password;
    private boolean online;

    public User() {}

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.online = false;
    }

    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }

    @Override
    public String toString() {
        return "User{username='" + username + "', online=" + online + "}";
    }
}