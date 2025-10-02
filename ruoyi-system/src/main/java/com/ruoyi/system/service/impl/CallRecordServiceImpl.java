package com.ruoyi.system.service.impl;

import java.util.List;
import java.util.Map;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.CallRecordMapper;
import com.ruoyi.system.domain.CallRecord;
import com.ruoyi.system.domain.vo.CallStatisticsVO;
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
}
