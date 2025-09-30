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
import com.ruoyi.system.domain.CallRecord;
import com.ruoyi.system.service.ICallRecordService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 通话记录Controller
 * 
 * @author ruoyi
 * @date 2025-09-30
 */
@RestController
@RequestMapping("/system/callRecord")
public class CallRecordController extends BaseController
{
    @Autowired
    private ICallRecordService callRecordService;

    /**
     * 查询通话记录列表
     */
    @PreAuthorize("@ss.hasPermi('system:callRecord:list')")
    @GetMapping("/list")
    public TableDataInfo list(CallRecord callRecord)
    {
        startPage();
        List<CallRecord> list = callRecordService.selectCallRecordList(callRecord);
        return getDataTable(list);
    }

    /**
     * 导出通话记录列表
     */
    @PreAuthorize("@ss.hasPermi('system:callRecord:export')")
    @Log(title = "通话记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CallRecord callRecord)
    {
        List<CallRecord> list = callRecordService.selectCallRecordList(callRecord);
        ExcelUtil<CallRecord> util = new ExcelUtil<CallRecord>(CallRecord.class);
        util.exportExcel(response, list, "通话记录数据");
    }

    /**
     * 获取通话记录详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:callRecord:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(callRecordService.selectCallRecordById(id));
    }

    /**
     * 新增通话记录
     */
    @PreAuthorize("@ss.hasPermi('system:callRecord:add')")
    @Log(title = "通话记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CallRecord callRecord)
    {
        return toAjax(callRecordService.insertCallRecord(callRecord));
    }

    /**
     * 修改通话记录
     */
    @PreAuthorize("@ss.hasPermi('system:callRecord:edit')")
    @Log(title = "通话记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CallRecord callRecord)
    {
        return toAjax(callRecordService.updateCallRecord(callRecord));
    }

    /**
     * 删除通话记录
     */
    @PreAuthorize("@ss.hasPermi('system:callRecord:remove')")
    @Log(title = "通话记录", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(callRecordService.deleteCallRecordByIds(ids));
    }
}
