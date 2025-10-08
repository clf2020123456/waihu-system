package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 应用版本管理对象 app_version
 * 
 * @author ruoyi
 * @date 2025-10-07
 */
public class AppVersion extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 版本ID */
    private Long id;

    /** 版本名称 */
    @Excel(name = "版本名称")
    private String versionName;

    /** 版本号 */
    @Excel(name = "版本号")
    private Integer versionCode;

    /** 平台 */
    @Excel(name = "平台", readConverterExp = "Android=安卓,iOS=苹果")
    private String platform;

    /** 更新类型 */
    @Excel(name = "更新类型", readConverterExp = "wgt=热更新,full=整包更新")
    private String updateType;

    /** 是否强制更新 */
    @Excel(name = "是否强制更新", readConverterExp = "0=否,1=是")
    private Integer forceUpdate;

    /** wgt包下载地址 */
    @Excel(name = "wgt包下载地址")
    private String wgtUrl;

    /** 安装包下载地址 */
    @Excel(name = "安装包下载地址")
    private String downloadUrl;

    /** 文件大小 */
    @Excel(name = "文件大小")
    private Long fileSize;

    /** 更新说明 */
    @Excel(name = "更新说明")
    private String updateDesc;

    /** 状态 */
    @Excel(name = "状态", readConverterExp = "0=禁用,1=启用")
    private Integer status;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setVersionName(String versionName)
    {
        this.versionName = versionName;
    }

    public String getVersionName()
    {
        return versionName;
    }

    public void setVersionCode(Integer versionCode)
    {
        this.versionCode = versionCode;
    }

    public Integer getVersionCode()
    {
        return versionCode;
    }

    public void setPlatform(String platform)
    {
        this.platform = platform;
    }

    public String getPlatform()
    {
        return platform;
    }

    public void setUpdateType(String updateType)
    {
        this.updateType = updateType;
    }

    public String getUpdateType()
    {
        return updateType;
    }

    public void setForceUpdate(Integer forceUpdate)
    {
        this.forceUpdate = forceUpdate;
    }

    public Integer getForceUpdate()
    {
        return forceUpdate;
    }

    public void setWgtUrl(String wgtUrl)
    {
        this.wgtUrl = wgtUrl;
    }

    public String getWgtUrl()
    {
        return wgtUrl;
    }

    public void setDownloadUrl(String downloadUrl)
    {
        this.downloadUrl = downloadUrl;
    }

    public String getDownloadUrl()
    {
        return downloadUrl;
    }

    public void setFileSize(Long fileSize)
    {
        this.fileSize = fileSize;
    }

    public Long getFileSize()
    {
        return fileSize;
    }

    public void setUpdateDesc(String updateDesc)
    {
        this.updateDesc = updateDesc;
    }

    public String getUpdateDesc()
    {
        return updateDesc;
    }

    public void setStatus(Integer status)
    {
        this.status = status;
    }

    public Integer getStatus()
    {
        return status;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("versionName", getVersionName())
            .append("versionCode", getVersionCode())
            .append("platform", getPlatform())
            .append("updateType", getUpdateType())
            .append("forceUpdate", getForceUpdate())
            .append("wgtUrl", getWgtUrl())
            .append("downloadUrl", getDownloadUrl())
            .append("fileSize", getFileSize())
            .append("updateDesc", getUpdateDesc())
            .append("status", getStatus())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}

