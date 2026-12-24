package com.lab.borrow.entity;

/**
 * 统计行（用于统计页的分组聚合结果）。
 * label 为分组名（如设备分类、记录状态），metricA/metricB 为对应聚合值。
 */
public class StatItem {

    private String label;
    private int metricA;
    private int metricB;

    public StatItem(String label, int metricA, int metricB) {
        this.label = label;
        this.metricA = metricA;
        this.metricB = metricB;
    }

    public String getLabel() {
        return label;
    }

    public int getMetricA() {
        return metricA;
    }

    public int getMetricB() {
        return metricB;
    }
}
