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
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.InstantRequest;
import com.ruoyi.system.service.IInstantRequestService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 一键拨号/短信请求Controller
 *
 * @author ruoyi
 * @date 2025-10-06
 */
@RestController
@RequestMapping("/system/instantRequest")
public class InstantRequestController extends BaseController
{
    @Autowired
    private IInstantRequestService instantRequestService;

    /**
     * 查询一键拨号/短信请求列表
     */
//    @PreAuthorize("@ss.hasPermi('system:instantRequest:list')")
    @GetMapping("/list")
    public TableDataInfo list(InstantRequest instantRequest)
    {
        startPage();
        instantRequest.setUserId(SecurityUtils.getUserId());
        List<InstantRequest> list = instantRequestService.selectInstantRequestList(instantRequest);
        return getDataTable(list);
    }

    /**
     * 查询当前用户的待处理请求列表（手机端轮询使用）
     */
    @GetMapping("/pending")
    public AjaxResult getPendingRequests()
    {
        Long userId = SecurityUtils.getUserId();
        List<InstantRequest> list = instantRequestService.selectPendingRequestsByUserId(userId);
        return AjaxResult.success(list);
    }

    /**
     * 导出一键拨号/短信请求列表
     */
//    @PreAuthorize("@ss.hasPermi('system:instantRequest:export')")
    @Log(title = "一键拨号/短信请求", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, InstantRequest instantRequest)
    {
        List<InstantRequest> list = instantRequestService.selectInstantRequestList(instantRequest);
        ExcelUtil<InstantRequest> util = new ExcelUtil<InstantRequest>(InstantRequest.class);
        util.exportExcel(response, list, "一键拨号/短信请求数据");
    }

    /**
     * 获取一键拨号/短信请求详细信息
     */
//    @PreAuthorize("@ss.hasPermi('system:instantRequest:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return AjaxResult.success(instantRequestService.selectInstantRequestById(id));
    }

    /**
     * 新增一键拨号/短信请求
     */
//    @PreAuthorize("@ss.hasPermi('system:customer:edit')")
    @Log(title = "一键拨号/短信请求", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody InstantRequest instantRequest)
    {
        // 设置当前登录用户ID
        instantRequest.setUserId(SecurityUtils.getUserId());
        instantRequest.setStatus("0"); // 设置为待处理状态
        return toAjax(instantRequestService.insertInstantRequest(instantRequest));
    }

    /**
     * 修改一键拨号/短信请求
     */
//    @PreAuthorize("@ss.hasPermi('system:instantRequest:edit')")
    @Log(title = "一键拨号/短信请求", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody InstantRequest instantRequest)
    {
        return toAjax(instantRequestService.updateInstantRequest(instantRequest));
    }

    /**
     * 更新请求状态（手机端执行后调用）
     */
//    @Log(title = "更新请求状态", businessType = BusinessType.UPDATE)
    @PutMapping("/updateStatus/{id}")
    public AjaxResult updateStatus(@PathVariable Long id, @RequestBody InstantRequest instantRequest)
    {
        // 验证是否是当前用户的请求
        InstantRequest existingRequest = instantRequestService.selectInstantRequestById(id);
        if (existingRequest == null) {
            return AjaxResult.error("请求不存在");
        }

        Long currentUserId = SecurityUtils.getUserId();
        if (!existingRequest.getUserId().equals(currentUserId)) {
            return AjaxResult.error("无权限更新此请求");
        }

        instantRequest.setId(id);
        return toAjax(instantRequestService.updateInstantRequest(instantRequest));
    }

    /**
     * 删除一键拨号/短信请求
     */
//    @PreAuthorize("@ss.hasPermi('system:instantRequest:remove')")
    @Log(title = "一键拨号/短信请求", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(instantRequestService.deleteInstantRequestByIds(ids));
    }
}

