# InstantRequest 错误修复说明

## 问题描述

系统在处理一键拨号/短信请求时出现两个错误：

1. **数据库字段长度不足**：`error_msg` 字段为 `varchar(500)`，无法存储完整的错误堆栈信息
2. **日期格式不匹配**：前端发送的日期格式为 ISO 格式（`2025-10-06T12:05:04.339Z`），但后端期望的格式为 `yyyy-MM-dd HH:mm:ss`

## 修复方案

### 1. 数据库字段扩容

**文件**：`sql/fix_instant_request_error_msg.sql`

将 `error_msg` 字段从 `varchar(500)` 改为 `text` 类型，以支持存储更长的错误信息。

```sql
ALTER TABLE `instant_request` 
MODIFY COLUMN `error_msg` text DEFAULT NULL COMMENT '错误信息';
```

**执行步骤**：
```bash
# 连接到数据库并执行 SQL 脚本
mysql -u用户名 -p数据库名 < sql/fix_instant_request_error_msg.sql
```

### 2. 前端日期格式修复

**文件**：`waihu-app/pages/index/index.vue`

#### 修改内容：

1. **添加日期格式化函数**（第 292-302 行）：
```javascript
formatDateTime(date) {
    if (!date) return null;
    const d = new Date(date);
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    const hours = String(d.getHours()).padStart(2, '0');
    const minutes = String(d.getMinutes()).padStart(2, '0');
    const seconds = String(d.getSeconds()).padStart(2, '0');
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
}
```

2. **添加错误消息截断函数**（第 305-309 行）：
```javascript
truncateErrorMsg(errorMsg, maxLength = 2000) {
    if (!errorMsg) return '';
    if (errorMsg.length <= maxLength) return errorMsg;
    return errorMsg.substring(0, maxLength - 3) + '...';
}
```

3. **修改请求处理逻辑**（第 1916 行和 1937-1945 行）：
   - 使用 `formatDateTime()` 格式化 `executeTime`
   - 使用 `truncateErrorMsg()` 截断过长的错误信息

## 测试验证

修复后，请按以下步骤测试：

1. **执行数据库修复脚本**
2. **重新编译前端应用**
3. **测试一键拨号功能**：
   - 在后台管理系统中创建一键拨号请求
   - 在移动端 APP 中接收并处理请求
   - 验证成功和失败场景

4. **验证错误记录**：
   - 故意触发错误场景
   - 检查数据库中的 `error_msg` 字段是否正确存储了完整的错误信息

## 预期效果

- ✅ 日期格式正确，后端能够正确解析 `executeTime` 字段
- ✅ 错误信息能够完整存储到数据库，不再出现 "Data too long" 错误
- ✅ 系统能够正常处理一键拨号/短信请求

## 注意事项

1. 数据库修改脚本必须在生产环境执行前先在测试环境验证
2. 如果数据库中已有部分错误数据，修复后会自动支持新的数据格式
3. `truncateErrorMsg` 默认最大长度为 2000 字符，可根据实际需求调整

