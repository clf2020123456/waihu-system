package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 任务客户关联对象 task_customer_relation
 *
 * @author ruoyi
 * @date 2025-09-30
 */
public class TaskCustomerRelation extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 客户ID */
    @Excel(name = "客户ID")
    private Long customerId;

    /** 任务ID */
    @Excel(name = "任务ID")
    private Long taskId;

    /** 状态 */
    @Excel(name = "状态")
    private String status;

    /** 类型（1电话 2短信） */
    @Excel(name = "类型", readConverterExp = "1=电话,2=短信")
    private String type;

    /** 客户名称 */
    @Excel(name = "客户名称")
    private String customerName;

    /** 手机号码 */
    @Excel(name = "手机号码")
    private String phone;

    /** 批次号 */
    @Excel(name = "批次号")
    private String batchNo;

    /** 标签 */
    @Excel(name = "标签")
    private String tags;

    /** 短信状态 */
    @Excel(name = "短信状态")
    private String smsStatus;

    /** 消费金额 */
    @Excel(name = "消费金额")
    private Long consumptionAmount;

    /** 客户备注 */
    @Excel(name = "客户备注")
    private String customerRemark;

    @Excel(name = "客户备注")
    private String remark;

    public void setRemark(String remark)
    {
        this.remark = remark;
    }

    public String getRemark()
    {
        return remark;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setCustomerId(Long customerId)
    {
        this.customerId = customerId;
    }

    public Long getCustomerId()
    {
        return customerId;
    }

    public void setTaskId(Long taskId)
    {
        this.taskId = taskId;
    }

    public Long getTaskId()
    {
        return taskId;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getStatus()
    {
        return status;
    }

    public void setType(String type)
    {
        this.type = type;
    }

    public String getType()
    {
        return type;
    }

    public void setCustomerName(String customerName)
    {
        this.customerName = customerName;
    }

    public String getCustomerName()
    {
        return customerName;
    }

    public void setPhone(String phone)
    {
        this.phone = phone;
    }

    public String getPhone()
    {
        return phone;
    }

    public void setBatchNo(String batchNo)
    {
        this.batchNo = batchNo;
    }

    public String getBatchNo()
    {
        return batchNo;
    }

    public void setTags(String tags)
    {
        this.tags = tags;
    }

    public String getTags()
    {
        return tags;
    }

    public void setSmsStatus(String smsStatus)
    {
        this.smsStatus = smsStatus;
    }

    public String getSmsStatus()
    {
        return smsStatus;
    }

    public void setConsumptionAmount(Long consumptionAmount)
    {
        this.consumptionAmount = consumptionAmount;
    }

    public Long getConsumptionAmount()
    {
        return consumptionAmount;
    }

    public void setCustomerRemark(String customerRemark)
    {
        this.customerRemark = customerRemark;
    }

    public String getCustomerRemark()
    {
        return customerRemark;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("customerId", getCustomerId())
            .append("taskId", getTaskId())
            .append("status", getStatus())
            .append("type", getType())
            .append("customerName", getCustomerName())
            .append("phone", getPhone())
            .append("batchNo", getBatchNo())
            .append("tags", getTags())
            .append("smsStatus", getSmsStatus())
            .append("consumptionAmount", getConsumptionAmount())
            .append("customerRemark", getCustomerRemark())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
