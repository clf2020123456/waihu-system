package com.ruoyi.system.service.impl;

import java.util.List;
import java.util.Date;
import java.util.Calendar;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.TodoItemMapper;
import com.ruoyi.system.mapper.CustomerFollowUpMapper;
import com.ruoyi.system.mapper.CustomerMapper;
import com.ruoyi.system.domain.TodoItem;
import com.ruoyi.system.domain.CustomerFollowUp;
import com.ruoyi.system.domain.Customer;
import com.ruoyi.system.service.ITodoItemService;
import com.ruoyi.common.utils.DateUtils;

/**
 * 待办事项Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-02
 */
@Service
public class TodoItemServiceImpl implements ITodoItemService 
{
    @Autowired
    private TodoItemMapper todoItemMapper;

    @Autowired
    private CustomerFollowUpMapper customerFollowUpMapper;

    @Autowired
    private CustomerMapper customerMapper;

    /**
     * 查询待办事项
     * 
     * @param id 待办事项主键
     * @return 待办事项
     */
    @Override
    public TodoItem selectTodoItemById(Long id)
    {
        return todoItemMapper.selectTodoItemById(id);
    }

    /**
     * 查询待办事项列表
     * 
     * @param todoItem 待办事项
     * @return 待办事项
     */
    @Override
    public List<TodoItem> selectTodoItemList(TodoItem todoItem)
    {
        return todoItemMapper.selectTodoItemList(todoItem);
    }

    /**
     * 新增待办事项
     * 
     * @param todoItem 待办事项
     * @return 结果
     */
    @Override
    public int insertTodoItem(TodoItem todoItem)
    {
        todoItem.setCreateTime(DateUtils.getNowDate());
        return todoItemMapper.insertTodoItem(todoItem);
    }

    /**
     * 修改待办事项
     * 
     * @param todoItem 待办事项
     * @return 结果
     */
    @Override
    public int updateTodoItem(TodoItem todoItem)
    {
        todoItem.setUpdateTime(DateUtils.getNowDate());
        return todoItemMapper.updateTodoItem(todoItem);
    }

    /**
     * 批量删除待办事项
     * 
     * @param ids 需要删除的待办事项主键
     * @return 结果
     */
    @Override
    public int deleteTodoItemByIds(Long[] ids)
    {
        return todoItemMapper.deleteTodoItemByIds(ids);
    }

    /**
     * 删除待办事项信息
     * 
     * @param id 待办事项主键
     * @return 结果
     */
    @Override
    public int deleteTodoItemById(Long id)
    {
        return todoItemMapper.deleteTodoItemById(id);
    }

    /**
     * 查询用户未读待办事项数量
     * 
     * @param userId 用户ID
     * @return 未读数量
     */
    @Override
    public int selectUnreadCountByUserId(Long userId)
    {
        return todoItemMapper.selectUnreadCountByUserId(userId);
    }

    /**
     * 标记待办事项为已读
     * 
     * @param id 待办事项ID
     * @return 结果
     */
    @Override
    public int markAsRead(Long id)
    {
        return todoItemMapper.markAsRead(id);
    }

    /**
     * 批量标记为已读
     * 
     * @param ids 待办事项ID数组
     * @return 结果
     */
    @Override
    public int batchMarkAsRead(Long[] ids)
    {
        return todoItemMapper.batchMarkAsRead(ids);
    }

    /**
     * 生成客户跟进提醒待办事项
     * 检查今天和明天需要联系的客户，为客户的创建人生成待办事项
     * 
     * @return 生成的待办事项数量
     */
    @Override
    public int generateFollowUpReminders()
    {
        int count = 0;
        
        // 获取今天的开始和结束时间
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date todayStart = calendar.getTime();
        
        // 获取明天的结束时间
        calendar.add(Calendar.DAY_OF_MONTH, 2);
        calendar.add(Calendar.SECOND, -1);
        Date tomorrowEnd = calendar.getTime();
        
        // 查询今天和明天需要联系的跟进记录
        CustomerFollowUp queryParam = new CustomerFollowUp();
        queryParam.getParams().put("beginNextContactTime", DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, todayStart));
        queryParam.getParams().put("endNextContactTime", DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, tomorrowEnd));
        
        List<CustomerFollowUp> followUpList = customerFollowUpMapper.selectCustomerFollowUpList(queryParam);
        
        for (CustomerFollowUp followUp : followUpList)
        {
            // 获取客户信息
            Customer customer = customerMapper.selectCustomerById(followUp.getCustomerId());
            if (customer == null || customer.getCreateBy() == null)
            {
                continue;
            }
            
            // 检查是否已经存在相同的待办事项（避免重复生成）
            TodoItem checkParam = new TodoItem();
            checkParam.setFollowUpId(followUp.getId());
            checkParam.setCustomerId(followUp.getCustomerId());
            List<TodoItem> existingTodos = todoItemMapper.selectTodoItemList(checkParam);
            
            if (existingTodos != null && !existingTodos.isEmpty())
            {
                // 已存在待办事项，跳过
                continue;
            }
            
            // 创建待办事项
            TodoItem todoItem = new TodoItem();
            todoItem.setCustomerId(customer.getId());
            todoItem.setFollowUpId(followUp.getId());
            todoItem.setUserId(Long.parseLong(customer.getCreateBy())); // 客户创建人
            todoItem.setTitle("客户跟进提醒：" + customer.getCustomerName());
            todoItem.setContent("客户【" + customer.getCustomerName() + "】需要在 " + 
                              DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, followUp.getNextContactTime()) + 
                              " 联系。跟进内容：" + followUp.getFollowContent());
            todoItem.setRemindTime(followUp.getNextContactTime());
            todoItem.setStatus("0"); // 未读
            todoItem.setType("1"); // 客户跟进提醒
            todoItem.setCreateTime(new Date());
            
            int result = todoItemMapper.insertTodoItem(todoItem);
            if (result > 0)
            {
                count++;
            }
        }
        
        return count;
    }
}

