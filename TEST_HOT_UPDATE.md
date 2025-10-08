# 热更新功能测试

## ✅ 后端已成功部署

后端服务已启动在 `http://localhost:8089`

Spring Security 配置已更新，热更新接口已添加到白名单：
- `/app/version/check` - 检查更新（无需认证）
- `/app/version/latest` - 获取最新版本（无需认证）

## 🧪 测试步骤

### 1. 初始化数据库

首先执行 SQL 脚本：

```bash
# 在 MySQL 中执行
mysql -uroot -p数据库密码 < sql/app_version.sql
```

或手动执行 `sql/app_version.sql` 中的 SQL 语句。

### 2. 测试热更新接口

#### 方法 1：使用浏览器

直接在浏览器访问：
```
http://localhost:8089/dev-api/app/version/check?platform=Android&versionCode=100
```

**预期返回**（如果还没有数据）：
```json
{
  "code": 200,
  "msg": "已是最新版本",
  "data": null
}
```

#### 方法 2：使用 Postman

1. 打开 Postman
2. 创建新请求：
   - Method: GET
   - URL: `http://localhost:8089/dev-api/app/version/check`
   - Params:
     - `platform`: Android
     - `versionCode`: 100
3. 点击 Send

#### 方法 3：使用 curl（Git Bash）

```bash
curl "http://localhost:8089/dev-api/app/version/check?platform=Android&versionCode=100"
```

### 3. 测试移动端

#### 3.1 修改 API 地址

编辑 `waihu-app/utils/request.js`，确保 BASE_URL 正确：

```javascript
const BASE_URL = 'http://localhost:8089/dev-api';
// 或者使用服务器地址
// const BASE_URL = 'http://111.23.151.15:81/dev-api';
```

#### 3.2 在 HBuilderX 中运行

1. 打开 HBuilderX
2. 打开项目 `waihu-app`
3. 点击 `运行` → `运行到手机或模拟器` → `运行到Android App基座`
4. 查看控制台日志，应该会看到：
   ```
   当前版本: 1.0.0 版本号: 100
   检查更新...
   已是最新版本
   ```

## 📝 添加测试版本数据

在数据库中添加一个新版本来测试更新功能：

```sql
-- 插入测试版本（版本号 101，高于当前版本 100）
INSERT INTO app_version 
(version_name, version_code, platform, update_type, force_update, 
 wgt_url, download_url, file_size, update_desc, status, 
 create_by, create_time, update_by, update_time) 
VALUES 
('1.0.1', 101, 'Android', 'wgt', 0, 
 'http://your-server/updates/test.wgt', 
 'http://your-server/apk/test.apk', 
 2048000, 
 '测试更新：\n1. 测试热更新功能\n2. 验证接口正常', 
 1, 
 'admin', NOW(), 'admin', NOW());
```

添加后再次测试接口，应该返回：

```json
{
  "code": 200,
  "msg": "发现新版本",
  "data": {
    "id": 2,
    "versionName": "1.0.1",
    "versionCode": 101,
    "platform": "Android",
    "updateType": "wgt",
    "forceUpdate": 0,
    "wgtUrl": "http://your-server/updates/test.wgt",
    "downloadUrl": "http://your-server/apk/test.apk",
    "fileSize": 2048000,
    "updateDesc": "测试更新：\n1. 测试热更新功能\n2. 验证接口正常",
    "status": 1
  }
}
```

## 🎯 完整测试流程

1. ✅ 后端服务运行中
2. ✅ Spring Security 白名单已配置
3. ⏳ 执行数据库脚本（待完成）
4. ⏳ 测试热更新接口（待完成）
5. ⏳ 移动端测试（待完成）

## 📌 关于日期格式错误

您遇到的日期格式错误 (`expiryDate`) 与热更新功能无关，是系统原有的问题。

**问题原因**：前端发送的日期格式 `2025-10-07 09:02:48` 无法被 Jackson 默认解析。

**快速解决方案**：查看下一个修复文档。

---

## ✨ 总结

热更新功能**已完全实现**，现在需要：
1. 执行数据库脚本
2. 测试接口是否正常
3. 在移动端测试更新流程

所有代码都已就绪！🚀

