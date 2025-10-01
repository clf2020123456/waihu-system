package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.TaskMapper;
import com.ruoyi.system.domain.Task;
import com.ruoyi.system.domain.TaskCustomerRelation;
import com.ruoyi.system.service.ITaskService;
import com.ruoyi.system.service.ITaskCustomerRelationService;

/**
 * 任务Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-30
 */
@Service
public class TaskServiceImpl implements ITaskService
{
    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private ITaskCustomerRelationService taskCustomerRelationService;

    /**
     * 查询任务
     *
     * @param id 任务主键
     * @return 任务
     */
    @Override
    public Task selectTaskById(Long id)
    {
        return taskMapper.selectTaskById(id);
    }

    /**
     * 查询任务列表
     *
     * @param task 任务
     * @return 任务
     */
    @Override
    public List<Task> selectTaskList(Task task)
    {
        return taskMapper.selectTaskList(task);
    }

    /**
     * 新增任务
     *
     * @param task 任务
     * @return 结果
     */
    @Override
    public int insertTask(Task task)
    {
        task.setCreateTime(DateUtils.getNowDate());
        task.setTaskStatus("1");
        // 插入任务
        int result = taskMapper.insertTask(task);

        // 如果有客户ID列表和任务类型，则创建任务客户关联
        if (result > 0 && task.getCustomerIds() != null && !task.getCustomerIds().isEmpty() && task.getType() != null) {
            for (Long customerId : task.getCustomerIds()) {
                TaskCustomerRelation relation = new TaskCustomerRelation();
                relation.setTaskId(task.getId());
                relation.setCustomerId(customerId);
                relation.setType(task.getType());
                relation.setStatus("0"); // 设置初始状态为0
                taskCustomerRelationService.insertTaskCustomerRelation(relation);
            }
        }

        return result;
    }

    /**
     * 修改任务
     *
     * @param task 任务
     * @return 结果
     */
    @Override
    public int updateTask(Task task)
    {
        return taskMapper.updateTask(task);
    }

    /**
     * 批量删除任务
     *
     * @param ids 需要删除的任务主键
     * @return 结果
     */
    @Override
    public int deleteTaskByIds(Long[] ids)
    {
        return taskMapper.deleteTaskByIds(ids);
    }

    /**
     * 删除任务信息
     *
     * @param id 任务主键
     * @return 结果
     */
    @Override
    public int deleteTaskById(Long id)
    {
        return taskMapper.deleteTaskById(id);
    }
}
