package com.ruoyi.system.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 短信记录对象 sms_record
 * 
 * @author ruoyi
 * @date 2025-09-30
 */
public class SmsRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 短信记录ID */
    private Long id;

    /** 创建用户ID */
    @Excel(name = "创建用户ID")
    private Long userId;

    /** 业务员名称 */
    @Excel(name = "业务员")
    private String userName;

    /** 关联ID */
    @Excel(name = "关联ID")
    private Long relationId;

    /** 任务ID */
    @Excel(name = "任务ID")
    private Long taskId;

    /** 批次号 */
    @Excel(name = "批次号")
    private String batchNo;

    /** 客户名称 */
    @Excel(name = "客户名称")
    private String customerName;

    /** 手机号 */
    @Excel(name = "手机号")
    private String phone;

    /** 消费金额 */
    @Excel(name = "消费金额")
    private BigDecimal consumptionAmount;

    /** 短信内容 */
    @Excel(name = "短信内容")
    private String smsContent;

    /** 回复内容 */
    @Excel(name = "回复内容")
    private String replyContent;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
    }

    public void setUserName(String userName)
    {
        this.userName = userName;
    }

    public String getUserName()
    {
        return userName;
    }

    public void setRelationId(Long relationId) 
    {
        this.relationId = relationId;
    }

    public Long getRelationId() 
    {
        return relationId;
    }

    public void setTaskId(Long taskId) 
    {
        this.taskId = taskId;
    }

    public Long getTaskId() 
    {
        return taskId;
    }

    public void setBatchNo(String batchNo) 
    {
        this.batchNo = batchNo;
    }

    public String getBatchNo() 
    {
        return batchNo;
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

    public void setConsumptionAmount(BigDecimal consumptionAmount) 
    {
        this.consumptionAmount = consumptionAmount;
    }

    public BigDecimal getConsumptionAmount() 
    {
        return consumptionAmount;
    }

    public void setSmsContent(String smsContent) 
    {
        this.smsContent = smsContent;
    }

    public String getSmsContent() 
    {
        return smsContent;
    }

    public void setReplyContent(String replyContent) 
    {
        this.replyContent = replyContent;
    }

    public String getReplyContent() 
    {
        return replyContent;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("userId", getUserId())
            .append("userName", getUserName())
            .append("relationId", getRelationId())
            .append("taskId", getTaskId())
            .append("batchNo", getBatchNo())
            .append("customerName", getCustomerName())
            .append("phone", getPhone())
            .append("consumptionAmount", getConsumptionAmount())
            .append("smsContent", getSmsContent())
            .append("replyContent", getReplyContent())
            .append("remark", getRemark())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
