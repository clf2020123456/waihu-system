package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

import java.util.List;

/**
 * 任务对象 task
 *
 * @author ruoyi
 * @date 2025-09-30
 */
public class Task extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 任务ID */
    private Long id;

    /** 创建用户ID */
    @Excel(name = "创建用户ID")
    private Long createUserId;

    /** 任务名称 */
    @Excel(name = "任务名称")
    private String taskName;

    /** 任务状态（0待处理 1进行中 2已完成 3已取消） */
    @Excel(name = "任务状态", readConverterExp = "0=待处理,1=进行中,2=已完成,3=已取消")
    private String taskStatus;

    /** 随机时间间隔（秒） */
    @Excel(name = "随机时间间隔", readConverterExp = "秒=")
    private String randomInterval;

    /** 客户ID列表（用于批量操作） */
    private List<Long> customerIds;

    /** 任务类型（1电话 2短信） */
    private String type;

    /** 是否打标签（0否 1是） */
    @Excel(name = "是否打标签", readConverterExp = "0=否,1=是")
    private String enableTagging;

    /** 短信内容（用于短信任务） */
    @Excel(name = "短信内容")
    private String smsContent;

    /** 是否使用默认短信（0=自定义统一短信 1=使用客户默认短信） */
    @Excel(name = "是否使用默认短信", readConverterExp = "0=自定义统一短信,1=使用客户默认短信")
    private String useDefaultSms;

    /** 客户数量（用于列表展示） */
    private Integer customerCount;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setCreateUserId(Long createUserId)
    {
        this.createUserId = createUserId;
    }

    public Long getCreateUserId()
    {
        return createUserId;
    }

    public void setTaskName(String taskName)
    {
        this.taskName = taskName;
    }

    public String getTaskName()
    {
        return taskName;
    }

    public void setTaskStatus(String taskStatus)
    {
        this.taskStatus = taskStatus;
    }

    public String getTaskStatus()
    {
        return taskStatus;
    }

    public void setRandomInterval(String randomInterval)
    {
        this.randomInterval = randomInterval;
    }

    public String getRandomInterval()
    {
        return randomInterval;
    }

    public void setCustomerIds(List<Long> customerIds)
    {
        this.customerIds = customerIds;
    }

    public List<Long> getCustomerIds()
    {
        return customerIds;
    }

    public void setType(String type)
    {
        this.type = type;
    }

    public String getType()
    {
        return type;
    }

    public void setEnableTagging(String enableTagging)
    {
        this.enableTagging = enableTagging;
    }

    public String getEnableTagging()
    {
        return enableTagging;
    }

    public void setCustomerCount(Integer customerCount)
    {
        this.customerCount = customerCount;
    }

    public Integer getCustomerCount()
    {
        return customerCount;
    }

    public void setSmsContent(String smsContent)
    {
        this.smsContent = smsContent;
    }

    public String getSmsContent()
    {
        return smsContent;
    }

    public void setUseDefaultSms(String useDefaultSms)
    {
        this.useDefaultSms = useDefaultSms;
    }

    public String getUseDefaultSms()
    {
        return useDefaultSms;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("createUserId", getCreateUserId())
            .append("taskName", getTaskName())
            .append("taskStatus", getTaskStatus())
            .append("randomInterval", getRandomInterval())
            .append("customerIds", getCustomerIds())
            .append("type", getType())
            .append("enableTagging", getEnableTagging())
            .append("smsContent", getSmsContent())
            .append("useDefaultSms", getUseDefaultSms())
            .append("createTime", getCreateTime())
            .toString();
    }
}
