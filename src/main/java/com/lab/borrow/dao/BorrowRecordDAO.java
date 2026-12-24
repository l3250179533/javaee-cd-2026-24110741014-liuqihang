package com.lab.borrow.dao;

import com.lab.borrow.entity.BorrowRecord;
import com.lab.borrow.entity.StatItem;
import com.lab.borrow.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 借用记录数据访问层，负责 borrow_record 表的读写。
 * 列表查询统一三表联查（记录 + 申请人 + 设备）。
 */
public class BorrowRecordDAO {

    private static final String BASE_SELECT =
            "SELECT r.id, r.applicant_id, r.item_id, r.purpose, r.apply_time, r.plan_return_time, "
            + "r.actual_return_time, r.record_status, r.audit_comment, r.create_time, "
            + "u.real_name AS applicant_name, u.username AS applicant_no, "
            + "e.item_name AS item_name, e.item_no AS item_no "
            + "FROM borrow_record r "
            + "LEFT JOIN sys_user u ON r.applicant_id = u.id "
            + "LEFT JOIN equipment_item e ON r.item_id = e.id ";

    /** 查询某申请人的全部记录（学生端）。 */
    public List<BorrowRecord> findByApplicant(Integer applicantId) {
        String sql = BASE_SELECT + "WHERE r.applicant_id = ? ORDER BY r.id DESC";
        return queryList(sql, stmt -> stmt.setInt(1, applicantId));
    }

    /** 全部记录（管理端）。 */
    public List<BorrowRecord> findAll() {
        return queryList(BASE_SELECT + "ORDER BY r.id DESC", stmt -> { });
    }

    /** 按状态筛选（管理端待审核/逾期视图）。 */
    public List<BorrowRecord> findByStatus(String status) {
        return queryList(BASE_SELECT + "WHERE r.record_status = ? ORDER BY r.id DESC",
                stmt -> stmt.setString(1, status));
    }

    /** 按主键查询。 */
    public BorrowRecord findById(Integer id) {
        return queryOne(BASE_SELECT + "WHERE r.id = ?", stmt -> stmt.setInt(1, id));
    }

    /** 统计某学生某设备上未完结（待审核/已通过/逾期）的申请数，用于重复申请校验。 */
    public int countActiveByApplicantAndItem(Integer applicantId, Integer itemId) {
        String sql = "SELECT COUNT(*) FROM borrow_record "
                + "WHERE applicant_id = ? AND item_id = ? "
                + "AND record_status IN ('WAITING', 'PASSED', 'LATE')";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, applicantId);
            ps.setInt(2, itemId);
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

    /** 新增申请：状态默认 WAITING，申请时间为当前时间。 */
    public int insert(BorrowRecord record) {
        String sql = "INSERT INTO borrow_record (applicant_id, item_id, purpose, plan_return_time) "
                + "VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, record.getApplicantId());
            ps.setInt(2, record.getItemId());
            ps.setString(3, record.getPurpose());
            ps.setTimestamp(4, Timestamp.valueOf(record.getPlanReturnTime()));
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.release(ps, conn);
        }
        return 0;
    }

    /** 审批：更新状态并写入审批意见（通过/驳回均由管理员填写意见）。 */
    public int updateAudit(Integer id, String newStatus, String auditComment) {
        String sql = "UPDATE borrow_record SET record_status = ?, audit_comment = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, newStatus);
            ps.setString(2, auditComment);
            ps.setInt(3, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.release(ps, conn);
        }
        return 0;
    }

    /** 归还确认：状态置 FINISHED 并记录实际归还时间。 */
    public int markFinished(Integer id) {
        String sql = "UPDATE borrow_record SET record_status = 'FINISHED', actual_return_time = NOW() "
                + "WHERE id = ?";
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

    /**
     * 批量逾期标记：把已通过但超过预计归还时间的记录置为 LATE。
     *
     * @return 受影响行数
     */
    public int markLate() {
        String sql = "UPDATE borrow_record SET record_status = 'LATE' "
                + "WHERE record_status = 'PASSED' AND plan_return_time < NOW()";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.release(ps, conn);
        }
        return 0;
    }

    /** 按状态聚合记录数（统计页用）。 */
    public List<StatItem> statByStatus() {
        String sql = "SELECT record_status, COUNT(*) AS cnt FROM borrow_record "
                + "GROUP BY record_status";
        List<StatItem> rows = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                rows.add(new StatItem(rs.getString("record_status"), rs.getInt("cnt"), 0));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.release(rs, ps, conn);
        }
        return rows;
    }

    /** 待审核申请数（管理端首页角标）。 */
    public int countWaiting() {
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE record_status = 'WAITING'";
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

    // ----------------------------------------------------------
    // 内部通用查询：回调式绑定参数，避免复制四份 try-catch
    // ----------------------------------------------------------

    private interface Binder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    private List<BorrowRecord> queryList(String sql, Binder binder) {
        List<BorrowRecord> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            binder.bind(ps);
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

    private BorrowRecord queryOne(String sql, Binder binder) {
        List<BorrowRecord> list = queryList(sql, binder);
        return list.isEmpty() ? null : list.get(0);
    }

    private BorrowRecord mapRow(ResultSet rs) throws SQLException {
        BorrowRecord record = new BorrowRecord();
        record.setId(rs.getInt("id"));
        record.setApplicantId(rs.getInt("applicant_id"));
        record.setItemId(rs.getInt("item_id"));
        record.setPurpose(rs.getString("purpose"));

        Timestamp apply = rs.getTimestamp("apply_time");
        if (apply != null) record.setApplyTime(apply.toLocalDateTime());

        Timestamp plan = rs.getTimestamp("plan_return_time");
        if (plan != null) record.setPlanReturnTime(plan.toLocalDateTime());

        Timestamp actual = rs.getTimestamp("actual_return_time");
        if (actual != null) record.setActualReturnTime(actual.toLocalDateTime());

        record.setRecordStatus(rs.getString("record_status"));
        record.setAuditComment(rs.getString("audit_comment"));

        Timestamp created = rs.getTimestamp("create_time");
        if (created != null) record.setCreateTime(created.toLocalDateTime());

        record.setApplicantName(rs.getString("applicant_name"));
        record.setApplicantNo(rs.getString("applicant_no"));
        record.setItemName(rs.getString("item_name"));
        record.setItemNo(rs.getString("item_no"));
        return record;
    }
}
