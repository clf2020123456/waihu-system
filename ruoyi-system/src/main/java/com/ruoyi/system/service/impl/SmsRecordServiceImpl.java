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
import com.ruoyi.system.mapper.SmsRecordMapper;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.mapper.CustomerMapper;
import com.ruoyi.system.domain.SmsRecord;
import com.ruoyi.system.domain.Customer;
import com.ruoyi.system.domain.vo.SmsStatisticsVO;
import com.ruoyi.system.domain.vo.UserSmsStatisticsVO;
import com.ruoyi.system.service.ISmsRecordService;

/**
 * 短信记录Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-30
 */
@Service
public class SmsRecordServiceImpl implements ISmsRecordService
{
    @Autowired
    private SmsRecordMapper smsRecordMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private CustomerMapper customerMapper;

    /**
     * 查询短信记录
     *
     * @param id 短信记录主键
     * @return 短信记录
     */
    @Override
    public SmsRecord selectSmsRecordById(Long id)
    {
        return smsRecordMapper.selectSmsRecordById(id);
    }

    /**
     * 查询短信记录列表
     *
     * @param smsRecord 短信记录
     * @return 短信记录
     */
    @Override
    public List<SmsRecord> selectSmsRecordList(SmsRecord smsRecord)
    {
        return smsRecordMapper.selectSmsRecordList(smsRecord);
    }

    /**
     * 新增短信记录
     *
     * @param smsRecord 短信记录
     * @return 结果
     */
    @Override
    public int insertSmsRecord(SmsRecord smsRecord)
    {
        // 如果没有设置userId，则使用当前登录用户ID
        if (smsRecord.getUserId() == null) {
            try {
                Long currentUserId = SecurityUtils.getUserId();
                smsRecord.setUserId(currentUserId);
            } catch (Exception e) {
                // 如果获取不到当前用户ID（如后台任务），保持为null
            }
        }
        smsRecord.setCreateTime(DateUtils.getNowDate());
        int result = smsRecordMapper.insertSmsRecord(smsRecord);
        
        // 插入短信记录成功后，根据手机号更新客户表的 sms_status 为 1（已发送）
        if (result > 0 && StringUtils.isNotEmpty(smsRecord.getPhone())) {
            try {
                // 查询客户
                Customer queryCustomer = new Customer();
                queryCustomer.setPhone(smsRecord.getPhone());
                List<Customer> customers = customerMapper.selectCustomerList(queryCustomer);
                
                // 更新所有匹配手机号的客户的短信状态
                if (customers != null && !customers.isEmpty()) {
                    for (Customer customer : customers) {
                        customer.setSmsStatus("1"); // 1=已发送
                        customer.setUpdateTime(DateUtils.getNowDate());
                        customerMapper.updateCustomer(customer);
                    }
                }
            } catch (Exception e) {
                // 更新客户状态失败不影响短信记录的插入
                // 可以记录日志，但不抛出异常
                System.err.println("更新客户短信状态失败: " + e.getMessage());
            }
        }
        
        return result;
    }

    /**
     * 修改短信记录
     *
     * @param smsRecord 短信记录
     * @return 结果
     */
    @Override
    public int updateSmsRecord(SmsRecord smsRecord)
    {
        smsRecord.setUpdateTime(DateUtils.getNowDate());
        return smsRecordMapper.updateSmsRecord(smsRecord);
    }

    /**
     * 批量删除短信记录
     *
     * @param ids 需要删除的短信记录主键
     * @return 结果
     */
    @Override
    public int deleteSmsRecordByIds(Long[] ids)
    {
        return smsRecordMapper.deleteSmsRecordByIds(ids);
    }

    /**
     * 删除短信记录信息
     *
     * @param id 短信记录主键
     * @return 结果
     */
    @Override
    public int deleteSmsRecordById(Long id)
    {
        return smsRecordMapper.deleteSmsRecordById(id);
    }

    /**
     * 根据当前用户应用数据权限
     *
     * @param smsRecord 短信记录查询对象
     * @param currentUserId 当前用户ID
     * @return 应用权限后的短信记录查询对象
     */
    @Override
    public SmsRecord applyDataPermission(SmsRecord smsRecord, Long currentUserId)
    {
        // 获取当前用户信息
        SysUser currentUser = userMapper.selectUserById(currentUserId);
        if (currentUser == null) {
            return smsRecord;
        }

        // 获取用户角色
        List<SysRole> roles = currentUser.getRoles();
        if (roles == null || roles.isEmpty()) {
            // 没有角色，只能看到自己创建的短信记录
            smsRecord.getParams().put("dataPermissionUserId", currentUserId);
            return smsRecord;
        }

        // 判断用户角色
        boolean isCompanyManager = roles.stream().anyMatch(role -> role.getRoleId() == 102L);
        boolean isMinister = roles.stream().anyMatch(role -> role.getRoleId() == 101L);

        if (isCompanyManager) {
            // 公司管理员：查看公司下所有用户创建的短信记录
            // 查询所有 groupUserId = 当前用户ID 的用户
            SysUser queryUser = new SysUser();
            queryUser.setCompanyUserId(currentUserId);
            List<SysUser> companyUsers = userMapper.selectUserList(queryUser);

            List<Long> userIds = new ArrayList<>();
            userIds.add(currentUserId); // 加入自己
            for (SysUser user : companyUsers) {
                userIds.add(user.getUserId());
            }

            smsRecord.getParams().put("dataPermissionUserIds", userIds);
        }
        else if (isMinister) {
            // 部长：查看自己和下属业务员创建的短信记录
            List<Long> userIds = new ArrayList<>();
            userIds.add(currentUserId); // 加入自己

            // 查询所有下属业务员（parentUserId = 当前用户ID）
            SysUser queryUser = new SysUser();
            queryUser.setParentUserId(currentUserId);
            List<SysUser> subordinates = userMapper.selectUserList(queryUser);
            for (SysUser subordinate : subordinates) {
                userIds.add(subordinate.getUserId());
            }

            smsRecord.getParams().put("dataPermissionUserIds", userIds);
        }
        else {
            // 业务员及其他角色：只能查看自己创建的短信记录
            smsRecord.getParams().put("dataPermissionUserId", currentUserId);
        }

        return smsRecord;
    }

    /**
     * 查询短信统计数据
     *
     * @param params 查询参数
     * @return 统计数据
     */
    @Override
    public SmsStatisticsVO selectSmsStatistics(Map<String, Object> params)
    {
        return smsRecordMapper.selectSmsStatistics(params);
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
     * 查询公司聚合统计
     *
     * @param params 查询参数
     * @return 公司聚合统计列表
     */
    @Override
    public List<UserSmsStatisticsVO> selectCompanyAggregateStatistics(Map<String, Object> params)
    {
        return smsRecordMapper.selectCompanyAggregateStatistics(params);
    }

    /**
     * 查询部门聚合统计
     *
     * @param params 查询参数
     * @return 部门聚合统计列表
     */
    @Override
    public List<UserSmsStatisticsVO> selectDepartmentAggregateStatistics(Map<String, Object> params)
    {
        return smsRecordMapper.selectDepartmentAggregateStatistics(params);
    }

    /**
     * 查询个人统计
     *
     * @param params 查询参数
     * @return 个人统计列表
     */
    @Override
    public List<UserSmsStatisticsVO> selectPersonStatistics(Map<String, Object> params)
    {
        return smsRecordMapper.selectPersonStatistics(params);
    }
}
