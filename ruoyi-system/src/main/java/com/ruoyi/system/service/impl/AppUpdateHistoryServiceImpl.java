package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.AppUpdateHistoryMapper;
import com.ruoyi.system.domain.AppUpdateHistory;
import com.ruoyi.system.service.IAppUpdateHistoryService;

/**
 * 用户更新历史Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-09
 */
@Service
public class AppUpdateHistoryServiceImpl implements IAppUpdateHistoryService 
{
    @Autowired
    private AppUpdateHistoryMapper appUpdateHistoryMapper;

    /**
     * 查询用户更新历史
     * 
     * @param id 用户更新历史主键
     * @return 用户更新历史
     */
    @Override
    public AppUpdateHistory selectAppUpdateHistoryById(Long id)
    {
        return appUpdateHistoryMapper.selectAppUpdateHistoryById(id);
    }

    /**
     * 查询用户更新历史列表
     * 
     * @param appUpdateHistory 用户更新历史
     * @return 用户更新历史
     */
    @Override
    public List<AppUpdateHistory> selectAppUpdateHistoryList(AppUpdateHistory appUpdateHistory)
    {
        return appUpdateHistoryMapper.selectAppUpdateHistoryList(appUpdateHistory);
    }

    /**
     * 查询用户最新安装的版本
     * 
     * @param userId 用户ID
     * @return 用户更新历史
     */
    @Override
    public AppUpdateHistory selectLatestByUserId(Long userId)
    {
        return appUpdateHistoryMapper.selectLatestByUserId(userId);
    }

    /**
     * 新增用户更新历史
     * 
     * @param appUpdateHistory 用户更新历史
     * @return 结果
     */
    @Override
    public int insertAppUpdateHistory(AppUpdateHistory appUpdateHistory)
    {
        appUpdateHistory.setCreateTime(DateUtils.getNowDate());
        return appUpdateHistoryMapper.insertAppUpdateHistory(appUpdateHistory);
    }

    /**
     * 修改用户更新历史
     * 
     * @param appUpdateHistory 用户更新历史
     * @return 结果
     */
    @Override
    public int updateAppUpdateHistory(AppUpdateHistory appUpdateHistory)
    {
        return appUpdateHistoryMapper.updateAppUpdateHistory(appUpdateHistory);
    }

    /**
     * 批量删除用户更新历史
     * 
     * @param ids 需要删除的用户更新历史主键
     * @return 结果
     */
    @Override
    public int deleteAppUpdateHistoryByIds(Long[] ids)
    {
        return appUpdateHistoryMapper.deleteAppUpdateHistoryByIds(ids);
    }

    /**
     * 删除用户更新历史信息
     * 
     * @param id 用户更新历史主键
     * @return 结果
     */
    @Override
    public int deleteAppUpdateHistoryById(Long id)
    {
        return appUpdateHistoryMapper.deleteAppUpdateHistoryById(id);
    }
}

