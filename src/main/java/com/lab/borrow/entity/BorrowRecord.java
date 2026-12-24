package com.lab.borrow.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 借用记录实体，对应表 borrow_record。
 * 状态取值：WAITING（待审核）/ PASSED（已通过）/ DENIED（已驳回）
 *          / FINISHED（已归还）/ LATE（逾期未还）。
 * 与旧版差异：新增 purpose（借用用途）、audit_comment（审批意见）。
 */
public class BorrowRecord {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Integer id;
    private Integer applicantId;
    private Integer itemId;
    private String purpose;
    private LocalDateTime applyTime;
    private LocalDateTime planReturnTime;
    private LocalDateTime actualReturnTime;
    private String recordStatus;
    private String auditComment;
    private LocalDateTime createTime;

    // 联表查询辅助字段（非数据库列）
    private String applicantName;   // 申请人姓名
    private String applicantNo;     // 申请人账号
    private String itemName;        // 设备名称
    private String itemNo;          // 设备编号

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getApplicantId() {
        return applicantId;
    }

    public void setApplicantId(Integer applicantId) {
        this.applicantId = applicantId;
    }

    public Integer getItemId() {
        return itemId;
    }

    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public LocalDateTime getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(LocalDateTime applyTime) {
        this.applyTime = applyTime;
    }

    public LocalDateTime getPlanReturnTime() {
        return planReturnTime;
    }

    public void setPlanReturnTime(LocalDateTime planReturnTime) {
        this.planReturnTime = planReturnTime;
    }

    public LocalDateTime getActualReturnTime() {
        return actualReturnTime;
    }

    public void setActualReturnTime(LocalDateTime actualReturnTime) {
        this.actualReturnTime = actualReturnTime;
    }

    public String getRecordStatus() {
        return recordStatus;
    }

    public void setRecordStatus(String recordStatus) {
        this.recordStatus = recordStatus;
    }

    public String getAuditComment() {
        return auditComment;
    }

    public void setAuditComment(String auditComment) {
        this.auditComment = auditComment;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public void setApplicantName(String applicantName) {
        this.applicantName = applicantName;
    }

    public String getApplicantNo() {
        return applicantNo;
    }

    public void setApplicantNo(String applicantNo) {
        this.applicantNo = applicantNo;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getItemNo() {
        return itemNo;
    }

    public void setItemNo(String itemNo) {
        this.itemNo = itemNo;
    }

    /** 状态中文名。 */
    public String getStatusText() {
        if (recordStatus == null) {
            return "未知";
        }
        switch (recordStatus) {
            case "WAITING":  return "待审核";
            case "PASSED":   return "已通过";
            case "DENIED":   return "已驳回";
            case "FINISHED": return "已归还";
            case "LATE":     return "逾期未还";
            default:         return recordStatus;
        }
    }

    public String getApplyTimeText() {
        return applyTime == null ? "" : applyTime.format(FMT);
    }

    public String getPlanReturnTimeText() {
        return planReturnTime == null ? "" : planReturnTime.format(FMT);
    }

    public String getActualReturnTimeText() {
        return actualReturnTime == null ? "" : actualReturnTime.format(FMT);
    }

    /** 是否逾期：已通过但超过预计归还时间仍未归还。 */
    public boolean isLate() {
        return "PASSED".equals(recordStatus)
                && planReturnTime != null
                && LocalDateTime.now().isAfter(planReturnTime);
    }

    /** 该记录是否处于可结束状态（管理员可执行归还确认）。 */
    public boolean isReturnable() {
        return "PASSED".equals(recordStatus) || "LATE".equals(recordStatus);
    }
}
