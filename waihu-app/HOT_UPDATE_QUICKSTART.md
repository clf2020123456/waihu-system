# waihu-app 热更新快速入门

## 一、5 分钟快速开始

### 步骤 1：初始化数据库

```bash
# 执行 SQL 脚本
mysql -uroot -p waihu_db < ../sql/app_version.sql
```

### 步骤 2：添加第一个版本记录

登录后台管理系统（若依后台），在数据库中手动添加或通过接口添加：

```sql
INSERT INTO app_version 
(version_name, version_code, platform, update_type, force_update, 
 wgt_url, download_url, file_size, update_desc, status, 
 create_by, create_time, update_by, update_time) 
VALUES 
('1.0.0', 100, 'Android', 'wgt', 0, 
 NULL, NULL, 0, '初始版本', 1, 
 'admin', NOW(), 'admin', NOW());
```

### 步骤 3：更新应用版本

修改 `manifest.json`：

```json
{
  "versionName": "1.0.1",  // 从 1.0.0 改为 1.0.1
  "versionCode": "101"     // 从 100 改为 101
}
```

### 步骤 4：打包 wgt

在 HBuilderX 中：
1. 右键项目 → `发行` → `原生App-制作应用wgt包`
2. 输入版本信息
3. 点击打包

生成的文件在：`unpackage/release/wgt/__UNI__A05709D.wgt`

### 步骤 5：上传 wgt 包

将 wgt 包上传到你的服务器：

```bash
# 假设上传到服务器
scp unpackage/release/wgt/__UNI__A05709D.wgt user@server:/var/www/updates/waihu-app-1.0.1.wgt
```

获取访问 URL：`https://your-domain.com/updates/waihu-app-1.0.1.wgt`

### 步骤 6：添加新版本记录

```sql
INSERT INTO app_version 
(version_name, version_code, platform, update_type, force_update, 
 wgt_url, download_url, file_size, update_desc, status, 
 create_by, create_time, update_by, update_time) 
VALUES 
('1.0.1', 101, 'Android', 'wgt', 0, 
 'https://your-domain.com/updates/waihu-app-1.0.1.wgt', 
 'https://your-domain.com/apk/waihu-app-1.0.1.apk', 
 2048000, 
 '1. 修复已知问题\n2. 优化用户体验', 
 1, 
 'admin', NOW(), 'admin', NOW());
```

### 步骤 7：测试更新

1. 在真机上安装旧版本（1.0.0）的 APP
2. 启动应用，等待 2 秒
3. 应该会弹出更新提示
4. 点击"立即更新"
5. 下载完成后应用会重启

**完成！** 🎉

## 二、常用命令

### 查看当前版本

```sql
SELECT * FROM app_version 
WHERE platform = 'Android' 
ORDER BY version_code DESC 
LIMIT 1;
```

### 禁用某个版本

```sql
UPDATE app_version 
SET status = 0 
WHERE id = 1;
```

### 强制更新

```sql
UPDATE app_version 
SET force_update = 1 
WHERE id = 2;
```

## 三、开发调试技巧

### 1. 修改检查更新 URL

如果需要在本地调试，修改 `utils/request.js` 的 `BASE_URL`：

```javascript
const BASE_URL = 'http://localhost:8080/dev-api';
```

### 2. 手动触发更新

在任何页面添加测试按钮：

```vue
<button @click="testUpdate">测试更新</button>

<script>
// #ifdef APP-PLUS
import { doUpdate } from '@/utils/update.js'
// #endif

export default {
  methods: {
    testUpdate() {
      // #ifdef APP-PLUS
      doUpdate(false)
      // #endif
    }
  }
}
</script>
```

### 3. 查看更新日志

在 Chrome DevTools 或 Safari 开发者工具中查看控制台输出：

```javascript
// 当前版本: 1.0.0 版本号: 100
// 检查更新...
// 发现新版本: 1.0.1 (101)
// 开始下载...
// 下载进度: 50%
// 下载完成
// 安装成功
```

### 4. 跳过更新检查（开发时）

在 `App.vue` 中临时注释掉：

```javascript
onLaunch: function() {
  // #ifdef APP-PLUS
  // setTimeout(() => {
  //   doUpdate(true)
  // }, 2000)
  // #endif
}
```

## 四、常见问题速查

| 问题 | 解决方案 |
|------|---------|
| 更新后不生效 | 确认版本号递增、清除缓存、重启应用 |
| 无法下载更新包 | 检查 URL、网络、CORS 配置 |
| 提示"已是最新版本" | 确认数据库版本号 > 当前版本号 |
| iOS 更新失败 | 检查证书、企业签名、描述文件 |
| 强制更新无法取消 | 设置 `force_update = 0` |

## 五、版本号规则

```
主版本.次版本.修订号 (内部版本号)

1.0.0 (100) - 首次发布
1.0.1 (101) - 小修复
1.1.0 (110) - 新功能
2.0.0 (200) - 大版本

规则：
- versionName: 语义化版本，给用户看
- versionCode: 整数，必须递增，用于比较
- versionCode 通常用主版本*100 + 次版本*10 + 修订号
```

## 六、生产环境检查清单

发布前确认：

- [ ] 版本号已更新且递增
- [ ] wgt 包已上传到服务器
- [ ] URL 可公开访问
- [ ] 服务器支持 HTTPS
- [ ] CORS 配置正确
- [ ] 数据库版本记录已添加
- [ ] 更新说明已填写
- [ ] 小范围测试通过
- [ ] 回滚方案已准备

## 七、推荐工作流

```
开发 → 测试 → 打包 → 上传 → 添加版本 → 灰度 → 全量发布

1. 开发完成功能
2. 本地测试验证
3. 更新版本号并打包
4. 上传 wgt 到测试服务器
5. 添加版本记录（status=0 禁用）
6. 小范围测试
7. 确认无问题后启用（status=1）
8. 监控更新情况
9. 发现问题立即回滚
```

## 八、紧急回滚

如果新版本有严重问题：

```sql
-- 1. 禁用新版本
UPDATE app_version SET status = 0 WHERE version_code = 101;

-- 2. 启用旧版本
UPDATE app_version SET status = 1 WHERE version_code = 100;

-- 3. 用户重启应用后会回到旧版本
```

## 需要帮助？

查看完整文档：[HOT_UPDATE_README.md](./HOT_UPDATE_README.md)

---

**祝你使用愉快！** 🚀

