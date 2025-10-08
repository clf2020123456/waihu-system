# 热更新功能部署指南

## 📦 部署清单

### ✅ 已完成的文件

#### 前端 - waihu-app
- ✅ `utils/update.js` - 热更新核心工具
- ✅ `api/version.js` - 版本 API 接口
- ✅ `App.vue` - 启动时自动检查更新
- ✅ `pages/profile/profile.vue` - 我的页面（含手动检查更新）

#### 后端 - ruoyi-system
- ✅ `domain/AppVersion.java` - 版本实体类
- ✅ `mapper/AppVersionMapper.java` - Mapper 接口
- ✅ `mapper/AppVersionMapper.xml` - MyBatis 映射
- ✅ `service/IAppVersionService.java` - Service 接口
- ✅ `service/impl/AppVersionServiceImpl.java` - Service 实现
- ✅ `controller/AppVersionController.java` - 控制器

#### 后端管理界面 - ruoyi-ui
- ✅ `api/app/version.js` - 版本管理 API
- ✅ `views/app/version/index.vue` - 版本管理页面

#### 数据库
- ✅ `sql/app_version.sql` - 版本管理表

#### 文档
- ✅ `waihu-app/HOT_UPDATE_README.md` - 完整使用文档
- ✅ `waihu-app/HOT_UPDATE_QUICKSTART.md` - 快速入门指南
- ✅ `HOT_UPDATE_IMPLEMENTATION_SUMMARY.md` - 实现总结
- ✅ `DEPLOY_GUIDE.md` - 部署指南（本文档）

---

## 🚀 部署步骤

### 第一步：部署后端

#### 1. 执行数据库脚本

```bash
cd d:/project/waihu/waihu-system
mysql -uroot -p waihu_db < sql/app_version.sql
```

验证表创建成功：
```sql
USE waihu_db;
SHOW TABLES LIKE 'app_version';
DESC app_version;
```

#### 2. 重新编译后端

```bash
cd ruoyi-admin
mvn clean package
```

#### 3. 重启后端服务

```bash
# Windows
.\ry.bat

# 或者直接运行 jar
java -jar ruoyi-admin/target/ruoyi-admin.jar
```

#### 4. 验证后端接口

访问：`http://localhost:8080/dev-api/app/version/check?platform=Android&versionCode=100`

期望返回：
```json
{
  "code": 200,
  "msg": "已是最新版本",
  "data": null
}
```

### 第二步：部署后台管理界面（可选）

#### 1. 添加菜单（在数据库中）

```sql
-- 添加应用版本管理菜单
INSERT INTO sys_menu VALUES (
  2100, 
  '应用版本', 
  0, 
  8, 
  'app/version', 
  '', 
  '', 
  1, 
  0, 
  'C', 
  '0', 
  '0', 
  'app:version:view', 
  '#', 
  'admin', 
  NOW(), 
  '', 
  NULL, 
  '应用版本管理菜单'
);

-- 添加按钮权限
INSERT INTO sys_menu VALUES (2101, '应用版本查询', 2100, 1, '', '', '', 1, 0, 'F', '0', '0', 'app:version:query', '#', 'admin', NOW(), '', NULL, '');
INSERT INTO sys_menu VALUES (2102, '应用版本新增', 2100, 2, '', '', '', 1, 0, 'F', '0', '0', 'app:version:add', '#', 'admin', NOW(), '', NULL, '');
INSERT INTO sys_menu VALUES (2103, '应用版本修改', 2100, 3, '', '', '', 1, 0, 'F', '0', '0', 'app:version:edit', '#', 'admin', NOW(), '', NULL, '');
INSERT INTO sys_menu VALUES (2104, '应用版本删除', 2100, 4, '', '', '', 1, 0, 'F', '0', '0', 'app:version:remove', '#', 'admin', NOW(), '', NULL, '');
INSERT INTO sys_menu VALUES (2105, '应用版本导出', 2100, 5, '', '', '', 1, 0, 'F', '0', '0', 'app:version:export', '#', 'admin', NOW(), '', NULL, '');
```

#### 2. 安装前端依赖（如果需要）

```bash
cd ruoyi-ui
npm install
```

#### 3. 启动前端

```bash
npm run dev
```

#### 4. 访问管理页面

访问：`http://localhost/app/version`

### 第三步：构建移动端应用

#### 1. 检查配置

确认 `waihu-app/manifest.json` 版本号：
```json
{
  "versionName": "1.0.0",
  "versionCode": "100"
}
```

#### 2. 在 HBuilderX 中打开项目

打开 `d:/project/waihu/waihu-system/waihu-app`

#### 3. 编译测试

点击 HBuilderX 菜单：`运行` → `运行到手机或模拟器` → `运行到Android App基座`

验证没有编译错误。

#### 4. 打包 APK（第一次）

1. 点击 `发行` → `原生App-云打包`
2. 选择 Android 平台
3. 填写证书信息
4. 点击打包

等待打包完成，下载 APK 文件。

---

## 🧪 测试流程

### 测试场景 1：首次安装（无更新）

1. 安装 1.0.0 版本的 APK
2. 启动应用
3. 等待 2 秒
4. **预期**：不显示任何提示（因为是最新版本）

### 测试场景 2：有新版本（wgt 热更新）

#### 准备新版本

1. 修改 `manifest.json`：
   ```json
   "versionName": "1.0.1",
   "versionCode": "101"
   ```

2. 在 HBuilderX 中打包 wgt：
   `发行` → `原生App-制作应用wgt包`

3. 上传 wgt 到服务器（或使用本地测试服务器）

4. 在数据库中添加新版本：
   ```sql
   INSERT INTO app_version 
   (version_name, version_code, platform, update_type, force_update, 
    wgt_url, download_url, file_size, update_desc, status, 
    create_by, create_time, update_by, update_time) 
   VALUES 
   ('1.0.1', 101, 'Android', 'wgt', 0, 
    'http://your-server/updates/waihu-app-1.0.1.wgt', 
    'http://your-server/apk/waihu-app-1.0.1.apk', 
    2048000, 
    '1. 修复已知问题\n2. 优化用户体验', 
    1, 
    'admin', NOW(), 'admin', NOW());
   ```

#### 执行测试

1. 启动 1.0.0 版本的应用
2. 等待 2 秒
3. **预期**：弹出更新对话框
4. 点击"立即更新"
5. **预期**：显示下载进度
6. **预期**：下载完成后提示重启
7. 应用自动重启
8. **预期**：版本变为 1.0.1

### 测试场景 3：手动检查更新

1. 进入"我的"页面
2. 点击"检查更新"按钮
3. **预期**：
   - 如果有新版本，显示更新对话框
   - 如果已是最新版本，提示"已是最新版本"

### 测试场景 4：强制更新

1. 在数据库中设置 `force_update = 1`
2. 启动旧版本应用
3. **预期**：更新对话框没有"取消"按钮
4. 用户必须更新才能继续使用

---

## 🐛 问题排查

### 问题 1：编译错误

```
Error: "default" is not exported by request.js
```

**解决**：✅ 已修复，使用命名导入 `import { request } from './request.js'`

### 问题 2：无法检查更新

**可能原因**：
- 后端服务未启动
- 数据库表未创建
- API 地址配置错误

**解决步骤**：
1. 确认后端服务运行中
2. 执行 `sql/app_version.sql`
3. 检查 `waihu-app/utils/request.js` 中的 `BASE_URL`

### 问题 3：下载失败

**可能原因**：
- wgt URL 不可访问
- 服务器 CORS 配置问题
- 网络连接问题

**解决步骤**：
1. 在浏览器中直接访问 wgtUrl，确认可下载
2. 检查服务器 CORS 配置
3. 检查手机网络连接

### 问题 4：更新后不生效

**可能原因**：
- 版本号未递增
- 应用未重启
- wgt 包有问题

**解决步骤**：
1. 确认新版本 versionCode > 旧版本
2. 手动重启应用
3. 清除应用数据重新安装

---

## 📋 验收清单

部署完成后，请逐项验证：

### 后端验证
- [ ] 数据库表 `app_version` 已创建
- [ ] 后端服务正常启动
- [ ] 接口 `/app/version/check` 可访问
- [ ] 接口 `/app/version/latest` 可访问

### 后台管理验证（可选）
- [ ] 菜单"应用版本"已添加
- [ ] 可以查看版本列表
- [ ] 可以添加新版本
- [ ] 可以编辑版本信息
- [ ] 可以启用/禁用版本

### 移动端验证
- [ ] 应用可正常编译
- [ ] 启动时自动检查更新（2秒后）
- [ ] "我的"页面有"检查更新"按钮
- [ ] 点击"检查更新"可手动检查
- [ ] 显示当前版本号

### 更新流程验证
- [ ] 发现新版本时显示更新对话框
- [ ] 可以选择"立即更新"或"暂不更新"
- [ ] 下载时显示进度
- [ ] 下载完成后自动安装
- [ ] 安装成功后应用重启
- [ ] 重启后版本号已更新

### 特殊功能验证
- [ ] 强制更新时不显示"取消"按钮
- [ ] wgt 热更新正常工作
- [ ] 整包更新正常工作（如果需要）
- [ ] 已是最新版本时提示正确

---

## 📞 技术支持

如有问题，请查阅：

1. **完整文档**：`waihu-app/HOT_UPDATE_README.md`
2. **快速入门**：`waihu-app/HOT_UPDATE_QUICKSTART.md`
3. **实现总结**：`HOT_UPDATE_IMPLEMENTATION_SUMMARY.md`

---

## 🎉 部署完成

恭喜！如果所有验收项都通过，说明热更新功能已成功部署！

**下一步**：
1. 在生产环境部署服务器
2. 上传第一个 wgt 包
3. 添加版本记录
4. 发布应用供用户使用

**祝你使用愉快！** 🚀

