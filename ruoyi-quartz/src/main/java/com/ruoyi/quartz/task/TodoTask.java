package com.ruoyi.quartz.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.system.service.ITodoItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 待办事项定时任务
 * 
 * @author ruoyi
 */
@Component("todoTask")
public class TodoTask
{
    private static final Logger log = LoggerFactory.getLogger(TodoTask.class);

    @Autowired
    private ITodoItemService todoItemService;

    /**
     * 生成客户跟进提醒待办事项
     * 每天凌晨1点执行，检查今天和明天需要联系的客户
     */
    public void generateFollowUpReminders()
    {
        log.info("开始生成客户跟进提醒待办事项...");
        try
        {
            int count = todoItemService.generateFollowUpReminders();
            log.info("成功生成 {} 条客户跟进提醒待办事项", count);
        }
        catch (Exception e)
        {
            log.error("生成客户跟进提醒待办事项失败", e);
        }
    }
}

