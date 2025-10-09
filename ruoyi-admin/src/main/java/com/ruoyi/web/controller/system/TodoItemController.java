package com.ruoyi.web.controller.system;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.TodoItem;
import com.ruoyi.system.service.ITodoItemService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;

/**
 * 待办事项Controller
 *
 * @author ruoyi
 * @date 2025-10-02
 */
@RestController
@RequestMapping("/system/todoItem")
public class TodoItemController extends BaseController
{
    @Autowired
    private ITodoItemService todoItemService;

    /**
     * 查询待办事项列表
     */
//    @PreAuthorize("@ss.hasPermi('system:todoItem:list')")
    @GetMapping("/list")
    public TableDataInfo list(TodoItem todoItem)
    {
        startPage();
        // 只查询当前登录用户的待办事项
        todoItem.setUserId(SecurityUtils.getUserId());
        List<TodoItem> list = todoItemService.selectTodoItemList(todoItem);
        return getDataTable(list);
    }

    /**
     * 导出待办事项列表
     */
//    @PreAuthorize("@ss.hasPermi('system:todoItem:export')")
    @Log(title = "待办事项", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TodoItem todoItem)
    {
        // 只导出当前登录用户的待办事项
        todoItem.setUserId(SecurityUtils.getUserId());
        List<TodoItem> list = todoItemService.selectTodoItemList(todoItem);
        ExcelUtil<TodoItem> util = new ExcelUtil<TodoItem>(TodoItem.class);
        util.exportExcel(response, list, "待办事项数据");
    }

    /**
     * 获取待办事项详细信息
     */
//    @PreAuthorize("@ss.hasPermi('system:todoItem:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(todoItemService.selectTodoItemById(id));
    }

    /**
     * 新增待办事项
     */
//    @PreAuthorize("@ss.hasPermi('system:todoItem:add')")
    @Log(title = "待办事项", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TodoItem todoItem)
    {
        todoItem.setUserId(SecurityUtils.getUserId());
        return toAjax(todoItemService.insertTodoItem(todoItem));
    }

    /**
     * 修改待办事项
     */
//    @PreAuthorize("@ss.hasPermi('system:todoItem:edit')")
    @Log(title = "待办事项", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TodoItem todoItem)
    {
        return toAjax(todoItemService.updateTodoItem(todoItem));
    }

    /**
     * 删除待办事项
     */
//    @PreAuthorize("@ss.hasPermi('system:todoItem:remove')")
    @Log(title = "待办事项", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(todoItemService.deleteTodoItemByIds(ids));
    }

    /**
     * 获取当前用户未读待办事项数量
     */
    @GetMapping("/unreadCount")
    public AjaxResult getUnreadCount()
    {
        Long userId = SecurityUtils.getUserId();
        int count = todoItemService.selectUnreadCountByUserId(userId);
        return success(count);
    }

    /**
     * 标记待办事项为已读
     */
    @Log(title = "待办事项", businessType = BusinessType.UPDATE)
    @PutMapping("/markAsRead/{id}")
    public AjaxResult markAsRead(@PathVariable Long id)
    {
        return toAjax(todoItemService.markAsRead(id));
    }

    /**
     * 批量标记为已读
     */
    @Log(title = "待办事项", businessType = BusinessType.UPDATE)
    @PutMapping("/batchMarkAsRead")
    public AjaxResult batchMarkAsRead(@RequestBody Long[] ids)
    {
        return toAjax(todoItemService.batchMarkAsRead(ids));
    }
}

