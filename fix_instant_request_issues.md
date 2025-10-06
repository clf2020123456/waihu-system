# 一键请求功能问题修复方案

## 问题清单

### 1. 日期格式错误
**错误**:
```
JSON parse error: Cannot deserialize value of type `java.util.Date` from String "2025-10-06T12:04:55.259Z": expected format "yyyy-MM-dd HH:mm:ss"
```

**原因**: 前端发送ISO格式日期，后端期望 "yyyy-MM-dd HH:mm:ss" 格式

**修复**: 在 `pages/index/index.vue` 中处理一键请求时格式化日期

### 2. error_msg字段长度超限
**错误**:
```
Data truncation: Data too long for column 'error_msg' at row 1
```

**原因**: 错误消息太长

**修复**: 截断错误消息到合适长度（建议500字符）

### 3. Vue警告 - 属性未定义
**错误**:
```
[Vue warn]: Property "currentFilter" was accessed during render but is not defined on instance.
[Vue warn]: Property "filteredTaskList" was accessed during render but is not defined on instance.
```

**原因**: 使用了未在data中定义的属性

**修复**: 在data中添加这些属性的定义

### 4. task_id字段缺失
**错误**:
```
Field 'task_id' doesn't have a default value
```

**原因**: 一键请求保存通话/短信记录时没有提供task_id

**修复**: 
- 方案1: 在前端传null
- 方案2: 修改数据库设置task_id默认值或允许NULL

### 5. smsRecordApi.sendSms未定义
**错误**:
```
TypeError: smsRecordApi.sendSms is not a function
```

**原因**: API方法未正确定义

**修复**: 在 `api/smsRecord.js` 中添加 `sendSms` 方法

## 修复步骤

见下面的具体代码修改

