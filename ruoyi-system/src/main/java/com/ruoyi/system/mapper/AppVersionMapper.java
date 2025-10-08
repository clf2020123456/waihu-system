package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.AppVersion;
import org.apache.ibatis.annotations.Param;

/**
 * 应用版本管理Mapper接口
 * 
 * @author ruoyi
 * @date 2025-10-07
 */
public interface AppVersionMapper 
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
     * 删除应用版本管理
     * 
     * @param id 应用版本管理主键
     * @return 结果
     */
    public int deleteAppVersionById(Long id);

    /**
     * 批量删除应用版本管理
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteAppVersionByIds(Long[] ids);

    /**
     * 根据平台查询最新版本
     * 
     * @param platform 平台
     * @return 最新版本
     */
    public AppVersion selectLatestVersionByPlatform(@Param("platform") String platform);
}

