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
    private Long randomInterval;

    /** 客户ID列表（用于批量操作） */
    private List<Long> customerIds;

    /** 任务类型（1电话 2短信） */
    private String type;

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

    public void setRandomInterval(Long randomInterval)
    {
        this.randomInterval = randomInterval;
    }

    public Long getRandomInterval()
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
            .append("createTime", getCreateTime())
            .toString();
    }
}
