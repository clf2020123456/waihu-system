package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 通话记录对象 call_record
 *
 * @author ruoyi
 * @date 2025-09-30
 */
public class CallRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 通话记录ID */
    private Long id;

    /** 所属用户ID */
    @Excel(name = "所属用户ID")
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

    /** 标签 */
    @Excel(name = "标签")
    private String tags;

    /** 手机号 */
    @Excel(name = "手机号")
    private String phone;

    /** 消费金额 */
    @Excel(name = "消费金额")
    private BigDecimal consumptionAmount;

    /** 通话时长（秒） */
    @Excel(name = "通话时长", readConverterExp = "秒=")
    private Long callDuration;

    /** 通话录音文件url */
    @Excel(name = "通话录音文件url")
    private String callRecordingUrl;

    @Excel(name = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @Override
    public Date getCreateTime() {
        return createTime;
    }

    @Override
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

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

    public void setTags(String tags)
    {
        this.tags = tags;
    }

    public String getTags()
    {
        return tags;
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

    public void setCallDuration(Long callDuration)
    {
        this.callDuration = callDuration;
    }

    public Long getCallDuration()
    {
        return callDuration;
    }

    public void setCallRecordingUrl(String callRecordingUrl)
    {
        this.callRecordingUrl = callRecordingUrl;
    }

    public String getCallRecordingUrl()
    {
        return callRecordingUrl;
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
            .append("tags", getTags())
            .append("phone", getPhone())
            .append("consumptionAmount", getConsumptionAmount())
            .append("callDuration", getCallDuration())
            .append("callRecordingUrl", getCallRecordingUrl())
            .append("remark", getRemark())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
