package com.ruoyi.system.mapper;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.CallRecord;
import com.ruoyi.system.domain.vo.CallStatisticsVO;

/**
 * 通话记录Mapper接口
 * 
 * @author ruoyi
 * @date 2025-09-30
 */
public interface CallRecordMapper 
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
     * 删除通话记录
     * 
     * @param id 通话记录主键
     * @return 结果
     */
    public int deleteCallRecordById(Long id);

    /**
     * 批量删除通话记录
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCallRecordByIds(Long[] ids);

    /**
     * 查询通话统计数据
     * 
     * @param params 查询参数（userId, startTime, endTime等）
     * @return 统计数据
     */
    public CallStatisticsVO selectCallStatistics(Map<String, Object> params);
}
