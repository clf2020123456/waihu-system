package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.AppUpdateHistory;

/**
 * 用户更新历史Mapper接口
 * 
 * @author ruoyi
 * @date 2025-10-09
 */
public interface AppUpdateHistoryMapper 
{
    /**
     * 查询用户更新历史
     * 
     * @param id 用户更新历史主键
     * @return 用户更新历史
     */
    public AppUpdateHistory selectAppUpdateHistoryById(Long id);

    /**
     * 查询用户更新历史列表
     * 
     * @param appUpdateHistory 用户更新历史
     * @return 用户更新历史集合
     */
    public List<AppUpdateHistory> selectAppUpdateHistoryList(AppUpdateHistory appUpdateHistory);

    /**
     * 查询用户最新安装的版本
     * 
     * @param userId 用户ID
     * @return 用户更新历史
     */
    public AppUpdateHistory selectLatestByUserId(Long userId);

    /**
     * 新增用户更新历史
     * 
     * @param appUpdateHistory 用户更新历史
     * @return 结果
     */
    public int insertAppUpdateHistory(AppUpdateHistory appUpdateHistory);

    /**
     * 修改用户更新历史
     * 
     * @param appUpdateHistory 用户更新历史
     * @return 结果
     */
    public int updateAppUpdateHistory(AppUpdateHistory appUpdateHistory);

    /**
     * 删除用户更新历史
     * 
     * @param id 用户更新历史主键
     * @return 结果
     */
    public int deleteAppUpdateHistoryById(Long id);

    /**
     * 批量删除用户更新历史
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteAppUpdateHistoryByIds(Long[] ids);
}

