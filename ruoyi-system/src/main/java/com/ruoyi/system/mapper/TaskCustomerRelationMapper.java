package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.TaskCustomerRelation;

/**
 * 任务客户关联Mapper接口
 * 
 * @author ruoyi
 * @date 2025-09-30
 */
public interface TaskCustomerRelationMapper 
{
    /**
     * 查询任务客户关联
     * 
     * @param id 任务客户关联主键
     * @return 任务客户关联
     */
    public TaskCustomerRelation selectTaskCustomerRelationById(Long id);

    /**
     * 查询任务客户关联列表
     * 
     * @param taskCustomerRelation 任务客户关联
     * @return 任务客户关联集合
     */
    public List<TaskCustomerRelation> selectTaskCustomerRelationList(TaskCustomerRelation taskCustomerRelation);

    /**
     * 新增任务客户关联
     * 
     * @param taskCustomerRelation 任务客户关联
     * @return 结果
     */
    public int insertTaskCustomerRelation(TaskCustomerRelation taskCustomerRelation);

    /**
     * 修改任务客户关联
     * 
     * @param taskCustomerRelation 任务客户关联
     * @return 结果
     */
    public int updateTaskCustomerRelation(TaskCustomerRelation taskCustomerRelation);

    /**
     * 删除任务客户关联
     * 
     * @param id 任务客户关联主键
     * @return 结果
     */
    public int deleteTaskCustomerRelationById(Long id);

    /**
     * 批量删除任务客户关联
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTaskCustomerRelationByIds(Long[] ids);
}
