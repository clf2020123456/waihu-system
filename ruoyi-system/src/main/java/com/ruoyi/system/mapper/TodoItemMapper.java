package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.TodoItem;

/**
 * 待办事项Mapper接口
 * 
 * @author ruoyi
 * @date 2025-10-02
 */
public interface TodoItemMapper 
{
    /**
     * 查询待办事项
     * 
     * @param id 待办事项主键
     * @return 待办事项
     */
    public TodoItem selectTodoItemById(Long id);

    /**
     * 查询待办事项列表
     * 
     * @param todoItem 待办事项
     * @return 待办事项集合
     */
    public List<TodoItem> selectTodoItemList(TodoItem todoItem);

    /**
     * 新增待办事项
     * 
     * @param todoItem 待办事项
     * @return 结果
     */
    public int insertTodoItem(TodoItem todoItem);

    /**
     * 修改待办事项
     * 
     * @param todoItem 待办事项
     * @return 结果
     */
    public int updateTodoItem(TodoItem todoItem);

    /**
     * 删除待办事项
     * 
     * @param id 待办事项主键
     * @return 结果
     */
    public int deleteTodoItemById(Long id);

    /**
     * 批量删除待办事项
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTodoItemByIds(Long[] ids);

    /**
     * 查询用户未读待办事项数量
     * 
     * @param userId 用户ID
     * @return 未读数量
     */
    public int selectUnreadCountByUserId(Long userId);

    /**
     * 标记待办事项为已读
     * 
     * @param id 待办事项ID
     * @return 结果
     */
    public int markAsRead(Long id);

    /**
     * 批量标记为已读
     * 
     * @param ids 待办事项ID数组
     * @return 结果
     */
    public int batchMarkAsRead(Long[] ids);
}

