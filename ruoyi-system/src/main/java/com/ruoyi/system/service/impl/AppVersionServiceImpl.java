package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.AppVersionMapper;
import com.ruoyi.system.domain.AppVersion;
import com.ruoyi.system.service.IAppVersionService;

/**
 * 应用版本管理Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-07
 */
@Service
public class AppVersionServiceImpl implements IAppVersionService 
{
    @Autowired
    private AppVersionMapper appVersionMapper;

    /**
     * 查询应用版本管理
     * 
     * @param id 应用版本管理主键
     * @return 应用版本管理
     */
    @Override
    public AppVersion selectAppVersionById(Long id)
    {
        return appVersionMapper.selectAppVersionById(id);
    }

    /**
     * 查询应用版本管理列表
     * 
     * @param appVersion 应用版本管理
     * @return 应用版本管理
     */
    @Override
    public List<AppVersion> selectAppVersionList(AppVersion appVersion)
    {
        return appVersionMapper.selectAppVersionList(appVersion);
    }

    /**
     * 新增应用版本管理
     * 
     * @param appVersion 应用版本管理
     * @return 结果
     */
    @Override
    public int insertAppVersion(AppVersion appVersion)
    {
        appVersion.setCreateTime(DateUtils.getNowDate());
        return appVersionMapper.insertAppVersion(appVersion);
    }

    /**
     * 修改应用版本管理
     * 
     * @param appVersion 应用版本管理
     * @return 结果
     */
    @Override
    public int updateAppVersion(AppVersion appVersion)
    {
        appVersion.setUpdateTime(DateUtils.getNowDate());
        return appVersionMapper.updateAppVersion(appVersion);
    }

    /**
     * 批量删除应用版本管理
     * 
     * @param ids 需要删除的应用版本管理主键
     * @return 结果
     */
    @Override
    public int deleteAppVersionByIds(Long[] ids)
    {
        return appVersionMapper.deleteAppVersionByIds(ids);
    }

    /**
     * 删除应用版本管理信息
     * 
     * @param id 应用版本管理主键
     * @return 结果
     */
    @Override
    public int deleteAppVersionById(Long id)
    {
        return appVersionMapper.deleteAppVersionById(id);
    }

    /**
     * 检查版本更新
     * 
     * @param platform 平台
     * @param versionCode 当前版本号
     * @return 版本信息
     */
    @Override
    public AppVersion checkUpdate(String platform, Integer versionCode)
    {
        // 获取该平台的最新版本
        AppVersion latestVersion = appVersionMapper.selectLatestVersionByPlatform(platform);
        
        // 如果没有最新版本或当前版本已是最新版本，返回null
        if (latestVersion == null || latestVersion.getVersionCode() <= versionCode) {
            return null;
        }
        
        return latestVersion;
    }

    /**
     * 获取最新版本
     * 
     * @param platform 平台
     * @return 最新版本
     */
    @Override
    public AppVersion getLatestVersion(String platform)
    {
        return appVersionMapper.selectLatestVersionByPlatform(platform);
    }
}

