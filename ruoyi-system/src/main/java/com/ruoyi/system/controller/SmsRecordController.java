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
import com.ruoyi.system.domain.SmsRecord;
import com.ruoyi.system.domain.vo.SmsStatisticsVO;
import com.ruoyi.system.domain.vo.UserSmsStatisticsVO;
import com.ruoyi.system.service.ISmsRecordService;
import com.ruoyi.system.mapper.SysUserMapper;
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

    @Autowired
    private SysUserMapper userMapper;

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
        
        if (isAdmin) {
            // 超级管理员：支持多条件组合筛选或单独筛选任意层级
            List<Long> userIds = new ArrayList<>();
            
            // 优先级：业务员 > 部长 > 公司管理员
            if (salesmanUserId != null) {
                // 筛选了业务员，只查看该业务员
                userIds.add(salesmanUserId);
            } else if (ministerUserId != null) {
                // 筛选了部长，查看该部长和其下属
                params = smsRecordService.getMinisterAndSubordinatesIds(params, ministerUserId);
            } else if (companyUserId != null) {
                // 筛选了公司管理员，查看该公司下所有用户
                SysUser queryUser = new SysUser();
                queryUser.setCompanyUserId(companyUserId);
                List<SysUser> companyUsers = userMapper.selectUserList(queryUser);
                
                userIds.add(companyUserId); // 加入公司管理员自己
                for (SysUser user : companyUsers) {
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
        } else {
            // 非超级管理员需要根据角色过滤数据
            params = smsRecordService.applyStatisticsDataPermission(params, currentUserId, companyUserId, ministerUserId, salesmanUserId);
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

    /**
     * 获取用户短信统计列表（树形聚合展示）
     * nodeType: 节点类型 - null(初始)/company(公司聚合)/department(部门聚合)/person(个人)
     * nodeId: 节点ID - 用于懒加载时指定父节点
     */
    @GetMapping("/userStatisticsTree")
    public TableDataInfo getUserStatisticsTree(
            @RequestParam(value = "nodeType", required = false) String nodeType,
            @RequestParam(value = "nodeId", required = false) Long nodeId,
            @RequestParam(value = "subAdminUserId", required = false) Long subAdminUserId,
            @RequestParam(value = "companyUserId", required = false) Long companyUserId,
            @RequestParam(value = "ministerUserId", required = false) Long ministerUserId,
            @RequestParam(value = "salesmanUserId", required = false) Long salesmanUserId,
            @RequestParam(value = "startTime", required = false) String startTime,
            @RequestParam(value = "endTime", required = false) String endTime)
    {
        Map<String, Object> params = new HashMap<>();
        params.put("startTime", startTime);
        params.put("endTime", endTime);

        // 数据权限控制
        Long currentUserId = SecurityUtils.getUserId();
        boolean isAdmin = SecurityUtils.isAdmin(currentUserId);
        SysUser currentUser = userMapper.selectUserById(currentUserId);
        List<com.ruoyi.common.core.domain.entity.SysRole> roles = currentUser.getRoles();
        boolean isSubAdmin = roles.stream().anyMatch(role -> role.getRoleId() == 103L);
        boolean isCompanyManager = roles.stream().anyMatch(role -> role.getRoleId() == 102L);
        boolean isMinister = roles.stream().anyMatch(role -> role.getRoleId() == 101L);

        List<UserSmsStatisticsVO> list = new ArrayList<>();

        // 根据nodeType判断查询类型
        if (nodeType == null || nodeType.isEmpty()) {
            // 初始加载：根据筛选条件或角色显示对应的聚合层级
            
            // 优先级：业务员 > 部长 > 公司管理员 > 子管理员 > 角色默认
            if (salesmanUserId != null) {
                // 筛选了业务员：只显示该业务员的个人数据
                List<Long> userIds = new ArrayList<>();
                userIds.add(salesmanUserId);
                params.put("userIds", userIds);
                list = smsRecordService.selectPersonStatistics(params);
            } else if (ministerUserId != null) {
                // 筛选了部长：先显示部长自己的统计，再显示该部长下的各个业务员的个人数据
                // 1. 获取部长自己的统计
                Map<String, Object> ministerParams = new HashMap<>();
                ministerParams.put("startTime", startTime);
                ministerParams.put("endTime", endTime);
                List<Long> ministerUserIds = new ArrayList<>();
                ministerUserIds.add(ministerUserId);
                ministerParams.put("userIds", ministerUserIds);
                List<UserSmsStatisticsVO> ministerStats = smsRecordService.selectPersonStatistics(ministerParams);
                
                // 2. 获取部长下属业务员的统计
                params.put("parentUserId", ministerUserId);
                List<UserSmsStatisticsVO> subordinateStats = smsRecordService.selectPersonStatistics(params);
                
                // 3. 合并：部长自己的统计在前
                list.addAll(ministerStats);
                list.addAll(subordinateStats);
            } else if (companyUserId != null) {
                // 筛选了公司管理员：先显示公司管理员自己的统计，再显示该公司下的各个部门聚合数据
                // 1. 获取公司管理员自己的统计
                Map<String, Object> companyManagerParams = new HashMap<>();
                companyManagerParams.put("startTime", startTime);
                companyManagerParams.put("endTime", endTime);
                List<Long> companyManagerUserIds = new ArrayList<>();
                companyManagerUserIds.add(companyUserId);
                companyManagerParams.put("userIds", companyManagerUserIds);
                List<UserSmsStatisticsVO> companyManagerStats = smsRecordService.selectPersonStatistics(companyManagerParams);
                
                // 2. 获取公司下的部门聚合统计
                params.put("companyUserId", companyUserId);
                List<UserSmsStatisticsVO> departmentStats = smsRecordService.selectDepartmentAggregateStatistics(params);
                
                // 3. 合并：公司管理员自己的统计在前
                list.addAll(companyManagerStats);
                list.addAll(departmentStats);
            } else if (subAdminUserId != null) {
                // 筛选了子管理员：先显示子管理员自己的统计，再显示该子管理员下的各个公司聚合数据
                // 1. 获取子管理员自己的统计
                Map<String, Object> subAdminParams = new HashMap<>();
                subAdminParams.put("startTime", startTime);
                subAdminParams.put("endTime", endTime);
                List<Long> subAdminUserIds = new ArrayList<>();
                subAdminUserIds.add(subAdminUserId);
                subAdminParams.put("userIds", subAdminUserIds);
                List<UserSmsStatisticsVO> subAdminStats = smsRecordService.selectPersonStatistics(subAdminParams);
                
                // 2. 获取子管理员下的公司聚合统计
                params.put("subAdminUserId", subAdminUserId);
                List<UserSmsStatisticsVO> companyStats = smsRecordService.selectCompanyAggregateStatistics(params);
                
                // 3. 合并：子管理员自己的统计在前
                list.addAll(subAdminStats);
                list.addAll(companyStats);
            } else {
                // 没有筛选：根据角色显示默认层级
                if (isAdmin) {
                    // 超级管理员：显示所有公司的聚合数据
                    list = smsRecordService.selectCompanyAggregateStatistics(params);
                } else if (isSubAdmin) {
                    // 子管理员：先显示自己的统计，再显示管理的各个公司的聚合数据
                    // 1. 获取子管理员自己的统计
                    Map<String, Object> subAdminParams = new HashMap<>();
                    subAdminParams.put("startTime", startTime);
                    subAdminParams.put("endTime", endTime);
                    List<Long> subAdminUserIds = new ArrayList<>();
                    subAdminUserIds.add(currentUserId);
                    subAdminParams.put("userIds", subAdminUserIds);
                    List<UserSmsStatisticsVO> subAdminStats = smsRecordService.selectPersonStatistics(subAdminParams);
                    
                    // 2. 获取子管理员下的公司聚合统计
                    params.put("subAdminUserId", currentUserId);
                    List<UserSmsStatisticsVO> companyStats = smsRecordService.selectCompanyAggregateStatistics(params);
                    
                    // 3. 合并
                    list.addAll(subAdminStats);
                    list.addAll(companyStats);
                } else if (isCompanyManager) {
                    // 公司管理员：先显示自己的统计，再显示各个部门的聚合数据
                    // 1. 获取公司管理员自己的统计
                    Map<String, Object> companyManagerParams = new HashMap<>();
                    companyManagerParams.put("startTime", startTime);
                    companyManagerParams.put("endTime", endTime);
                    List<Long> companyManagerUserIds = new ArrayList<>();
                    companyManagerUserIds.add(currentUserId);
                    companyManagerParams.put("userIds", companyManagerUserIds);
                    List<UserSmsStatisticsVO> companyManagerStats = smsRecordService.selectPersonStatistics(companyManagerParams);
                    
                    // 2. 获取公司下的部门聚合统计
                    params.put("companyUserId", currentUserId);
                    List<UserSmsStatisticsVO> departmentStats = smsRecordService.selectDepartmentAggregateStatistics(params);
                    
                    // 3. 合并
                    list.addAll(companyManagerStats);
                    list.addAll(departmentStats);
                } else if (isMinister) {
                    // 部长：先显示自己的统计，再显示各个业务员的个人数据
                    // 1. 获取部长自己的统计
                    Map<String, Object> ministerParams = new HashMap<>();
                    ministerParams.put("startTime", startTime);
                    ministerParams.put("endTime", endTime);
                    List<Long> ministerUserIds = new ArrayList<>();
                    ministerUserIds.add(currentUserId);
                    ministerParams.put("userIds", ministerUserIds);
                    List<UserSmsStatisticsVO> ministerStats = smsRecordService.selectPersonStatistics(ministerParams);
                    
                    // 2. 获取部长下属业务员的统计
                    params.put("parentUserId", currentUserId);
                    List<UserSmsStatisticsVO> subordinateStats = smsRecordService.selectPersonStatistics(params);
                    
                    // 3. 合并
                    list.addAll(ministerStats);
                    list.addAll(subordinateStats);
                } else {
                    // 业务员：只显示自己的数据
                    List<Long> userIds = new ArrayList<>();
                    userIds.add(currentUserId);
                    params.put("userIds", userIds);
                    list = smsRecordService.selectPersonStatistics(params);
                }
            }
        } else if ("company".equals(nodeType)) {
            // 懒加载：展开某个公司，先显示公司管理员自己的统计，再显示各个部门的聚合数据
            // 1. 获取公司管理员自己的统计
            Map<String, Object> companyManagerParams = new HashMap<>();
            companyManagerParams.put("startTime", startTime);
            companyManagerParams.put("endTime", endTime);
            List<Long> companyManagerUserIds = new ArrayList<>();
            companyManagerUserIds.add(nodeId);
            companyManagerParams.put("userIds", companyManagerUserIds);
            List<UserSmsStatisticsVO> companyManagerStats = smsRecordService.selectPersonStatistics(companyManagerParams);
            
            // 2. 获取公司下的部门聚合统计
            params.put("companyUserId", nodeId);
            List<UserSmsStatisticsVO> departmentStats = smsRecordService.selectDepartmentAggregateStatistics(params);
            
            // 3. 合并
            list.addAll(companyManagerStats);
            list.addAll(departmentStats);
        } else if ("department".equals(nodeType)) {
            // 懒加载：展开某个部门，只显示各个业务员的个人数据（不包含部长自己）
            // 获取部长下属业务员的统计
            params.put("parentUserId", nodeId);
            List<UserSmsStatisticsVO> subordinateStats = smsRecordService.selectPersonStatistics(params);
            
            list.addAll(subordinateStats);
        }
        // person类型不需要懒加载（业务员是叶子节点）

        TableDataInfo dataInfo = new TableDataInfo();
        dataInfo.setRows(list);
        dataInfo.setTotal(list.size());
        return dataInfo;
    }
}
