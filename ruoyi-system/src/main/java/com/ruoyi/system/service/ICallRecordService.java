package com.ruoyi.system.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.CallRecord;
import com.ruoyi.system.domain.vo.CallStatisticsVO;
import com.ruoyi.system.domain.vo.UserCallStatisticsVO;

/**
 * 通话记录Service接口
 * 
 * @author ruoyi
 * @date 2025-09-30
 */
public interface ICallRecordService 
{
    /**
     * 查询通话记录
     * 
     * @param id 通话记录主键
     * @return 通话记录
     */
    public CallRecord selectCallRecordById(Long id);

    /**
     * 查询通话记录列表
     * 
     * @param callRecord 通话记录
     * @return 通话记录集合
     */
    public List<CallRecord> selectCallRecordList(CallRecord callRecord);

    /**
     * 新增通话记录
     * 
     * @param callRecord 通话记录
     * @return 结果
     */
    public int insertCallRecord(CallRecord callRecord);

    /**
     * 修改通话记录
     * 
     * @param callRecord 通话记录
     * @return 结果
     */
    public int updateCallRecord(CallRecord callRecord);

    /**
     * 批量删除通话记录
     * 
     * @param ids 需要删除的通话记录主键集合
     * @return 结果
     */
    public int deleteCallRecordByIds(Long[] ids);

    /**
     * 删除通话记录信息
     * 
     * @param id 通话记录主键
     * @return 结果
     */
    public int deleteCallRecordById(Long id);

    /**
     * 查询通话统计数据
     * 
     * @param params 查询参数
     * @return 统计数据
     */
    public CallStatisticsVO selectCallStatistics(Map<String, Object> params);

    /**
     * 根据当前用户应用数据权限
     * 
     * @param callRecord 通话记录查询对象
     * @param currentUserId 当前用户ID
     * @return 应用权限后的通话记录查询对象
     */
    public CallRecord applyDataPermission(CallRecord callRecord, Long currentUserId);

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
    public Map<String, Object> applyStatisticsDataPermission(Map<String, Object> params, Long currentUserId, Long companyUserId, Long ministerUserId, Long salesmanUserId);

    /**
     * 获取部长和下属业务员的ID列表
     * 
     * @param params 参数Map
     * @param ministerUserId 部长用户ID
     * @return 包含用户ID列表的参数Map
     */
    public Map<String, Object> getMinisterAndSubordinatesIds(Map<String, Object> params, Long ministerUserId);

    /**
     * 查询用户通话统计列表
     * 
     * @param params 查询参数
     * @return 用户统计数据列表
     */
    public List<UserCallStatisticsVO> selectUserCallStatisticsList(Map<String, Object> params);

    /**
     * 查询用户通话统计列表（树形展示）
     * 
     * @param params 查询参数（支持parentUserId、subAdminUserId、companyUserId、ministerUserId、salesmanUserId、startTime、endTime等）
     * @return 用户统计数据列表（包含角色信息）
     */
    public List<UserCallStatisticsVO> selectUserCallStatisticsTree(Map<String, Object> params);

    /**
     * 查询公司聚合统计（某子管理员下的各个公司的总统计）
     * 
     * @param params 查询参数（subAdminUserId, startTime, endTime等）
     * @return 公司聚合统计列表
     */
    public List<UserCallStatisticsVO> selectCompanyAggregateStatistics(Map<String, Object> params);

    /**
     * 查询部门聚合统计（某公司下的各个部门的总统计，包括直属业务员）
     * 
     * @param params 查询参数（companyUserId, startTime, endTime等）
     * @return 部门聚合统计列表
     */
    public List<UserCallStatisticsVO> selectDepartmentAggregateStatistics(Map<String, Object> params);

    /**
     * 查询个人统计（某部门下的各个业务员）
     * 
     * @param params 查询参数（parentUserId或companyUserId, startTime, endTime等）
     * @return 业务员个人统计列表
     */
    public List<UserCallStatisticsVO> selectPersonStatistics(Map<String, Object> params);
}
