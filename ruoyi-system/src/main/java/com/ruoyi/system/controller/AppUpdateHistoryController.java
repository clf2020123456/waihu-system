package com.ruoyi.system.controller;

import java.util.List;
import java.util.Date;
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
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.AppUpdateHistory;
import com.ruoyi.system.service.IAppUpdateHistoryService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;

/**
 * 用户更新历史Controller
 *
 * @author ruoyi
 * @date 2025-10-09
 */
@RestController
@RequestMapping("/app/updateHistory")
public class AppUpdateHistoryController extends BaseController
{
    @Autowired
    private IAppUpdateHistoryService appUpdateHistoryService;

    /**
     * 查询用户更新历史列表
     */
//    @PreAuthorize("@ss.hasPermi('system:updateHistory:list')")
    @GetMapping("/list")
    public TableDataInfo list(AppUpdateHistory appUpdateHistory)
    {
        startPage();
        List<AppUpdateHistory> list = appUpdateHistoryService.selectAppUpdateHistoryList(appUpdateHistory);
        return getDataTable(list);
    }

    /**
     * 导出用户更新历史列表
     */
//    @PreAuthorize("@ss.hasPermi('system:updateHistory:export')")
    @Log(title = "用户更新历史", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AppUpdateHistory appUpdateHistory)
    {
        List<AppUpdateHistory> list = appUpdateHistoryService.selectAppUpdateHistoryList(appUpdateHistory);
        ExcelUtil<AppUpdateHistory> util = new ExcelUtil<AppUpdateHistory>(AppUpdateHistory.class);
        util.exportExcel(response, list, "用户更新历史数据");
    }

    /**
     * 获取用户更新历史详细信息
     */
//    @PreAuthorize("@ss.hasPermi('system:updateHistory:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(appUpdateHistoryService.selectAppUpdateHistoryById(id));
    }

    /**
     * 查询当前用户最新安装的版本（APP端调用）
     */
    @GetMapping("/latest")
    public AjaxResult getLatest()
    {
        Long userId = SecurityUtils.getUserId();
        AppUpdateHistory history = appUpdateHistoryService.selectLatestByUserId(userId);
        if (history != null) {
            return success(history);
        }
        return AjaxResult.success("未找到安装记录", null);
    }

    /**
     * 记录用户安装版本（APP端调用）
     */
    @Log(title = "记录版本安装", businessType = BusinessType.INSERT)
    @PostMapping("/record")
    public AjaxResult record(@RequestBody AppUpdateHistory appUpdateHistory)
    {
        // 设置当前登录用户信息
        Long userId = SecurityUtils.getUserId();
        String userName = SecurityUtils.getUsername();

        appUpdateHistory.setUserId(userId);
        appUpdateHistory.setUserName(userName);
        appUpdateHistory.setInstallTime(new Date());
        appUpdateHistory.setCreateBy(userName);

        return toAjax(appUpdateHistoryService.insertAppUpdateHistory(appUpdateHistory));
    }

    /**
     * 新增用户更新历史
     */
//    @PreAuthorize("@ss.hasPermi('system:updateHistory:add')")
    @Log(title = "用户更新历史", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AppUpdateHistory appUpdateHistory)
    {
        return toAjax(appUpdateHistoryService.insertAppUpdateHistory(appUpdateHistory));
    }

    /**
     * 修改用户更新历史
     */
//    @PreAuthorize("@ss.hasPermi('system:updateHistory:edit')")
    @Log(title = "用户更新历史", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AppUpdateHistory appUpdateHistory)
    {
        return toAjax(appUpdateHistoryService.updateAppUpdateHistory(appUpdateHistory));
    }

    /**
     * 删除用户更新历史
     */
//    @PreAuthorize("@ss.hasPermi('system:updateHistory:remove')")
    @Log(title = "用户更新历史", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(appUpdateHistoryService.deleteAppUpdateHistoryByIds(ids));
    }
}

