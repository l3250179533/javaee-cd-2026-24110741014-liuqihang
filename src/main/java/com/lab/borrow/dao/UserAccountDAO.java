package com.lab.borrow.dao;

import com.lab.borrow.entity.UserAccount;
import com.lab.borrow.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * 用户数据访问层，负责 sys_user 表的读写。
 */
public class UserAccountDAO {

    private static final String COLS =
            "id, username, password_hash, real_name, role, create_time";

    /** 按账号查询（登录与注册查重用）。 */
    public UserAccount findByUsername(String username) {
        String sql = "SELECT " + COLS + " FROM sys_user WHERE username = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.release(rs, ps, conn);
        }
        return null;
    }

    /** 按主键查询。 */
    public UserAccount findById(Integer id) {
        String sql = "SELECT " + COLS + " FROM sys_user WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.release(rs, ps, conn);
        }
        return null;
    }

    /** 新增用户（注册），角色固定为 STUDENT。 */
    public int insert(UserAccount account) {
        String sql = "INSERT INTO sys_user (username, password_hash, real_name, role) VALUES (?, ?, ?, 'STUDENT')";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, account.getUsername());
            ps.setString(2, account.getPasswordHash());
            ps.setString(3, account.getRealName());
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.release(ps, conn);
        }
        return 0;
    }

    private UserAccount mapRow(ResultSet rs) throws SQLException {
        UserAccount account = new UserAccount();
        account.setId(rs.getInt("id"));
        account.setUsername(rs.getString("username"));
        account.setPasswordHash(rs.getString("password_hash"));
        account.setRealName(rs.getString("real_name"));
        account.setRole(rs.getString("role"));
        Timestamp ts = rs.getTimestamp("create_time");
        if (ts != null) {
            account.setCreateTime(ts.toLocalDateTime());
        }
        return account;
    }
}
