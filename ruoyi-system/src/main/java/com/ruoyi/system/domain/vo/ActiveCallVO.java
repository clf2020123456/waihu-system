package com.ruoyi.system.domain.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 实时通话状态VO
 * 
 * @author ruoyi
 */
public class ActiveCallVO implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long userId;

    /** 客户名称 */
    private String customerName;

    /** 电话号码 */
    private String phone;

    /** 消费金额 */
    private Double consumptionAmount;

    /** 备注 */
    private String remark;

    /** 通话开始时间 */
    private Date callStartTime;

    /** 任务ID */
    private Long taskId;

    /** 任务名称 */
    private String taskName;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Double getConsumptionAmount() {
        return consumptionAmount;
    }

    public void setConsumptionAmount(Double consumptionAmount) {
        this.consumptionAmount = consumptionAmount;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Date getCallStartTime() {
        return callStartTime;
    }

    public void setCallStartTime(Date callStartTime) {
        this.callStartTime = callStartTime;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    @Override
    public String toString() {
        return "ActiveCallVO{" +
                "userId=" + userId +
                ", customerName='" + customerName + '\'' +
                ", phone='" + phone + '\'' +
                ", consumptionAmount=" + consumptionAmount +
                ", remark='" + remark + '\'' +
                ", callStartTime=" + callStartTime +
                ", taskId=" + taskId +
                ", taskName='" + taskName + '\'' +
                '}';
    }
}

