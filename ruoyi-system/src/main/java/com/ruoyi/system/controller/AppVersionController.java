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
import com.ruoyi.system.domain.AppUpdateHistory;
import com.ruoyi.system.service.IAppVersionService;
import com.ruoyi.system.service.IAppUpdateHistoryService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;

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

    @Autowired
    private IAppUpdateHistoryService appUpdateHistoryService;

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
     * 会检查用户的安装历史，避免WGT热更新后重复提示
     * 支持未登录状态下的版本检查
     */
    @GetMapping("/check")
    public AjaxResult checkUpdate(@RequestParam String platform, @RequestParam Integer versionCode)
    {
        // 获取服务器最新版本
        AppVersion latestVersion = appVersionService.getLatestVersion(platform);
        
        if (latestVersion == null) {
            return AjaxResult.success("暂无可用版本", null);
        }
        
        // 确定用户实际的版本号：优先使用安装历史中的版本号，否则使用客户端传来的基座版本号
        Integer actualVersionCode = versionCode;
        
        // 尝试获取当前用户ID（未登录时可能获取失败）
        try {
            Long userId = SecurityUtils.getUserId();
            
            // 查询用户的安装历史
            AppUpdateHistory userHistory = appUpdateHistoryService.selectLatestByUserId(userId);
            
            if (userHistory != null && userHistory.getVersionCode() != null) {
                // 用户曾通过WGT或整包更新安装过新版本，使用数据库记录的版本号
                actualVersionCode = userHistory.getVersionCode();
            }
        } catch (Exception e) {
            // 用户未登录或获取用户ID失败，使用客户端传来的版本号进行比较
            // 这是正常情况，不需要记录错误日志
        }
        
        // 比较服务器最新版本和用户实际版本
        if (latestVersion.getVersionCode() <= actualVersionCode) {
            // 已是最新版本
            return AjaxResult.success("已是最新版本", null);
        }
        
        // 发现新版本
        return AjaxResult.success("发现新版本", latestVersion);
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

