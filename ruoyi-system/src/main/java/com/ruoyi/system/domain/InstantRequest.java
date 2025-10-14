package com.ruoyi.system.domain;

import java.util.Date;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 一键拨号/短信请求对象 instant_request
 *
 * @author ruoyi
 * @date 2025-10-06
 */
public class InstantRequest extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 请求ID */
    private Long id;

    /** 手机号码 */
    @Excel(name = "手机号码")
    private String phone;

    /** 请求类型（1=拨号 2=短信） */
    @Excel(name = "请求类型", readConverterExp = "1=拨号,2=短信")
    private String requestType;

    /** 短信内容（短信类型时必填） */
    @Excel(name = "短信内容")
    private String smsContent;

    /** 状态（0=待处理 1=处理中 2=已完成 3=失败） */
    @Excel(name = "状态", readConverterExp = "0=待处理,1=处理中,2=已完成,3=失败")
    private String status;

    /** 用户ID（发起和执行都是同一个用户） */
    @Excel(name = "用户ID")
    private Long userId;

    /** 执行时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "执行时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date executeTime;

    /** 错误信息 */
    @Excel(name = "错误信息")
    private String errorMsg;

    /** 客户ID（关联customer表） */
    private Long customerId;

    /** 客户名称（关联customer表） */
    @Excel(name = "客户名称")
    private String customerName;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setPhone(String phone)
    {
        this.phone = phone;
    }

    public String getPhone()
    {
        return phone;
    }

    public void setRequestType(String requestType)
    {
        this.requestType = requestType;
    }

    public String getRequestType()
    {
        return requestType;
    }

    public void setSmsContent(String smsContent)
    {
        this.smsContent = smsContent;
    }

    public String getSmsContent()
    {
        return smsContent;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getStatus()
    {
        return status;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setExecuteTime(Date executeTime)
    {
        this.executeTime = executeTime;
    }

    public Date getExecuteTime()
    {
        return executeTime;
    }

    public void setErrorMsg(String errorMsg)
    {
        this.errorMsg = errorMsg;
    }

    public String getErrorMsg()
    {
        return errorMsg;
    }

    public void setCustomerId(Long customerId)
    {
        this.customerId = customerId;
    }

    public Long getCustomerId()
    {
        return customerId;
    }

    public void setCustomerName(String customerName)
    {
        this.customerName = customerName;
    }

    public String getCustomerName()
    {
        return customerName;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("phone", getPhone())
            .append("requestType", getRequestType())
            .append("smsContent", getSmsContent())
            .append("status", getStatus())
            .append("userId", getUserId())
            .append("executeTime", getExecuteTime())
            .append("errorMsg", getErrorMsg())
            .append("customerId", getCustomerId())
            .append("customerName", getCustomerName())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}

