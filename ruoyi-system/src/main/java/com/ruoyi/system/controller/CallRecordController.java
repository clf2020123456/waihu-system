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
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.CallRecord;
import com.ruoyi.system.domain.vo.CallStatisticsVO;
import com.ruoyi.system.domain.vo.UserCallStatisticsVO;
import com.ruoyi.system.domain.vo.ActiveCallVO;
import com.ruoyi.system.service.ICallRecordService;
import com.ruoyi.system.service.IActiveCallService;
import com.ruoyi.system.mapper.SysUserMapper;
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

    @Autowired
    private IActiveCallService activeCallService;

    @Autowired
    private SysUserMapper userMapper;

    /**
     * 查询当前登录用户的通话记录列表（移动端专用）
     */
    @GetMapping("/myList")
    public TableDataInfo myList(CallRecord callRecord)
    {
        // 只查询当前登录用户的通话记录
        Long currentUserId = SecurityUtils.getUserId();
        callRecord.setUserId(currentUserId);

        startPage();
        List<CallRecord> list = callRecordService.selectCallRecordList(callRecord);
        return getDataTable(list);
    }

    /**
     * 查询通话记录列表
     */
    @PreAuthorize("@ss.hasPermi('system:callRecord:list')")
    @GetMapping("/list")
    public TableDataInfo list(CallRecord callRecord,
                               @RequestParam(required = false) Long companyUserId,
                               @RequestParam(required = false) Long ministerUserId,
                               @RequestParam(required = false) Long salesmanUserId,
                               @RequestParam(required = false) Integer hasRecording)
    {
        // 数据权限控制：根据当前登录用户的角色过滤通话记录数据
        Long currentUserId = SecurityUtils.getUserId();
        boolean isAdmin = SecurityUtils.isAdmin(currentUserId);

        // 如果有筛选参数，优先使用筛选参数
        if (salesmanUserId != null) {
            // 如果选择了具体的业务员，只查询该业务员的数据
            callRecord.getParams().put("dataPermissionUserId", salesmanUserId);
        } else if (ministerUserId != null) {
            // 如果选择了部长，查询该部长和其下属业务员的数据
            Map<String, Object> params = new HashMap<>();
            params = callRecordService.getMinisterAndSubordinatesIds(params, ministerUserId);
            callRecord.getParams().put("dataPermissionUserIds", params.get("dataPermissionUserIds"));
        } else if (companyUserId != null) {
            // 如果选择了公司管理员，查询该公司下所有用户的数据
            SysUser queryUser = new SysUser();
            queryUser.setCompanyUserId(companyUserId);
            List<SysUser> companyUsers = userMapper.selectUserList(queryUser);
            
            List<Long> userIds = new ArrayList<>();
            userIds.add(companyUserId); // 加入公司管理员自己
            for (SysUser user : companyUsers) {
                userIds.add(user.getUserId());
            }
            callRecord.getParams().put("dataPermissionUserIds", userIds);
        } else if (!isAdmin) {
            // 没有筛选参数且非超级管理员时，应用默认数据权限
            callRecord = callRecordService.applyDataPermission(callRecord, currentUserId);
        }

        // 处理录音状态筛选
        if (hasRecording != null) {
            callRecord.getParams().put("hasRecording", hasRecording);
        }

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
    @GetMapping(value = "/{id:\\d+}")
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
	@DeleteMapping("/{ids:[\\d,]+}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(callRecordService.deleteCallRecordByIds(ids));
    }

    /**
     * 获取通话统计数据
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
            params = callRecordService.applyStatisticsDataPermission(params, currentUserId, companyUserId, ministerUserId, salesmanUserId);
        } else {
            // 超级管理员可以根据筛选条件查看数据
            if (companyUserId != null) {
                params.put("dataPermissionGroupUserId", companyUserId);
            } else if (ministerUserId != null) {
                // 查询部长和其下属业务员
                params = callRecordService.getMinisterAndSubordinatesIds(params, ministerUserId);
            } else if (salesmanUserId != null) {
                // 查询指定业务员
                List<Long> userIds = new ArrayList<>();
                userIds.add(salesmanUserId);
                params.put("dataPermissionUserIds", userIds);
            }
        }

        CallStatisticsVO statistics = callRecordService.selectCallStatistics(params);
        return success(statistics);
    }

    /**
     * 获取用户通话统计列表
     */
    @GetMapping("/userStatistics")
    public TableDataInfo getUserStatistics(
            @RequestParam(required = false) Long subAdminUserId,
            @RequestParam(required = false) Long companyUserId,
            @RequestParam(required = false) Long ministerUserId,
            @RequestParam(required = false) Long salesmanUserId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime)
    {
        Map<String, Object> params = new HashMap<>();
        params.put("startTime", startTime);
        params.put("endTime", endTime);

        // 数据权限控制：根据当前登录用户的角色过滤统计数据
        Long currentUserId = SecurityUtils.getUserId();
        boolean isAdmin = SecurityUtils.isAdmin(currentUserId);

        // 获取当前用户角色
        SysUser currentUser = userMapper.selectUserById(currentUserId);
        List<com.ruoyi.common.core.domain.entity.SysRole> roles = currentUser.getRoles();
        boolean isSubAdmin = roles.stream().anyMatch(role -> role.getRoleId() == 103L);
        boolean isCompanyManager = roles.stream().anyMatch(role -> role.getRoleId() == 102L);
        boolean isMinister = roles.stream().anyMatch(role -> role.getRoleId() == 101L);

        if (isAdmin) {
            // 超级管理员：支持多条件组合筛选或单独筛选任意层级
            List<Long> userIds = new ArrayList<>();
            
            // 优先级：业务员 > 部长 > 公司管理员 > 子管理员
            if (salesmanUserId != null) {
                // 筛选了业务员，只查看该业务员
                userIds.add(salesmanUserId);
            } else if (ministerUserId != null) {
                // 筛选了部长，查看该部长和其下属
                params = callRecordService.getMinisterAndSubordinatesIds(params, ministerUserId);
            } else if (companyUserId != null) {
                // 筛选了公司管理员，查看该公司下所有用户
                SysUser queryUser = new SysUser();
                queryUser.setCompanyUserId(companyUserId);
                List<SysUser> companyUsers = userMapper.selectUserList(queryUser);
                
                userIds.add(companyUserId); // 加入公司管理员自己
                for (SysUser user : companyUsers) {
                    userIds.add(user.getUserId());
                }
            } else if (subAdminUserId != null) {
                // 筛选了子管理员，查看该子管理员下所有用户
                SysUser queryUser = new SysUser();
                queryUser.setSubAdminUserId(subAdminUserId);
                List<SysUser> subAdminUsers = userMapper.selectUserList(queryUser);
                
                userIds.add(subAdminUserId); // 加入子管理员自己
                for (SysUser user : subAdminUsers) {
                    userIds.add(user.getUserId());
                }
            }
            
            // 只有当有具体筛选条件时才设置权限参数
            if (!userIds.isEmpty() || ministerUserId != null) {
                if (!userIds.isEmpty()) {
                    params.put("dataPermissionUserIds", userIds);
                }
            }
            // 如果都没筛选，查看所有用户（不设置权限参数）
        } else if (isSubAdmin) {
            // 子管理员：查看自己和下属公司所有用户
            if (salesmanUserId != null) {
                // 筛选了业务员，只查看该业务员
                List<Long> userIds = new ArrayList<>();
                userIds.add(salesmanUserId);
                params.put("dataPermissionUserIds", userIds);
            } else if (ministerUserId != null) {
                // 筛选了部长，查看该部长和其下属
                params = callRecordService.getMinisterAndSubordinatesIds(params, ministerUserId);
            } else if (companyUserId != null) {
                // 筛选了公司管理员，查看该公司下所有用户
                SysUser queryUser = new SysUser();
                queryUser.setCompanyUserId(companyUserId);
                List<SysUser> companyUsers = userMapper.selectUserList(queryUser);
                
                List<Long> userIds = new ArrayList<>();
                userIds.add(companyUserId); // 加入公司管理员自己
                for (SysUser user : companyUsers) {
                    userIds.add(user.getUserId());
                }
                params.put("dataPermissionUserIds", userIds);
            } else {
                // 没有筛选，查看自己和所有下属公司用户
                SysUser queryUser = new SysUser();
                queryUser.setSubAdminUserId(currentUserId);
                List<SysUser> subAdminUsers = userMapper.selectUserList(queryUser);
                
                List<Long> userIds = new ArrayList<>();
                userIds.add(currentUserId); // 加入自己
                for (SysUser user : subAdminUsers) {
                    userIds.add(user.getUserId());
                }
                params.put("dataPermissionUserIds", userIds);
            }
        } else if (isCompanyManager) {
            // 公司管理员：查看公司下所有用户
            if (salesmanUserId != null) {
                // 筛选了业务员，只查看该业务员
                List<Long> userIds = new ArrayList<>();
                userIds.add(salesmanUserId);
                params.put("dataPermissionUserIds", userIds);
            } else if (ministerUserId != null) {
                // 筛选了部长，查看该部长和其下属
                params = callRecordService.getMinisterAndSubordinatesIds(params, ministerUserId);
            } else {
                // 没有筛选，查看整个公司所有用户
                SysUser queryUser = new SysUser();
                queryUser.setCompanyUserId(currentUserId);
                List<SysUser> companyUsers = userMapper.selectUserList(queryUser);
                
                List<Long> userIds = new ArrayList<>();
                userIds.add(currentUserId); // 加入自己
                for (SysUser user : companyUsers) {
                    userIds.add(user.getUserId());
                }
                params.put("dataPermissionUserIds", userIds);
            }
        } else if (isMinister) {
            // 部长：查看自己和下属业务员
            if (salesmanUserId != null) {
                // 筛选了业务员，验证是否是自己的下属
                SysUser salesmanUser = userMapper.selectUserById(salesmanUserId);
                if (salesmanUser != null && currentUserId.equals(salesmanUser.getParentUserId())) {
                    // 是自己的下属，允许查看
                    List<Long> userIds = new ArrayList<>();
                    userIds.add(salesmanUserId);
                    params.put("dataPermissionUserIds", userIds);
                } else {
                    // 不是自己的下属，查看自己和所有下属
                    params = callRecordService.getMinisterAndSubordinatesIds(params, currentUserId);
                }
            } else {
                // 没有筛选，查看自己和所有下属
                params = callRecordService.getMinisterAndSubordinatesIds(params, currentUserId);
            }
        } else {
            // 业务员及其他角色：只能查看自己
            List<Long> userIds = new ArrayList<>();
            userIds.add(currentUserId);
            params.put("dataPermissionUserIds", userIds);
        }

        startPage();
        List<UserCallStatisticsVO> list = callRecordService.selectUserCallStatisticsList(params);
        return getDataTable(list);
    }

    /**
     * 设置当前用户实时通话状态
     */
    @PostMapping("/activeCall")
    public AjaxResult setActiveCall(@RequestBody ActiveCallVO activeCall)
    {
        Long userId = SecurityUtils.getUserId();
        activeCallService.setActiveCall(userId, activeCall);
        return success();
    }

    /**
     * 获取当前用户实时通话状态
     */
    @GetMapping("/activeCall")
    public AjaxResult getActiveCall()
    {
        Long userId = SecurityUtils.getUserId();
        ActiveCallVO activeCall = activeCallService.getActiveCall(userId);
        return success(activeCall);
    }

    /**
     * 清除当前用户实时通话状态
     */
    @DeleteMapping("/activeCall")
    public AjaxResult clearActiveCall()
    {
        Long userId = SecurityUtils.getUserId();
        activeCallService.clearActiveCall(userId);
        return success();
    }

}
