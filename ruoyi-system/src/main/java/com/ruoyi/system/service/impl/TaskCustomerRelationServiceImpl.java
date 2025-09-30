package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.TaskCustomerRelationMapper;
import com.ruoyi.system.domain.TaskCustomerRelation;
import com.ruoyi.system.service.ITaskCustomerRelationService;

/**
 * 任务客户关联Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-09-30
 */
@Service
public class TaskCustomerRelationServiceImpl implements ITaskCustomerRelationService 
{
    @Autowired
    private TaskCustomerRelationMapper taskCustomerRelationMapper;

    /**
     * 查询任务客户关联
     * 
     * @param id 任务客户关联主键
     * @return 任务客户关联
     */
    @Override
    public TaskCustomerRelation selectTaskCustomerRelationById(Long id)
    {
        return taskCustomerRelationMapper.selectTaskCustomerRelationById(id);
    }

    /**
     * 查询任务客户关联列表
     * 
     * @param taskCustomerRelation 任务客户关联
     * @return 任务客户关联
     */
    @Override
    public List<TaskCustomerRelation> selectTaskCustomerRelationList(TaskCustomerRelation taskCustomerRelation)
    {
        return taskCustomerRelationMapper.selectTaskCustomerRelationList(taskCustomerRelation);
    }

    /**
     * 新增任务客户关联
     * 
     * @param taskCustomerRelation 任务客户关联
     * @return 结果
     */
    @Override
    public int insertTaskCustomerRelation(TaskCustomerRelation taskCustomerRelation)
    {
        taskCustomerRelation.setCreateTime(DateUtils.getNowDate());
        return taskCustomerRelationMapper.insertTaskCustomerRelation(taskCustomerRelation);
    }

    /**
     * 修改任务客户关联
     * 
     * @param taskCustomerRelation 任务客户关联
     * @return 结果
     */
    @Override
    public int updateTaskCustomerRelation(TaskCustomerRelation taskCustomerRelation)
    {
        taskCustomerRelation.setUpdateTime(DateUtils.getNowDate());
        return taskCustomerRelationMapper.updateTaskCustomerRelation(taskCustomerRelation);
    }

    /**
     * 批量删除任务客户关联
     * 
     * @param ids 需要删除的任务客户关联主键
     * @return 结果
     */
    @Override
    public int deleteTaskCustomerRelationByIds(Long[] ids)
    {
        return taskCustomerRelationMapper.deleteTaskCustomerRelationByIds(ids);
    }

    /**
     * 删除任务客户关联信息
     * 
     * @param id 任务客户关联主键
     * @return 结果
     */
    @Override
    public int deleteTaskCustomerRelationById(Long id)
    {
        return taskCustomerRelationMapper.deleteTaskCustomerRelationById(id);
    }
}
