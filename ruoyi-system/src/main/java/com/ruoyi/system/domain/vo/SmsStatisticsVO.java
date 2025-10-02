package com.ruoyi.system.domain.vo;

/**
 * 短信统计数据VO
 * 
 * @author ruoyi
 */
public class SmsStatisticsVO
{
    /** 发送号码数（去重） */
    private Long uniquePhoneCount;

    public Long getUniquePhoneCount()
    {
        return uniquePhoneCount;
    }

    public void setUniquePhoneCount(Long uniquePhoneCount)
    {
        this.uniquePhoneCount = uniquePhoneCount;
    }
}

