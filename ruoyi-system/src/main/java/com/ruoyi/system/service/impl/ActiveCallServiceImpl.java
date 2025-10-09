package com.ruoyi.system.service.impl;

import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.system.domain.vo.ActiveCallVO;
import com.ruoyi.system.service.IActiveCallService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 实时通话状态Service业务层处理
 * 使用Redis存储实时通话状态，避免频繁操作数据库
 * 
 * @author ruoyi
 */
@Service
public class ActiveCallServiceImpl implements IActiveCallService 
{
    @Autowired
    private RedisCache redisCache;

    /** Redis key前缀 */
    private static final String ACTIVE_CALL_KEY_PREFIX = "active_call:";

    /** 通话状态过期时间：100分钟（防止异常情况下状态未清除）*/
    private static final Integer EXPIRE_TIME = 100;

    /**
     * 构建Redis key
     */
    private String buildKey(Long userId) {
        return ACTIVE_CALL_KEY_PREFIX + userId;
    }

    /**
     * 设置用户正在拨打的电话状态
     * 
     * @param userId 用户ID
     * @param activeCall 通话信息
     */
    @Override
    public void setActiveCall(Long userId, ActiveCallVO activeCall) {
        if (userId == null || activeCall == null) {
            return;
        }
        activeCall.setUserId(userId);
        String key = buildKey(userId);
        // 设置通话状态，并设置10分钟过期时间
        redisCache.setCacheObject(key, activeCall, EXPIRE_TIME, TimeUnit.MINUTES);
    }

    /**
     * 获取用户正在拨打的电话状态
     * 
     * @param userId 用户ID
     * @return 通话信息
     */
    @Override
    public ActiveCallVO getActiveCall(Long userId) {
        if (userId == null) {
            return null;
        }
        String key = buildKey(userId);
        return redisCache.getCacheObject(key);
    }

    /**
     * 清除用户的通话状态
     * 
     * @param userId 用户ID
     */
    @Override
    public void clearActiveCall(Long userId) {
        if (userId == null) {
            return;
        }
        String key = buildKey(userId);
        redisCache.deleteObject(key);
    }

    /**
     * 检查用户是否正在通话
     * 
     * @param userId 用户ID
     * @return 是否正在通话
     */
    @Override
    public boolean isInCall(Long userId) {
        if (userId == null) {
            return false;
        }
        String key = buildKey(userId);
        return redisCache.hasKey(key);
    }
}

