package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.CallRecordMapper;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.domain.CallRecord;
import com.ruoyi.system.domain.vo.CallStatisticsVO;
import com.ruoyi.system.domain.vo.UserCallStatisticsVO;
import com.ruoyi.system.service.ICallRecordService;

/**
 * 通话记录Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-30
 */
@Service
public class CallRecordServiceImpl implements ICallRecordService
{
    @Autowired
    private CallRecordMapper callRecordMapper;

    @Autowired
    private SysUserMapper userMapper;

    /**
     * 查询通话记录
     *
     * @param id 通话记录主键
     * @return 通话记录
     */
    @Override
    public CallRecord selectCallRecordById(Long id)
    {
        return callRecordMapper.selectCallRecordById(id);
    }

    /**
     * 查询通话记录列表
     *
     * @param callRecord 通话记录
     * @return 通话记录
     */
    @Override
    public List<CallRecord> selectCallRecordList(CallRecord callRecord)
    {
        return callRecordMapper.selectCallRecordList(callRecord);
    }

    /**
     * 新增通话记录
     *
     * @param callRecord 通话记录
     * @return 结果
     */
    @Override
    public int insertCallRecord(CallRecord callRecord)
    {
        // 如果没有设置userId，则使用当前登录用户ID
        if (callRecord.getUserId() == null) {
            try {
                Long currentUserId = SecurityUtils.getUserId();
                callRecord.setUserId(currentUserId);
            } catch (Exception e) {
                // 如果获取不到当前用户ID（如后台任务），保持为null
            }
        }
        if(StringUtils.isNotEmpty(callRecord.getCallRecordingUrl())){
  //          callRecord.setCallRecordingUrl(callRecord.getCallRecordingUrl().replace("http://localhost:8085","http://xcx.longkangjk.com:8081/dev-api"));
            callRecord.setCallRecordingUrl(callRecord.getCallRecordingUrl().replace("http://localhost:8085","http://111.23.151.15:81/dev-api"));
            callRecord.setCallRecordingUrl(callRecord.getCallRecordingUrl().replace("http://192.168.0.101:8080","http://111.23.151.15:81/dev-api"));
        }
        callRecord.setCreateTime(DateUtils.getNowDate());
        return callRecordMapper.insertCallRecord(callRecord);
    }

    /**
     * 修改通话记录
     *
     * @param callRecord 通话记录
     * @return 结果
     */
    @Override
    public int updateCallRecord(CallRecord callRecord)
    {
        callRecord.setUpdateTime(DateUtils.getNowDate());
        return callRecordMapper.updateCallRecord(callRecord);
    }

    /**
     * 批量删除通话记录
     *
     * @param ids 需要删除的通话记录主键
     * @return 结果
     */
    @Override
    public int deleteCallRecordByIds(Long[] ids)
    {
        return callRecordMapper.deleteCallRecordByIds(ids);
    }

    /**
     * 删除通话记录信息
     *
     * @param id 通话记录主键
     * @return 结果
     */
    @Override
    public int deleteCallRecordById(Long id)
    {
        return callRecordMapper.deleteCallRecordById(id);
    }

    /**
     * 查询通话统计数据
     *
     * @param params 查询参数
     * @return 统计数据
     */
    @Override
    public CallStatisticsVO selectCallStatistics(Map<String, Object> params)
    {
        return callRecordMapper.selectCallStatistics(params);
    }

    /**
     * 根据当前用户应用数据权限
     *
     * @param callRecord 通话记录查询对象
     * @param currentUserId 当前用户ID
     * @return 应用权限后的通话记录查询对象
     */
    @Override
    public CallRecord applyDataPermission(CallRecord callRecord, Long currentUserId)
    {
        // 获取当前用户信息
        SysUser currentUser = userMapper.selectUserById(currentUserId);
        if (currentUser == null) {
            return callRecord;
        }

        // 获取用户角色
        List<SysRole> roles = currentUser.getRoles();
        if (roles == null || roles.isEmpty()) {
            // 没有角色，只能看到自己创建的通话记录
            callRecord.getParams().put("dataPermissionUserId", currentUserId);
            return callRecord;
        }

        // 判断用户角色
        boolean isCompanyManager = roles.stream().anyMatch(role -> role.getRoleId() == 102L);
        boolean isMinister = roles.stream().anyMatch(role -> role.getRoleId() == 101L);

        if (isCompanyManager) {
            // 公司管理员：查看公司下所有用户创建的通话记录
            // 查询所有 groupUserId = 当前用户ID 的用户
            SysUser queryUser = new SysUser();
            queryUser.setCompanyUserId(currentUserId);
            List<SysUser> companyUsers = userMapper.selectUserList(queryUser);

            List<Long> userIds = new ArrayList<>();
            userIds.add(currentUserId); // 加入自己
            for (SysUser user : companyUsers) {
                userIds.add(user.getUserId());
            }

            callRecord.getParams().put("dataPermissionUserIds", userIds);
        }
        else if (isMinister) {
            // 部长：查看自己和下属业务员创建的通话记录
            List<Long> userIds = new ArrayList<>();
            userIds.add(currentUserId); // 加入自己

            // 查询所有下属业务员（parentUserId = 当前用户ID）
            SysUser queryUser = new SysUser();
            queryUser.setParentUserId(currentUserId);
            List<SysUser> subordinates = userMapper.selectUserList(queryUser);
            for (SysUser subordinate : subordinates) {
                userIds.add(subordinate.getUserId());
            }

            callRecord.getParams().put("dataPermissionUserIds", userIds);
        }
        else {
            // 业务员及其他角色：只能查看自己创建的通话记录
            callRecord.getParams().put("dataPermissionUserId", currentUserId);
        }

        return callRecord;
    }

    /**
     * 应用统计数据权限
     *
     * @param params 统计查询参数
     * @param currentUserId 当前用户ID
     * @param companyUserId 筛选的公司管理员ID
     * @param ministerUserId 筛选的部长ID
     * @param salesmanUserId 筛选的业务员ID
     * @return 应用权限后的参数
     */
    @Override
    public Map<String, Object> applyStatisticsDataPermission(Map<String, Object> params, Long currentUserId, Long companyUserId, Long ministerUserId, Long salesmanUserId)
    {
        // 获取当前用户信息
        SysUser currentUser = userMapper.selectUserById(currentUserId);
        if (currentUser == null) {
            return params;
        }

        // 获取用户角色
        List<SysRole> roles = currentUser.getRoles();
        if (roles == null || roles.isEmpty()) {
            // 没有角色，只能看到自己的统计数据
            List<Long> userIds = new ArrayList<>();
            userIds.add(currentUserId);
            params.put("dataPermissionUserIds", userIds);
            return params;
        }

        // 判断用户角色
        boolean isCompanyManager = roles.stream().anyMatch(role -> role.getRoleId() == 102L);
        boolean isMinister = roles.stream().anyMatch(role -> role.getRoleId() == 101L);

        if (isCompanyManager) {
            // 公司管理员：查看公司下所有用户的统计数据
            if (ministerUserId != null) {
                // 筛选了部长，查看该部长和其下属
                params = getMinisterAndSubordinatesIds(params, ministerUserId);
            } else if (salesmanUserId != null) {
                // 筛选了业务员，查看该业务员
                params.put("dataPermissionUserId", salesmanUserId);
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
        }
        else if (isMinister) {
            // 部长：查看自己和下属业务员的统计数据
            if (salesmanUserId != null) {
                // 筛选了业务员，验证该业务员是否是自己的下属
                SysUser salesmanUser = userMapper.selectUserById(salesmanUserId);
                if (salesmanUser != null && currentUserId.equals(salesmanUser.getParentUserId())) {
                    // 是自己的下属，允许查看
                    params.put("dataPermissionUserId", salesmanUserId);
                } else {
                    // 不是自己的下属，只能看到自己和自己的下属
                    params = getMinisterAndSubordinatesIds(params, currentUserId);
                }
            } else {
                // 没有筛选，查看自己和所有下属
                params = getMinisterAndSubordinatesIds(params, currentUserId);
            }
        }
        else {
            // 业务员及其他角色：只能查看自己的统计数据，忽略所有筛选条件
            params.put("dataPermissionUserId", currentUserId);
        }

        return params;
    }

    /**
     * 获取部长和下属业务员的ID列表
     *
     * @param params 参数Map
     * @param ministerUserId 部长用户ID
     * @return 包含用户ID列表的参数Map
     */
    @Override
    public Map<String, Object> getMinisterAndSubordinatesIds(Map<String, Object> params, Long ministerUserId)
    {
        List<Long> userIds = new ArrayList<>();
        userIds.add(ministerUserId); // 加入部长自己

        // 查询所有下属业务员（parentUserId = 部长用户ID）
        SysUser queryUser = new SysUser();
        queryUser.setParentUserId(ministerUserId);
        List<SysUser> subordinates = userMapper.selectUserList(queryUser);
        for (SysUser subordinate : subordinates) {
            userIds.add(subordinate.getUserId());
        }

        params.put("dataPermissionUserIds", userIds);
        return params;
    }

    /**
     * 查询用户通话统计列表
     *
     * @param params 查询参数
     * @return 用户统计数据列表
     */
    @Override
    public List<UserCallStatisticsVO> selectUserCallStatisticsList(Map<String, Object> params)
    {
        return callRecordMapper.selectUserCallStatisticsList(params);
    }

    /**
     * 查询用户通话统计列表（树形展示）
     *
     * @param params 查询参数（支持parentUserId、subAdminUserId、companyUserId、ministerUserId、salesmanUserId、startTime、endTime等）
     * @return 用户统计数据列表（包含角色信息）
     */
    @Override
    public List<UserCallStatisticsVO> selectUserCallStatisticsTree(Map<String, Object> params)
    {
        return callRecordMapper.selectUserCallStatisticsTree(params);
    }

    /**
     * 查询公司聚合统计（某子管理员下的各个公司的总统计）
     *
     * @param params 查询参数（subAdminUserId, startTime, endTime等）
     * @return 公司聚合统计列表
     */
    @Override
    public List<UserCallStatisticsVO> selectCompanyAggregateStatistics(Map<String, Object> params)
    {
        return callRecordMapper.selectCompanyAggregateStatistics(params);
    }

    /**
     * 查询部门聚合统计（某公司下的各个部门的总统计，包括直属业务员）
     *
     * @param params 查询参数（companyUserId, startTime, endTime等）
     * @return 部门聚合统计列表
     */
    @Override
    public List<UserCallStatisticsVO> selectDepartmentAggregateStatistics(Map<String, Object> params)
    {
        return callRecordMapper.selectDepartmentAggregateStatistics(params);
    }

    /**
     * 查询个人统计（某部门下的各个业务员）
     *
     * @param params 查询参数（parentUserId或companyUserId, startTime, endTime等）
     * @return 业务员个人统计列表
     */
    @Override
    public List<UserCallStatisticsVO> selectPersonStatistics(Map<String, Object> params)
    {
        return callRecordMapper.selectPersonStatistics(params);
    }
}
