package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.SmsRecordMapper;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.domain.SmsRecord;
import com.ruoyi.system.domain.vo.SmsStatisticsVO;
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
        smsRecord.setCreateTime(DateUtils.getNowDate());
        return smsRecordMapper.insertSmsRecord(smsRecord);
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
            // 没有角色，只能看到自己的短信记录
            List<Long> userIds = new ArrayList<>();
            userIds.add(currentUserId);
            smsRecord.getParams().put("dataPermissionUserIds", userIds);
            return smsRecord;
        }

        // 判断用户角色
        boolean isCompanyManager = roles.stream().anyMatch(role -> role.getRoleId() == 102L);
        boolean isMinister = roles.stream().anyMatch(role -> role.getRoleId() == 101L);
        boolean isSalesman = roles.stream().anyMatch(role -> role.getRoleId() == 2L);

        if (isCompanyManager) {
            // 公司管理员：查看所属公司下的所有短信记录（通过groupUserId = 当前用户ID）
            smsRecord.getParams().put("dataPermissionGroupUserId", currentUserId);
        } 
        else if (isMinister) {
            // 部长：查看自己部门及下属业务员的所有短信记录
            // 需要查询自己和所有parentUserId = 当前用户ID的业务员
            List<Long> userIds = new ArrayList<>();
            userIds.add(currentUserId); // 加入自己
            
            // 查询所有下属业务员（parentUserId = 当前用户ID）
            SysUser queryUser = new SysUser();
            queryUser.setParentUserId(currentUserId);
            List<SysUser> subordinates = userMapper.selectUserList(queryUser);
            for (SysUser subordinate : subordinates) {
                userIds.add(subordinate.getUserId());
            }
            
            // 使用短信记录的params来传递用户ID列表
            smsRecord.getParams().put("dataPermissionUserIds", userIds);
        } 
        else if (isSalesman) {
            // 业务员：只能查看自己的短信记录（userId = 当前用户ID）
            List<Long> userIds = new ArrayList<>();
            userIds.add(currentUserId);
            smsRecord.getParams().put("dataPermissionUserIds", userIds);
        }
        else {
            // 其他角色，只能看到自己的短信记录
            List<Long> userIds = new ArrayList<>();
            userIds.add(currentUserId);
            smsRecord.getParams().put("dataPermissionUserIds", userIds);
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
        boolean isSalesman = roles.stream().anyMatch(role -> role.getRoleId() == 2L);

        if (isCompanyManager) {
            // 公司管理员：查看所属公司下的统计数据
            if (ministerUserId != null) {
                // 筛选了部长，查看该部长和其下属
                params = getMinisterAndSubordinatesIds(params, ministerUserId);
            } else if (salesmanUserId != null) {
                // 筛选了业务员，查看该业务员
                List<Long> userIds = new ArrayList<>();
                userIds.add(salesmanUserId);
                params.put("dataPermissionUserIds", userIds);
            } else {
                // 没有筛选，查看整个公司
                params.put("dataPermissionGroupUserId", currentUserId);
            }
        } 
        else if (isMinister) {
            // 部长：查看自己和下属业务员的统计数据
            if (salesmanUserId != null) {
                // 筛选了业务员，验证该业务员是否是自己的下属
                SysUser salesmanUser = userMapper.selectUserById(salesmanUserId);
                if (salesmanUser != null && currentUserId.equals(salesmanUser.getParentUserId())) {
                    // 是自己的下属，允许查看
                    List<Long> userIds = new ArrayList<>();
                    userIds.add(salesmanUserId);
                    params.put("dataPermissionUserIds", userIds);
                } else {
                    // 不是自己的下属，只能看到自己和自己的下属
                    params = getMinisterAndSubordinatesIds(params, currentUserId);
                }
            } else {
                // 没有筛选，查看自己和所有下属
                params = getMinisterAndSubordinatesIds(params, currentUserId);
            }
        } 
        else if (isSalesman) {
            // 业务员：只能查看自己的统计数据，忽略所有筛选条件
            List<Long> userIds = new ArrayList<>();
            userIds.add(currentUserId);
            params.put("dataPermissionUserIds", userIds);
        }
        else {
            // 其他角色，只能看到自己的统计数据
            List<Long> userIds = new ArrayList<>();
            userIds.add(currentUserId);
            params.put("dataPermissionUserIds", userIds);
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
}
