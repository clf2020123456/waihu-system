package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.AppVersion;

/**
 * 应用版本管理Service接口
 * 
 * @author ruoyi
 * @date 2025-10-07
 */
public interface IAppVersionService 
{
    /**
     * 查询应用版本管理
     * 
     * @param id 应用版本管理主键
     * @return 应用版本管理
     */
    public AppVersion selectAppVersionById(Long id);

    /**
     * 查询应用版本管理列表
     * 
     * @param appVersion 应用版本管理
     * @return 应用版本管理集合
     */
    public List<AppVersion> selectAppVersionList(AppVersion appVersion);

    /**
     * 新增应用版本管理
     * 
     * @param appVersion 应用版本管理
     * @return 结果
     */
    public int insertAppVersion(AppVersion appVersion);

    /**
     * 修改应用版本管理
     * 
     * @param appVersion 应用版本管理
     * @return 结果
     */
    public int updateAppVersion(AppVersion appVersion);

    /**
     * 批量删除应用版本管理
     * 
     * @param ids 需要删除的应用版本管理主键集合
     * @return 结果
     */
    public int deleteAppVersionByIds(Long[] ids);

    /**
     * 删除应用版本管理信息
     * 
     * @param id 应用版本管理主键
     * @return 结果
     */
    public int deleteAppVersionById(Long id);

    /**
     * 检查版本更新
     * 
     * @param platform 平台
     * @param versionCode 当前版本号
     * @return 版本信息
     */
    public AppVersion checkUpdate(String platform, Integer versionCode);

    /**
     * 获取最新版本
     * 
     * @param platform 平台
     * @return 最新版本
     */
    public AppVersion getLatestVersion(String platform);
}

