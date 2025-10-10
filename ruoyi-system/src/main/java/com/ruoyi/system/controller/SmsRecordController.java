package com.ruoyi.system.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.SmsRecord;
import com.ruoyi.system.domain.vo.SmsStatisticsVO;
import com.ruoyi.system.service.ISmsRecordService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 短信记录Controller
 * 
 * @author ruoyi
 * @date 2025-09-30
 */
@RestController
@RequestMapping("/system/smsRecord")
public class SmsRecordController extends BaseController
{
    @Autowired
    private ISmsRecordService smsRecordService;

    /**
     * 查询短信记录列表
     */
    @PreAuthorize("@ss.hasPermi('system:smsRecord:list')")
    @GetMapping("/list")
    public TableDataInfo list(SmsRecord smsRecord)
    {
        // 数据权限控制：根据当前登录用户的角色过滤短信记录数据
        Long currentUserId = SecurityUtils.getUserId();
        boolean isAdmin = SecurityUtils.isAdmin(currentUserId);
        
        if (!isAdmin) {
            // 非超级管理员需要根据角色过滤数据
            smsRecord = smsRecordService.applyDataPermission(smsRecord, currentUserId);
        }
        // 超级管理员可以看到所有短信记录，不需要额外设置
        
        startPage();
        List<SmsRecord> list = smsRecordService.selectSmsRecordList(smsRecord);
        return getDataTable(list);
    }

    /**
     * 导出短信记录列表
     */
    @PreAuthorize("@ss.hasPermi('system:smsRecord:export')")
    @Log(title = "短信记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SmsRecord smsRecord)
    {
        List<SmsRecord> list = smsRecordService.selectSmsRecordList(smsRecord);
        ExcelUtil<SmsRecord> util = new ExcelUtil<SmsRecord>(SmsRecord.class);
        util.exportExcel(response, list, "短信记录数据");
    }

    /**
     * 获取短信记录详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:smsRecord:query')")
    @GetMapping(value = "/{id:\\d+}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(smsRecordService.selectSmsRecordById(id));
    }

    /**
     * 新增短信记录
     */
    @PreAuthorize("@ss.hasPermi('system:smsRecord:add')")
    @Log(title = "短信记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SmsRecord smsRecord)
    {
        return toAjax(smsRecordService.insertSmsRecord(smsRecord));
    }

    /**
     * 修改短信记录
     */
    @PreAuthorize("@ss.hasPermi('system:smsRecord:edit')")
    @Log(title = "短信记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SmsRecord smsRecord)
    {
        return toAjax(smsRecordService.updateSmsRecord(smsRecord));
    }

    /**
     * 删除短信记录
     */
    @PreAuthorize("@ss.hasPermi('system:smsRecord:remove')")
    @Log(title = "短信记录", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids:[\\d,]+}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(smsRecordService.deleteSmsRecordByIds(ids));
    }

    /**
     * 获取短信统计数据
     */
    @GetMapping("/statistics")
    public AjaxResult getStatistics(
            @RequestParam(required = false) Long companyUserId,
            @RequestParam(required = false) Long ministerUserId,
            @RequestParam(required = false) Long salesmanUserId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) Long taskId,
            @RequestParam(required = false) String batchNo)
    {
        Map<String, Object> params = new HashMap<>();
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        params.put("taskId", taskId);
        params.put("batchNo", batchNo);
        
        // 数据权限控制：根据当前登录用户的角色过滤统计数据
        Long currentUserId = SecurityUtils.getUserId();
        boolean isAdmin = SecurityUtils.isAdmin(currentUserId);
        
        if (!isAdmin) {
            // 非超级管理员需要根据角色过滤数据
            params = smsRecordService.applyStatisticsDataPermission(params, currentUserId, companyUserId, ministerUserId, salesmanUserId);
        } else {
            // 超级管理员可以根据筛选条件查看数据
            if (companyUserId != null) {
                params.put("dataPermissionGroupUserId", companyUserId);
            } else if (ministerUserId != null) {
                // 查询部长和其下属业务员
                params = smsRecordService.getMinisterAndSubordinatesIds(params, ministerUserId);
            } else if (salesmanUserId != null) {
                // 查询指定业务员
                List<Long> userIds = new ArrayList<>();
                userIds.add(salesmanUserId);
                params.put("dataPermissionUserIds", userIds);
            }
        }
        
        SmsStatisticsVO statistics = smsRecordService.selectSmsStatistics(params);
        return success(statistics);
    }

    /**
     * 查询当前登录用户的短信记录列表（移动端专用）
     */
    @GetMapping("/myList")
    public TableDataInfo myList(SmsRecord smsRecord)
    {
        // 只查询当前登录用户的短信记录
        Long currentUserId = SecurityUtils.getUserId();
        smsRecord.setUserId(currentUserId);
        
        startPage();
        List<SmsRecord> list = smsRecordService.selectSmsRecordList(smsRecord);
        return getDataTable(list);
    }
}
