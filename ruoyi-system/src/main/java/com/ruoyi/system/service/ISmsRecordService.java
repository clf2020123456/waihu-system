package com.ruoyi.system.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.SmsRecord;
import com.ruoyi.system.domain.vo.SmsStatisticsVO;
import com.ruoyi.system.domain.vo.UserSmsStatisticsVO;

/**
 * 短信记录Service接口
 * 
 * @author ruoyi
 * @date 2025-09-30
 */
public interface ISmsRecordService 
{
    /**
     * 查询短信记录
     * 
     * @param id 短信记录主键
     * @return 短信记录
     */
    public SmsRecord selectSmsRecordById(Long id);

    /**
     * 查询短信记录列表
     * 
     * @param smsRecord 短信记录
     * @return 短信记录集合
     */
    public List<SmsRecord> selectSmsRecordList(SmsRecord smsRecord);

    /**
     * 新增短信记录
     * 
     * @param smsRecord 短信记录
     * @return 结果
     */
    public int insertSmsRecord(SmsRecord smsRecord);

    /**
     * 修改短信记录
     * 
     * @param smsRecord 短信记录
     * @return 结果
     */
    public int updateSmsRecord(SmsRecord smsRecord);

    /**
     * 批量删除短信记录
     * 
     * @param ids 需要删除的短信记录主键集合
     * @return 结果
     */
    public int deleteSmsRecordByIds(Long[] ids);

    /**
     * 删除短信记录信息
     * 
     * @param id 短信记录主键
     * @return 结果
     */
    public int deleteSmsRecordById(Long id);

    /**
     * 根据当前用户应用数据权限
     * 
     * @param smsRecord 短信记录查询对象
     * @param currentUserId 当前用户ID
     * @return 应用权限后的短信记录查询对象
     */
    public SmsRecord applyDataPermission(SmsRecord smsRecord, Long currentUserId);

    /**
     * 查询短信统计数据
     * 
     * @param params 查询参数
     * @return 统计数据
     */
    public SmsStatisticsVO selectSmsStatistics(Map<String, Object> params);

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
     * 查询公司聚合统计
     * 
     * @param params 查询参数
     * @return 公司聚合统计列表
     */
    public List<UserSmsStatisticsVO> selectCompanyAggregateStatistics(Map<String, Object> params);

    /**
     * 查询部门聚合统计
     * 
     * @param params 查询参数
     * @return 部门聚合统计列表
     */
    public List<UserSmsStatisticsVO> selectDepartmentAggregateStatistics(Map<String, Object> params);

    /**
     * 查询个人统计
     * 
     * @param params 查询参数
     * @return 个人统计列表
     */
    public List<UserSmsStatisticsVO> selectPersonStatistics(Map<String, Object> params);
}
