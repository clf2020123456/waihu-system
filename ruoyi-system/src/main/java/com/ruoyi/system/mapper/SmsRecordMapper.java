package com.ruoyi.system.mapper;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.SmsRecord;
import com.ruoyi.system.domain.vo.SmsStatisticsVO;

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
}
