package model;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

/**
 * 聊天室实体类
 * 表示聊天系统中的聊天室信息
 */
public class ChatRoom implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;                 // 聊天室ID
    private String name;               // 聊天室名称
    private String description;        // 聊天室描述
    private String creatorId;          // 创建者ID
    private int maxMembers;            // 最大成员数
    private boolean isPrivate;         // 是否为私有聊天室
    private Timestamp createTime;      // 创建时间
    private Timestamp updateTime;      // 更新时间
    private Set<String> members;       // 成员用户名集合
    private int currentMemberCount;    // 当前成员数量
    private RoomStatus status;         // 聊天室状态

    // 聊天室状态枚举
    public enum RoomStatus {
        ACTIVE("活跃"),
        INACTIVE("非活跃"),
        ARCHIVED("已归档"),
        BANNED("被封禁");

        private final String description;

        RoomStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // 成员角色枚举
    public enum MemberRole {
        OWNER("群主"),
        ADMIN("管理员"),
        MEMBER("普通成员");

        private final String description;

        MemberRole(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // 默认构造函数
    public ChatRoom() {
        this.maxMembers = 100;
        this.isPrivate = false;
        this.members = new HashSet<>();
        this.currentMemberCount = 0;
        this.status = RoomStatus.ACTIVE;
        this.createTime = new Timestamp(System.currentTimeMillis());
        this.updateTime = new Timestamp(System.currentTimeMillis());
    }

    // 构造函数
    public ChatRoom(String id, String name, String creatorId) {
        this();
        this.id = id;
        this.name = name;
        this.creatorId = creatorId;
    }

    // 构造函数（完整信息）
    public ChatRoom(String id, String name, String description, String creatorId,
                   int maxMembers, boolean isPrivate) {
        this(id, name, creatorId);
        this.description = description;
        this.maxMembers = maxMembers;
        this.isPrivate = isPrivate;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.updateTime = new Timestamp(System.currentTimeMillis());
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.updateTime = new Timestamp(System.currentTimeMillis());
    }

    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
    }

    public int getMaxMembers() {
        return maxMembers;
    }

    public void setMaxMembers(int maxMembers) {
        this.maxMembers = maxMembers;
        this.updateTime = new Timestamp(System.currentTimeMillis());
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    public void setPrivate(boolean isPrivate) {
        this.isPrivate = isPrivate;
        this.updateTime = new Timestamp(System.currentTimeMillis());
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }

    public Timestamp getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Timestamp updateTime) {
        this.updateTime = updateTime;
    }

    public Set<String> getMembers() {
        return members;
    }

    public void setMembers(Set<String> members) {
        this.members = members;
        this.currentMemberCount = members != null ? members.size() : 0;
        this.updateTime = new Timestamp(System.currentTimeMillis());
    }

    public int getCurrentMemberCount() {
        return currentMemberCount;
    }

    public void setCurrentMemberCount(int currentMemberCount) {
        this.currentMemberCount = currentMemberCount;
        this.updateTime = new Timestamp(System.currentTimeMillis());
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
        this.updateTime = new Timestamp(System.currentTimeMillis());
    }

    // 便捷方法：从字符串设置状态
    public void setStatusFromString(String statusStr) {
        try {
            this.status = RoomStatus.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            this.status = RoomStatus.ACTIVE;
        }
    }

    // 添加成员
    public boolean addMember(String username) {
        if (members == null) {
            members = new HashSet<>();
        }

        if (currentMemberCount >= maxMembers) {
            return false; // 已达到最大成员数
        }

        boolean added = members.add(username);
        if (added) {
            currentMemberCount++;
            this.updateTime = new Timestamp(System.currentTimeMillis());
        }
        return added;
    }

    // 移除成员
    public boolean removeMember(String username) {
        if (members == null) {
            return false;
        }

        boolean removed = members.remove(username);
        if (removed) {
            currentMemberCount--;
            this.updateTime = new Timestamp(System.currentTimeMillis());
        }
        return removed;
    }

    // 检查是否为成员
    public boolean isMember(String username) {
        return members != null && members.contains(username);
    }

    // 检查是否已满员
    public boolean isFull() {
        return currentMemberCount >= maxMembers;
    }

    // 获取剩余名额
    public int getAvailableSlots() {
        return maxMembers - currentMemberCount;
    }

    // 判断是否为活跃状态
    public boolean isActive() {
        return status == RoomStatus.ACTIVE;
    }

    // 判断是否为私有聊天室
    public boolean isPublic() {
        return !isPrivate;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        ChatRoom chatRoom = (ChatRoom) obj;
        return id != null && id.equals(chatRoom.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "ChatRoom{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", creatorId='" + creatorId + '\'' +
                ", memberCount=" + currentMemberCount + "/" + maxMembers +
                ", status=" + status +
                '}';
    }
}