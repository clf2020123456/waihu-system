# 版本更新重复提示问题修复说明

## 问题描述

使用 WGT 热更新后，每次重新打开应用仍会提示版本更新。原因如下：

1. **WGT 热更新不改变版本号**：WGT 只更新代码和资源，APK 的 versionCode 保持不变
2. **原方案使用 localStorage**：在开发环境下每次编译运行都会清空 storage，导致记录丢失
3. **后端返回格式不一致**：当已是最新版本时，后端返回没有 `data` 字段，前端判断出错

## 解决方案

### 1. 数据库记录方案（推荐）

将用户安装的版本记录到数据库，按用户维度管理，更可靠且支持多用户场景。

#### 后端实现

##### 1.1 数据库表

```sql
-- 用户更新历史表
CREATE TABLE `app_update_history` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `user_name` varchar(30) DEFAULT NULL COMMENT '用户账号',
  `version_code` int(11) NOT NULL COMMENT '已安装的版本号',
  `version_name` varchar(20) DEFAULT NULL COMMENT '已安装的版本名称',
  `platform` varchar(20) DEFAULT NULL COMMENT '平台：Android/iOS',
  `update_type` varchar(20) DEFAULT NULL COMMENT '更新类型：wgt-热更新，full-整包更新',
  `install_time` datetime NOT NULL COMMENT '安装时间',
  `device_info` varchar(500) DEFAULT NULL COMMENT '设备信息（可选）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_user_version` (`user_id`, `version_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户更新历史表';
```

执行SQL：
```bash
cd D:\project\waihu\waihu-system
mysql -u root -p < sql/app_update_history.sql
```

##### 1.2 后端代码

已创建以下文件：

- **Domain**: `ruoyi-system/src/main/java/com/ruoyi/system/domain/AppUpdateHistory.java`
- **Mapper**: `ruoyi-system/src/main/java/com/ruoyi/system/mapper/AppUpdateHistoryMapper.java`
- **Mapper XML**: `ruoyi-system/src/main/resources/mapper/system/AppUpdateHistoryMapper.xml`
- **Service**: `ruoyi-system/src/main/java/com/ruoyi/system/service/IAppUpdateHistoryService.java`
- **ServiceImpl**: `ruoyi-system/src/main/java/com/ruoyi/system/service/impl/AppUpdateHistoryServiceImpl.java`
- **Controller**: `ruoyi-system/src/main/java/com/ruoyi/system/controller/AppUpdateHistoryController.java`

##### 1.3 API接口

**查询当前用户最新安装的版本：**
```
GET /app/updateHistory/latest
```

**记录用户安装版本：**
```
POST /app/updateHistory/record
{
  "versionCode": 102,
  "versionName": "1.0.2",
  "platform": "Android",
  "updateType": "wgt",
  "deviceInfo": "Android 13"
}
```

#### 前端实现

##### 1.4 前端API

创建文件：`waihu-app/api/updateHistory.js`

```javascript
import { get, post } from '@/utils/request.js'

// 查询当前用户最新安装的版本
export function getLatestVersion() {
	return get('/app/updateHistory/latest', {}, { showLoading: false })
}

// 记录用户安装版本
export function recordInstall(data) {
	return post('/app/updateHistory/record', data, { showLoading: false })
}
```

##### 1.5 更新检查逻辑

修改 `waihu-app/utils/update.js`：

1. **检查更新时**：从数据库查询用户已安装的版本
2. **安装成功后**：记录版本到数据库

```javascript
// 检查时：查询数据库
getLatestVersion().then(historyRes => {
  if (historyRes.code === 200 && historyRes.data) {
    const installedVersionCode = historyRes.data.versionCode
    if (installedVersionCode === updateInfo.versionCode) {
      // 已安装，跳过提示
      return { needUpdate: false }
    }
  }
})

// 安装成功后：记录到数据库
recordInstall({
  versionCode: updateInfo.versionCode,
  versionName: updateInfo.versionName,
  platform: plus.os.name,
  updateType: 'wgt',
  deviceInfo: plus.os.name + ' ' + plus.os.version
})
```

### 2. 后端返回格式修复

修改后端接口判断逻辑，当已是最新版本时也返回 `data: null`：

```javascript
// 前端处理
if (res.code === 200 && !res.data) {
  // 已是最新版本
  return { needUpdate: false, message: '已是最新版本' }
}
```

## 使用说明

### 部署步骤

1. **执行数据库SQL**
   ```bash
   mysql -u root -p waihu < sql/app_update_history.sql
   ```

2. **重启后端服务**
   ```bash
   cd ruoyi-admin
   mvn spring-boot:run
   ```

3. **重新编译前端APP**
   ```bash
   # 在HBuilderX中重新运行或打包
   ```

### 测试流程

1. 用户A安装版本101
2. 后端发布版本102（WGT热更新）
3. 用户A打开APP，提示更新
4. 用户A安装版本102（记录到数据库：user_id=A, version_code=102）
5. 用户A重启APP，不再提示更新（从数据库查到已安装102）
6. 用户B打开APP，仍会提示更新（数据库中没有用户B的记录）

### 优势

- ✅ **按用户维度管理**：每个用户的安装记录独立
- ✅ **数据持久化**：不会因为清除缓存丢失
- ✅ **可追溯**：可查询用户的更新历史
- ✅ **支持统计**：可统计各版本的安装情况
- ✅ **开发环境友好**：不受HBuilderX调试基座清空storage影响

## 注意事项

1. **WGT热更新的特性**：
   - WGT只更新代码和资源
   - 不改变APK的versionCode
   - 适合小版本迭代

2. **整包更新的特性**：
   - 更新整个APK
   - 会改变versionCode
   - 适合大版本升级

3. **版本号管理**：
   - manifest.json中的versionCode是APK版本号
   - 数据库记录的是用户实际安装的版本号
   - 判断是否需要更新：服务器版本 > APK版本 && 服务器版本 != 已安装版本

## 相关文件

### SQL脚本
- `sql/app_update_history.sql` - 用户更新历史表

### 后端文件
- `ruoyi-system/src/main/java/com/ruoyi/system/domain/AppUpdateHistory.java`
- `ruoyi-system/src/main/java/com/ruoyi/system/mapper/AppUpdateHistoryMapper.java`
- `ruoyi-system/src/main/resources/mapper/system/AppUpdateHistoryMapper.xml`
- `ruoyi-system/src/main/java/com/ruoyi/system/service/IAppUpdateHistoryService.java`
- `ruoyi-system/src/main/java/com/ruoyi/system/service/impl/AppUpdateHistoryServiceImpl.java`
- `ruoyi-system/src/main/java/com/ruoyi/system/controller/AppUpdateHistoryController.java`

### 前端文件
- `waihu-app/api/updateHistory.js` - 更新历史API
- `waihu-app/utils/update.js` - 更新工具（已修改）

## 更新日志

**2025-10-09**
- 创建用户更新历史表
- 实现后端API（查询最新版本、记录安装）
- 修改前端更新逻辑（改用数据库记录）
- 修复后端返回格式不一致问题

