package com.ruoyi.system.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 客户对象 customer
 *
 * @author ruoyi
 * @date 2025-09-30
 */
public class Customer extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 客户ID */
    private Long id;

    /** 批次号 */
    @Excel(name = "批次号", sort = 1)
    private String batchNo;

    /** 客户名称 */
    @Excel(name = "客户名称", sort = 2)
    private String customerName;

    /** 手机号 */
    @Excel(name = "手机号", sort = 3)
    private String phone;

    /** 标签（多个标签用逗号分隔） */
    @Excel(name = "标签", sort = 4)
    private String tags;

    /** 短信状态（0未发送 1已发送 2发送失败） */
//    @Excel(name = "短信状态", readConverterExp = "0=未发送,1=已发送,2=发送失败")
    private String smsStatus;

    /** 消费金额 */
    @Excel(name = "消费金额", sort = 5)
    private BigDecimal consumptionAmount;

    /** 所属用户ID */
//    @Excel(name = "所属用户ID")
    private Long userId;

    /** 所属集团用户ID */
//    @Excel(name = "所属集团用户ID")
    private Long groupUserId;

    /** 默认短信内容 */
    @Excel(name = "默认短信内容", sort = 6)
    private String defaultSmsContent;

    /** 备注 */
    @Excel(name = "备注", sort = 7)
    private String remark;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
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

    public void setConsumptionAmount(BigDecimal consumptionAmount)
    {
        this.consumptionAmount = consumptionAmount;
    }

    public BigDecimal getConsumptionAmount()
    {
        return consumptionAmount;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setGroupUserId(Long groupUserId)
    {
        this.groupUserId = groupUserId;
    }

    public Long getGroupUserId()
    {
        return groupUserId;
    }

    public void setDefaultSmsContent(String defaultSmsContent)
    {
        this.defaultSmsContent = defaultSmsContent;
    }

    public String getDefaultSmsContent()
    {
        return defaultSmsContent;
    }

    @Override
    public void setRemark(String remark)
    {
        this.remark = remark;
    }

    @Override
    public String getRemark()
    {
        return remark;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("customerName", getCustomerName())
            .append("phone", getPhone())
            .append("batchNo", getBatchNo())
            .append("tags", getTags())
            .append("smsStatus", getSmsStatus())
            .append("consumptionAmount", getConsumptionAmount())
            .append("userId", getUserId())
            .append("groupUserId", getGroupUserId())
            .append("defaultSmsContent", getDefaultSmsContent())
            .append("remark", getRemark())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
