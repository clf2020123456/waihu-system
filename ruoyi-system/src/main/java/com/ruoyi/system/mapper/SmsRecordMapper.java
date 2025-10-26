package com.ruoyi.system.mapper;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.SmsRecord;
import com.ruoyi.system.domain.vo.SmsStatisticsVO;
import com.ruoyi.system.domain.vo.UserSmsStatisticsVO;

/**
 * 短信记录Mapper接口
 * 
 * @author ruoyi
 * @date 2025-09-30
 */
public interface SmsRecordMapper 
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
     * 删除短信记录
     * 
     * @param id 短信记录主键
     * @return 结果
     */
    public int deleteSmsRecordById(Long id);

    /**
     * 批量删除短信记录
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSmsRecordByIds(Long[] ids);

    /**
     * 查询短信统计数据
     * 
     * @param params 查询参数
     * @return 统计数据
     */
    public SmsStatisticsVO selectSmsStatistics(Map<String, Object> params);

    /**
     * 查询公司聚合统计（某子管理员下的各个公司的总统计）
     * 
     * @param params 查询参数（subAdminUserId, startTime, endTime等）
     * @return 公司聚合统计列表
     */
    public List<UserSmsStatisticsVO> selectCompanyAggregateStatistics(Map<String, Object> params);

    /**
     * 查询部门聚合统计（某公司下的各个部门的总统计，包括直属业务员）
     * 
     * @param params 查询参数（companyUserId, startTime, endTime等）
     * @return 部门聚合统计列表
     */
    public List<UserSmsStatisticsVO> selectDepartmentAggregateStatistics(Map<String, Object> params);

    /**
     * 查询个人统计（某部门下的各个业务员）
     * 
     * @param params 查询参数（parentUserId或companyUserId或userIds, startTime, endTime等）
     * @return 业务员个人统计列表
     */
    public List<UserSmsStatisticsVO> selectPersonStatistics(Map<String, Object> params);
}
