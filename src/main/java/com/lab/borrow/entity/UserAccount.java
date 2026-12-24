package com.lab.borrow.entity;

import java.time.LocalDateTime;

/**
 * 系统用户实体，对应表 sys_user。
 * 角色取值：ADMIN（管理员）/ STUDENT（学生）。
 */
public class UserAccount {

    private Integer id;
    private String username;
    private String passwordHash;
    private String realName;
    private String role;
    private LocalDateTime createTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    /** 是否管理员角色。 */
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    /** 角色中文名，供页面显示。 */
    public String getRoleText() {
        return isAdmin() ? "管理员" : "学生";
    }
}
