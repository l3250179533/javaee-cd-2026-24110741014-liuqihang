package com.lab.borrow.dao;

import com.lab.borrow.entity.EquipmentItem;
import com.lab.borrow.entity.StatItem;
import com.lab.borrow.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 设备数据访问层，负责 equipment_item 表的读写。
 * 支持按分类筛选（学生端下拉）、按分类聚合统计（管理端统计页）。
 */
public class EquipmentItemDAO {

    private static final String COLS =
            "id, item_no, item_name, category, location, total_qty, item_status, description, create_time";

    /**
     * 查询设备列表。
     *
     * @param category 分类筛选条件，null 或 "all" 表示不过滤
     */
    public List<EquipmentItem> findAll(String category) {
        boolean filtered = category != null && !category.isBlank() && !"all".equals(category);
        String sql = "SELECT " + COLS + " FROM equipment_item"
                + (filtered ? " WHERE category = ?" : "")
                + " ORDER BY id DESC";
        List<EquipmentItem> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            if (filtered) {
                ps.setString(1, category);
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.release(rs, ps, conn);
        }
        return list;
    }

    /** 查询全部设备（管理端，不过滤）。 */
    public List<EquipmentItem> findAll() {
        return findAll(null);
    }

    /** 按主键查询。 */
    public EquipmentItem findById(Integer id) {
        String sql = "SELECT " + COLS + " FROM equipment_item WHERE id = ?";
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

    /** 全部分类名（学生端筛选下拉用）。 */
    public List<String> listCategories() {
        String sql = "SELECT DISTINCT category FROM equipment_item ORDER BY category";
        List<String> categories = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                categories.add(rs.getString(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.release(rs, ps, conn);
        }
        return categories;
    }

    /** 在库可借的设备种类数。 */
    public int countInStock() {
        String sql = "SELECT COUNT(*) FROM equipment_item WHERE item_status = 'IN_STOCK' AND total_qty > 0";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.release(rs, ps, conn);
        }
        return 0;
    }

    /** 指定状态的设备种类数（统计页看板用）。 */
    public int countByStatus(String itemStatus) {
        String sql = "SELECT COUNT(*) FROM equipment_item WHERE item_status = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, itemStatus);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.release(rs, ps, conn);
        }
        return 0;
    }

    /** 库存为 0 的设备种类数（含已全部借出与维修停用）。 */
    public int countEmptyStock() {
        String sql = "SELECT COUNT(*) FROM equipment_item WHERE total_qty = 0";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.release(rs, ps, conn);
        }
        return 0;
    }

    /** 新增设备。 */
    public int insert(EquipmentItem item) {
        String sql = "INSERT INTO equipment_item "
                + "(item_no, item_name, category, location, total_qty, item_status, description) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            fillParams(ps, item);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.release(ps, conn);
        }
        return 0;
    }

    /** 更新设备。 */
    public int update(EquipmentItem item) {
        String sql = "UPDATE equipment_item SET "
                + "item_no=?, item_name=?, category=?, location=?, total_qty=?, item_status=?, description=? "
                + "WHERE id=?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            fillParams(ps, item);
            ps.setInt(8, item.getId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.release(ps, conn);
        }
        return 0;
    }

    /** 删除设备（借用记录有外键约束，有关联记录时删除会失败并返回0）。 */
    public int delete(Integer id) {
        String sql = "DELETE FROM equipment_item WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.release(ps, conn);
        }
        return 0;
    }

    /** 按分类聚合：分类、设备种类数、库存总量（统计页用）。 */
    public List<StatItem> statByCategory() {
        String sql = "SELECT category, COUNT(*) AS kinds, SUM(total_qty) AS qty "
                + "FROM equipment_item GROUP BY category ORDER BY category";
        List<StatItem> rows = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                rows.add(new StatItem(rs.getString("category"), rs.getInt("kinds"), rs.getInt("qty")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.release(rs, ps, conn);
        }
        return rows;
    }

    private void fillParams(PreparedStatement ps, EquipmentItem item) throws SQLException {
        ps.setString(1, item.getItemNo());
        ps.setString(2, item.getItemName());
        ps.setString(3, item.getCategory());
        ps.setString(4, item.getLocation());
        ps.setInt(5, item.getTotalQty() == null ? 1 : item.getTotalQty());
        ps.setString(6, item.getItemStatus());
        ps.setString(7, item.getDescription());
    }

    private EquipmentItem mapRow(ResultSet rs) throws SQLException {
        EquipmentItem item = new EquipmentItem();
        item.setId(rs.getInt("id"));
        item.setItemNo(rs.getString("item_no"));
        item.setItemName(rs.getString("item_name"));
        item.setCategory(rs.getString("category"));
        item.setLocation(rs.getString("location"));
        item.setTotalQty(rs.getInt("total_qty"));
        item.setItemStatus(rs.getString("item_status"));
        item.setDescription(rs.getString("description"));
        Timestamp ts = rs.getTimestamp("create_time");
        if (ts != null) {
            item.setCreateTime(ts.toLocalDateTime());
        }
        return item;
    }
}
