# WGT 热更新问题修复说明

## 修复日期
2025年10月7日

## 问题概述

在 WGT 热更新过程中发现了以下几个关键问题：

### 1. 下载进度显示 NaN%
**问题描述：**
- 日志显示：`下载进度: NaN%`
- 原因：在下载开始时，`task.totalSize` 可能为 0 或 undefined，导致除零运算产生 NaN

**解决方案：**
- 添加了 `totalSize` 有效性检查
- 当 `totalSize` 有效时，正常显示百分比进度
- 当 `totalSize` 无效时，显示已下载的 MB 数

```javascript
// 修复前
const progress = parseInt(task.downloadedSize / task.totalSize * 100)

// 修复后
if (task.totalSize && task.totalSize > 0) {
    const progress = parseInt(task.downloadedSize / task.totalSize * 100)
    // ... 显示百分比
} else {
    const downloadedMB = (task.downloadedSize / 1024 / 1024).toFixed(2)
    // ... 显示已下载大小
}
```

### 2. 重复的"下载完成"日志
**问题描述：**
- 日志中出现多次 `下载完成` 消息
- 原因：下载状态监听器的 state 3（下载完成）会被触发多次

**解决方案：**
- 添加了 `downloadCompleted` 标志位
- 只在第一次触发时打印日志，避免重复输出

```javascript
let downloadCompleted = false

case 3: // 下载完成
    if (!downloadCompleted) {
        console.log('下载完成')
        downloadCompleted = true
    }
    break
```

### 3. 误报的"下载失败"错误
**问题描述：**
- 日志显示 `下载失败` 和 `更新失败: Error: 下载失败`
- 但实际上下载成功，状态码为 200，并且安装成功

**原因分析：**
- 下载状态监听器的 state 4（下载失败）被触发
- 该监听器调用了 `reject(new Error('下载失败'))`
- 但下载完成回调实际上返回 status 200（成功）
- 这造成了 Promise 被 reject，即使下载成功

**解决方案：**
- 移除了 state 4 中的 `reject()` 调用
- 将错误处理统一交给下载完成回调函数处理
- 避免 Promise 被多次 reject/resolve

```javascript
// 修复前
case 4: // 下载失败
    console.error('下载失败')
    uni.hideLoading()
    uni.showToast({ title: '下载失败', icon: 'none' })
    reject(new Error('下载失败')) // 这会造成误报
    break

// 修复后
case 4: // 下载失败
    // 不在这里处理失败，交给完成回调统一处理
    // 避免重复 reject 导致的问题
    if (!downloadCompletedFull) {
        console.error('下载状态异常')
        downloadCompletedFull = true
    }
    break
```

### 4. 频繁的进度更新
**问题描述：**
- 下载进度日志过于频繁，影响性能和日志可读性

**解决方案：**
- 添加了 `lastProgress` 变量记录上次进度
- 只在进度值变化时才更新 UI 和打印日志
- 减少不必要的 `uni.showLoading()` 调用

```javascript
let lastProgress = -1

case 2: // 下载中
    if (task.totalSize && task.totalSize > 0) {
        const progress = parseInt(task.downloadedSize / task.totalSize * 100)
        // 只有进度变化时才更新
        if (progress !== lastProgress) {
            console.log('下载进度:', progress + '%')
            lastProgress = progress
            // 更新 UI
        }
    }
    break
```

### 5. WGT 版本不匹配错误（-1205）
**问题描述：**
- 日志显示：`{"code":-1205,"message":"WGT安装包中manifest.json文件的version版本不匹配"}`
- 这是 uni-app 的版本校验机制

**原因：**
- 当前应用版本：1.0.0 (versionCode: 100)
- WGT 包目标版本：1.0.1 (versionCode: 101)
- WGT 包需要与基座版本匹配

**解决方案：**
1. 已在安装时使用 `force: true` 参数尝试跳过版本检查
2. 添加了详细的错误日志，包括：
   - 错误代码和消息
   - 下载文件路径
   - 更新包 URL
   - 目标版本信息
3. 针对 -1205 错误，提示用户尝试整包更新

**建议：**
- 如果 WGT 更新持续失败，使用整包更新（APK/IPA）
- 确保服务器上的 WGT 包是从正确的基座版本生成的
- 在发布 WGT 包前，确保 manifest.json 的版本号正确

## 修改的文件

### waihu-app/utils/update.js
- **函数 `updateWgt()`**: WGT 热更新
  - 修复了进度显示 NaN 的问题
  - 优化了状态监听器，避免误报错误
  - 添加了详细的错误日志
  - 改进了 -1205 错误的处理

- **函数 `updateFull()`**: 整包更新
  - 应用了与 WGT 更新相同的修复
  - 优化了下载进度显示
  - 增强了错误日志

## 测试建议

### 1. 测试 WGT 热更新
```
1. 启动应用
2. 触发更新检查
3. 观察日志输出：
   - 下载进度应显示正常百分比（0%-100%）
   - 不应出现 NaN
   - "下载完成" 只显示一次
   - 不应出现误报的"下载失败"
   - 安装成功后应自动重启
```

### 2. 测试整包更新
```
1. 将更新类型设置为 "full"
2. 触发更新检查
3. 验证安装包下载和安装流程
4. 观察日志是否清晰明了
```

### 3. 测试错误场景
```
1. 断网情况下触发更新
2. 错误的 WGT URL
3. 观察错误日志是否详细且准确
```

## 日志改进

新的日志输出更加清晰：

```
========== 开始 WGT 热更新 ==========
更新信息: {...}
wgt 下载地址: http://...
开始下载
下载进度: 25%
下载进度: 50%
下载进度: 75%
下载进度: 100%
下载完成
下载任务完成，状态码: 200
下载成功: _doc/update/__UNI__A05709D.wgt
========== WGT 安装成功 ==========
```

如果出现错误：
```
========== WGT 安装失败 ==========
错误代码: -1205
错误消息: WGT安装包中manifest.json文件的version版本不匹配
下载文件: _doc/update/__UNI__A05709D.wgt
更新包URL: http://...
目标版本: 1.0.1 ( 101 )
```

## 兼容性说明

- 所有修改都是向后兼容的
- 不会影响现有的更新流程
- 改进了用户体验和开发者调试体验

## 后续优化建议

1. **添加下载速度显示**
   - 计算实时下载速度（KB/s）
   - 估算剩余时间

2. **支持断点续传**
   - 使用 `plus.downloader` 的断点续传功能
   - 避免网络中断后重新下载

3. **添加更新缓存**
   - 检测是否已下载过相同版本
   - 避免重复下载

4. **改进版本管理**
   - 服务端记录每个版本的基座版本要求
   - 自动判断应使用 WGT 还是整包更新

## 相关文档

- [HOT_UPDATE_README.md](./HOT_UPDATE_README.md) - 热更新功能说明
- [HOT_UPDATE_QUICKSTART.md](./HOT_UPDATE_QUICKSTART.md) - 快速开始指南
- [HOT_UPDATE_IMPLEMENTATION_SUMMARY.md](../HOT_UPDATE_IMPLEMENTATION_SUMMARY.md) - 实现总结

## 技术支持

如遇到问题，请查看日志中的详细错误信息，并检查：
1. 网络连接是否正常
2. 服务器 WGT 文件是否可访问
3. WGT 包版本是否与基座版本匹配
4. manifest.json 配置是否正确

