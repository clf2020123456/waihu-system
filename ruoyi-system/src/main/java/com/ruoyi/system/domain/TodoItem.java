package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 待办事项对象 sys_todo_item
 * 
 * @author ruoyi
 * @date 2025-10-02
 */
public class TodoItem extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 待办事项ID */
    private Long id;

    /** 关联的客户ID */
    @Excel(name = "关联的客户ID")
    private Long customerId;

    /** 关联的跟进记录ID */
    @Excel(name = "关联的跟进记录ID")
    private Long followUpId;

    /** 待办所属用户ID */
    @Excel(name = "待办所属用户ID")
    private Long userId;

    /** 待办标题 */
    @Excel(name = "待办标题")
    private String title;

    /** 待办内容 */
    @Excel(name = "待办内容")
    private String content;

    /** 提醒时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "提醒时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date remindTime;

    /** 状态（0未读，1已读） */
    @Excel(name = "状态", readConverterExp = "0=未读,1=已读")
    private String status;

    /** 类型（1客户跟进提醒） */
    @Excel(name = "类型", readConverterExp = "1=客户跟进提醒")
    private String type;

    // 关联的客户名称（非数据库字段）
    private String customerName;
    
    // 关联的客户手机号（非数据库字段）
    private String customerPhone;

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

    public void setFollowUpId(Long followUpId) 
    {
        this.followUpId = followUpId;
    }

    public Long getFollowUpId() 
    {
        return followUpId;
    }

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
    }

    public void setTitle(String title) 
    {
        this.title = title;
    }

    public String getTitle() 
    {
        return title;
    }

    public void setContent(String content) 
    {
        this.content = content;
    }

    public String getContent() 
    {
        return content;
    }

    public void setRemindTime(Date remindTime) 
    {
        this.remindTime = remindTime;
    }

    public Date getRemindTime() 
    {
        return remindTime;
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

    public String getCustomerName() 
    {
        return customerName;
    }

    public void setCustomerName(String customerName) 
    {
        this.customerName = customerName;
    }

    public String getCustomerPhone() 
    {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) 
    {
        this.customerPhone = customerPhone;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("customerId", getCustomerId())
            .append("followUpId", getFollowUpId())
            .append("userId", getUserId())
            .append("title", getTitle())
            .append("content", getContent())
            .append("remindTime", getRemindTime())
            .append("status", getStatus())
            .append("type", getType())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}

