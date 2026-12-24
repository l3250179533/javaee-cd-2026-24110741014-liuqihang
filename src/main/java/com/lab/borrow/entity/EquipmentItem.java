package com.lab.borrow.entity;

import java.time.LocalDateTime;

/**
 * 设备实体，对应表 equipment_item。
 * 状态取值：IN_STOCK（在库可借）/ LENT（全部借出）/ FIXING（维修中）。
 * 与旧版差异：新增分类 category 与存放位置 location。
 */
public class EquipmentItem {

    private Integer id;
    private String itemNo;
    private String itemName;
    private String category;
    private String location;
    private Integer totalQty;
    private String itemStatus;
    private String description;
    private LocalDateTime createTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getItemNo() {
        return itemNo;
    }

    public void setItemNo(String itemNo) {
        this.itemNo = itemNo;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getTotalQty() {
        return totalQty;
    }

    public void setTotalQty(Integer totalQty) {
        this.totalQty = totalQty;
    }

    public String getItemStatus() {
        return itemStatus;
    }

    public void setItemStatus(String itemStatus) {
        this.itemStatus = itemStatus;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    /** 状态中文名。 */
    public String getStatusText() {
        if (itemStatus == null) {
            return "未知";
        }
        switch (itemStatus) {
            case "IN_STOCK": return "在库可借";
            case "LENT":     return "已全部借出";
            case "FIXING":   return "维修中";
            default:         return itemStatus;
        }
    }

    /** 当前是否可发起借用：在库且有剩余库存。 */
    public boolean isBorrowable() {
        return "IN_STOCK".equals(itemStatus) && totalQty != null && totalQty > 0;
    }
}
