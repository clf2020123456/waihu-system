# waihu-app 热更新功能使用说明

## 概述

本应用已集成完整的热更新功能，支持 **wgt 增量更新** 和 **整包更新** 两种方式。

## 更新方式对比

| 更新方式 | 适用场景 | 优点 | 缺点 |
|---------|---------|------|------|
| **wgt 热更新** | 页面、样式、JS 逻辑更新 | 包小、速度快、无需审核 | 不能更新原生功能 |
| **整包更新** | 原生功能、权限、配置变更 | 功能完整 | 包大、需重装、iOS需审核 |

## 一、准备工作

### 1.1 数据库初始化

执行 SQL 脚本创建版本管理表：

```bash
mysql -u用户名 -p密码 数据库名 < sql/app_version.sql
```

### 1.2 配置文件检查

确认 `manifest.json` 中的版本信息：

```json
{
  "versionName": "1.0.0",  // 版本名称，给用户看的
  "versionCode": "100"      // 版本号，用于比较，必须递增
}
```

**版本号规则：**
- `versionName`: 遵循语义化版本 (如 1.0.0, 1.0.1, 1.1.0)
- `versionCode`: 整数，每次发布必须递增 (如 100, 101, 102)

## 二、打包流程

### 2.1 wgt 热更新包打包

#### 方法1：HBuilderX 打包

1. 在 HBuilderX 中打开项目
2. 选择菜单：`发行` → `原生App-制作应用wgt包`
3. 输入版本号和版本名称
4. 点击打包，生成 `unpackage/release/wgt/__UNI__A05709D.wgt`

#### 方法2：命令行打包（推荐）

```bash
# 进入项目目录
cd waihu-app

# 打包 wgt（需要先安装 HBuilderX CLI）
cli publish --platform app-plus --type wgt
```

### 2.2 整包打包

#### Android APK 打包

1. 在 HBuilderX 中选择：`发行` → `原生App-云打包`
2. 选择 Android 平台
3. 填写证书信息
4. 点击打包，等待云端打包完成
5. 下载生成的 APK 文件

#### iOS IPA 打包

类似 Android，选择 iOS 平台并使用苹果开发者证书打包。

## 三、版本发布

### 3.1 上传更新包

将打包好的文件上传到服务器：

```bash
# wgt 文件
/updates/waihu-app-1.0.1.wgt

# APK 文件
/apk/waihu-app-1.0.1.apk

# iOS 文件
/ipa/waihu-app-1.0.1.ipa
```

### 3.2 在后台管理系统添加版本

登录后台管理系统，进入 `应用版本管理` 菜单，添加新版本：

```
版本名称: 1.0.1
版本号: 101
平台: Android
更新类型: wgt（热更新）
是否强制更新: 否
wgt包地址: https://your-domain.com/updates/waihu-app-1.0.1.wgt
安装包地址: https://your-domain.com/apk/waihu-app-1.0.1.apk
文件大小: 2048000 (字节)
更新说明: 
  1. 修复已知问题
  2. 优化用户体验
  3. 新增xxx功能
状态: 启用
```

**重要参数说明：**

- **更新类型**：
  - `wgt`: 优先使用热更新，失败时使用整包更新
  - `full`: 强制使用整包更新

- **是否强制更新**：
  - `否(0)`: 用户可以取消更新
  - `是(1)`: 用户必须更新才能使用

### 3.3 发布多平台版本

为 Android 和 iOS 分别创建版本记录：

```sql
-- Android 版本
INSERT INTO app_version (version_name, version_code, platform, update_type, wgt_url, download_url, ...) 
VALUES ('1.0.1', 101, 'Android', 'wgt', 'wgt地址', 'apk地址', ...);

-- iOS 版本
INSERT INTO app_version (version_name, version_code, platform, update_type, wgt_url, download_url, ...) 
VALUES ('1.0.1', 101, 'iOS', 'wgt', 'wgt地址', 'ipa地址', ...);
```

## 四、更新触发方式

### 4.1 自动检查（已集成）

应用启动 2 秒后自动检查更新（静默模式，不打扰用户）。

代码位置：`waihu-app/App.vue`

```javascript
onLaunch: function() {
  setTimeout(() => {
    doUpdate(true) // 自动检查更新
  }, 2000)
}
```

### 4.2 手动检查

在 `我的` 页面添加"检查更新"按钮：

```vue
<template>
  <button @click="handleCheckUpdate">检查更新</button>
</template>

<script>
import { doUpdate } from '@/utils/update.js'

export default {
  methods: {
    handleCheckUpdate() {
      doUpdate(false) // false 表示非静默，会显示提示
    }
  }
}
</script>
```

## 五、开发调试

### 5.1 本地测试

```javascript
// 1. 修改 utils/update.js 中的接口地址为本地地址
// 2. 在真机上运行测试
// 3. 触发更新流程
```

### 5.2 查看日志

```javascript
// 打开控制台查看更新日志
// Android: chrome://inspect
// iOS: Safari 开发者工具
```

## 六、常见问题

### Q1: wgt 更新后不生效？

**A:** 
1. 检查版本号是否正确递增
2. 确认 wgt 包是否上传成功
3. 清除应用缓存后重试
4. 检查更新后是否重启了应用

### Q2: 更新失败？

**A:**
1. 检查网络连接
2. 检查更新包 URL 是否可访问
3. 检查服务器 CORS 配置
4. 查看控制台错误日志

### Q3: iOS 热更新不生效？

**A:**
iOS 对热更新有限制：
- 不能改变应用的主要功能
- 不能绕过应用审核
- 建议仅用于 bug 修复和小改动

### Q4: 如何回滚版本？

**A:**
在后台管理系统中：
1. 禁用当前版本（设置状态为 0）
2. 启用上一个版本
3. 用户重启应用时会检测到新版本

### Q5: 强制更新如何处理？

**A:**
设置 `force_update = 1`，用户将无法取消更新对话框，必须更新后才能使用应用。

## 七、最佳实践

### 7.1 版本号管理

```
1.0.0 (100) -> 初始版本
1.0.1 (101) -> 小修复
1.0.2 (102) -> 小修复
1.1.0 (110) -> 功能更新
2.0.0 (200) -> 大版本更新
```

### 7.2 更新策略

| 版本类型 | 更新方式 | 强制更新 |
|---------|---------|---------|
| Bug 修复 | wgt | 否 |
| 小功能更新 | wgt | 否 |
| 重要功能 | full | 建议是 |
| 安全修复 | full | 是 |

### 7.3 发布流程

```
1. 开发完成 → 测试验证
2. 更新 manifest.json 版本号
3. 打包 wgt/apk/ipa
4. 上传到服务器
5. 后台添加版本记录
6. 小范围灰度测试
7. 全量发布
```

## 八、API 接口

### 8.1 检查更新

```
GET /app/version/check
参数:
  - platform: Android 或 iOS
  - versionCode: 当前版本号

返回:
{
  "code": 200,
  "msg": "发现新版本",
  "data": {
    "versionName": "1.0.1",
    "versionCode": 101,
    "platform": "Android",
    "updateType": "wgt",
    "forceUpdate": 0,
    "wgtUrl": "https://...",
    "downloadUrl": "https://...",
    "fileSize": 2048000,
    "updateDesc": "更新说明"
  }
}
```

### 8.2 获取最新版本

```
GET /app/version/latest
参数:
  - platform: Android 或 iOS (可选，默认 Android)

返回:
{
  "code": 200,
  "data": { ... }
}
```

## 九、服务器配置

### 9.1 Nginx 配置

```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    # 更新包目录
    location /updates/ {
        alias /var/www/updates/;
        autoindex off;
    }
    
    location /apk/ {
        alias /var/www/apk/;
        autoindex off;
    }
    
    # 设置跨域
    add_header Access-Control-Allow-Origin *;
    add_header Access-Control-Allow-Methods 'GET, POST, OPTIONS';
}
```

### 9.2 CDN 加速（推荐）

将更新包上传到 OSS/COS 等对象存储服务，使用 CDN 加速下载。

## 十、安全建议

1. **启用 HTTPS**：保护更新包传输安全
2. **文件校验**：可添加 MD5/SHA256 校验
3. **签名验证**：防止更新包被篡改
4. **权限控制**：限制版本管理后台访问权限
5. **灰度发布**：新版本先小范围测试

## 联系与支持

如有问题，请联系技术支持或提交 Issue。

