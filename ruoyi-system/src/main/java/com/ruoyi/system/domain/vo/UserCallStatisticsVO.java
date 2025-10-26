package com.ruoyi.system.domain.vo;

import java.math.BigDecimal;

/**
 * 用户通话统计数据VO
 * 
 * @author ruoyi
 */
public class UserCallStatisticsVO
{
    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String userName;

    /** 昵称 */
    private String nickName;

    /** 角色ID */
    private Long roleId;

    /** 节点类型：company-公司聚合, department-部门聚合, person-个人 */
    private String nodeType;

    /** 聚合键值：公司ID、部长ID等 */
    private Long aggregateKey;

    /** 显示名称：公司名称、部门名称、个人昵称 */
    private String displayName;

    /** 总通话时长（秒） */
    private Long totalCallDuration;

    /** 通话号码数（去重） */
    private Long uniquePhoneCount;

    /** 接听数 */
    private Long answeredCount;

    /** 拒接数 */
    private Long rejectedCount;

    /** 空号数 */
    private Long emptyNumberCount;

    /** 未拨号数 */
    private Long notDialedCount;

    /** 已拨号数 */
    private Long dialedCount;

    /** 未接听数 */
    private Long unansweredCount;

    /** 停机数 */
    private Long suspendedCount;

    /** 总记录数 */
    private Long totalRecords;

    /** 总消费金额 */
    private BigDecimal totalConsumption;

    /** 平均通话时长（秒） */
    private Long avgCallDuration;

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public String getUserName()
    {
        return userName;
    }

    public void setUserName(String userName)
    {
        this.userName = userName;
    }

    public String getNickName()
    {
        return nickName;
    }

    public void setNickName(String nickName)
    {
        this.nickName = nickName;
    }

    public Long getRoleId()
    {
        return roleId;
    }

    public void setRoleId(Long roleId)
    {
        this.roleId = roleId;
    }

    public String getNodeType()
    {
        return nodeType;
    }

    public void setNodeType(String nodeType)
    {
        this.nodeType = nodeType;
    }

    public Long getAggregateKey()
    {
        return aggregateKey;
    }

    public void setAggregateKey(Long aggregateKey)
    {
        this.aggregateKey = aggregateKey;
    }

    public String getDisplayName()
    {
        return displayName;
    }

    public void setDisplayName(String displayName)
    {
        this.displayName = displayName;
    }

    public Long getTotalCallDuration()
    {
        return totalCallDuration;
    }

    public void setTotalCallDuration(Long totalCallDuration)
    {
        this.totalCallDuration = totalCallDuration;
    }

    public Long getUniquePhoneCount()
    {
        return uniquePhoneCount;
    }

    public void setUniquePhoneCount(Long uniquePhoneCount)
    {
        this.uniquePhoneCount = uniquePhoneCount;
    }

    public Long getAnsweredCount()
    {
        return answeredCount;
    }

    public void setAnsweredCount(Long answeredCount)
    {
        this.answeredCount = answeredCount;
    }

    public Long getRejectedCount()
    {
        return rejectedCount;
    }

    public void setRejectedCount(Long rejectedCount)
    {
        this.rejectedCount = rejectedCount;
    }

    public Long getEmptyNumberCount()
    {
        return emptyNumberCount;
    }

    public void setEmptyNumberCount(Long emptyNumberCount)
    {
        this.emptyNumberCount = emptyNumberCount;
    }

    public Long getNotDialedCount()
    {
        return notDialedCount;
    }

    public void setNotDialedCount(Long notDialedCount)
    {
        this.notDialedCount = notDialedCount;
    }

    public Long getDialedCount()
    {
        return dialedCount;
    }

    public void setDialedCount(Long dialedCount)
    {
        this.dialedCount = dialedCount;
    }

    public Long getUnansweredCount()
    {
        return unansweredCount;
    }

    public void setUnansweredCount(Long unansweredCount)
    {
        this.unansweredCount = unansweredCount;
    }

    public Long getSuspendedCount()
    {
        return suspendedCount;
    }

    public void setSuspendedCount(Long suspendedCount)
    {
        this.suspendedCount = suspendedCount;
    }

    public Long getTotalRecords()
    {
        return totalRecords;
    }

    public void setTotalRecords(Long totalRecords)
    {
        this.totalRecords = totalRecords;
    }

    public BigDecimal getTotalConsumption()
    {
        return totalConsumption;
    }

    public void setTotalConsumption(BigDecimal totalConsumption)
    {
        this.totalConsumption = totalConsumption;
    }

    public Long getAvgCallDuration()
    {
        return avgCallDuration;
    }

    public void setAvgCallDuration(Long avgCallDuration)
    {
        this.avgCallDuration = avgCallDuration;
    }
}

