package com.ruoyi.system.service;

import com.ruoyi.system.domain.vo.ActiveCallVO;

/**
 * 实时通话状态Service接口
 * 
 * @author ruoyi
 */
public interface IActiveCallService 
{
    /**
     * 设置用户正在拨打的电话状态
     * 
     * @param userId 用户ID
     * @param activeCall 通话信息
     */
    void setActiveCall(Long userId, ActiveCallVO activeCall);

    /**
     * 获取用户正在拨打的电话状态
     * 
     * @param userId 用户ID
     * @return 通话信息
     */
    ActiveCallVO getActiveCall(Long userId);

    /**
     * 清除用户的通话状态
     * 
     * @param userId 用户ID
     */
    void clearActiveCall(Long userId);

    /**
     * 检查用户是否正在通话
     * 
     * @param userId 用户ID
     * @return 是否正在通话
     */
    boolean isInCall(Long userId);
}

