package com.ruoyi.system.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.AppVersion;
import com.ruoyi.system.service.IAppVersionService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 应用版本管理Controller
 *
 * @author ruoyi
 * @date 2025-10-07
 */
@RestController
@RequestMapping("/app/version")
public class AppVersionController extends BaseController
{
    @Autowired
    private IAppVersionService appVersionService;

    /**
     * 查询应用版本管理列表
     */
//    @PreAuthorize("@ss.hasPermi('app:version:list')")
    @GetMapping("/list")
    public TableDataInfo list(AppVersion appVersion)
    {
        startPage();
        List<AppVersion> list = appVersionService.selectAppVersionList(appVersion);
        return getDataTable(list);
    }

    /**
     * 导出应用版本管理列表
     */
//    @PreAuthorize("@ss.hasPermi('app:version:export')")
    @Log(title = "应用版本管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AppVersion appVersion)
    {
        List<AppVersion> list = appVersionService.selectAppVersionList(appVersion);
        ExcelUtil<AppVersion> util = new ExcelUtil<AppVersion>(AppVersion.class);
        util.exportExcel(response, list, "应用版本管理数据");
    }

    /**
     * 获取应用版本管理详细信息
     */
//    @PreAuthorize("@ss.hasPermi('app:version:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(appVersionService.selectAppVersionById(id));
    }

    /**
     * 新增应用版本管理
     */
//    @PreAuthorize("@ss.hasPermi('app:version:add')")
    @Log(title = "应用版本管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AppVersion appVersion)
    {
        return toAjax(appVersionService.insertAppVersion(appVersion));
    }

    /**
     * 修改应用版本管理
     */
//    @PreAuthorize("@ss.hasPermi('app:version:edit')")
    @Log(title = "应用版本管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AppVersion appVersion)
    {
        return toAjax(appVersionService.updateAppVersion(appVersion));
    }

    /**
     * 删除应用版本管理
     */
//    @PreAuthorize("@ss.hasPermi('app:version:remove')")
    @Log(title = "应用版本管理", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(appVersionService.deleteAppVersionByIds(ids));
    }

    /**
     * 检查版本更新（移动端调用，无需权限）
     */
    @GetMapping("/check")
    public AjaxResult checkUpdate(@RequestParam String platform, @RequestParam Integer versionCode)
    {
        AppVersion appVersion = appVersionService.checkUpdate(platform, versionCode);

        if (appVersion == null) {
            return AjaxResult.success("已是最新版本", null);
        }

        return AjaxResult.success("发现新版本", appVersion);
    }

    /**
     * 获取最新版本（移动端调用，无需权限）
     */
    @GetMapping("/latest")
    public AjaxResult getLatest(@RequestParam(required = false, defaultValue = "Android") String platform)
    {
        AppVersion appVersion = appVersionService.getLatestVersion(platform);
        return success(appVersion);
    }
}

