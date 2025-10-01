# 打标签功能实现说明

## 功能概述
为电话任务添加了打标签功能，允许在每次通话结束后为客户打上标签，方便后续跟进和管理。

## 主要功能

### 1. 任务表添加打标签开关字段
- **字段名**: `enable_tagging`
- **类型**: `CHAR(1)`
- **默认值**: `'1'` (开启)
- **说明**: 控制该任务是否在通话结束后弹出打标签界面

### 2. 打标签开关控制
- 只有电话类型的任务才显示打标签开关
- 可以通过点击开关切换开启/关闭状态
- 开关状态实时保存到数据库

### 3. 通话结束后打标签流程
- 当任务的打标签开关开启时，通话结束后会弹出标签选择界面
- 用户可以从以下两类标签中选择：
  - **电话状态标签**: 从字典数据获取 (phone_status)
    - 未拨号
    - 已拨号
    - 已接听
    - 未接听
    - 拒接
    - 空号
  - **用户自定义标签**: 从用户自定义标签表获取

### 4. 标签选择界面功能
- 显示当前客户的姓名和电话
- 显示所有可选的标签
- 支持选择一个标签
- 可以跳过打标签，直接继续下一个号码
- 确认后更新客户的标签字段

## 数据库修改

### 执行SQL脚本
```sql
-- 文件位置: sql/add_tag_switch_to_task.sql
ALTER TABLE task ADD COLUMN enable_tagging CHAR(1) DEFAULT '1' COMMENT '是否打标签（0否 1是）';
UPDATE task SET enable_tagging = '1' WHERE enable_tagging IS NULL;
```

## 后端修改

### 1. Task实体类 (Task.java)
- 添加 `enableTagging` 字段及其 getter/setter 方法
- 更新 toString() 方法

### 2. TaskMapper.xml
- 在 resultMap 中添加 `enable_tagging` 字段映射
- 在 selectTaskVo 中添加该字段查询
- 在 insertTask 和 updateTask 中支持该字段

## 前端修改

### 1. 任务列表界面 (index.vue)

#### 数据定义
- `tagSelectorVisible`: 标签选择器是否可见
- `currentCustomer`: 当前正在打标签的客户
- `selectedTag`: 当前选择的标签
- `phoneStatusTags`: 电话状态标签列表
- `userDefinedTags`: 用户自定义标签列表
- `pendingCallNext`: 待执行的下一个拨号回调

#### 主要方法
- `loadPhoneStatusTags()`: 加载电话状态标签
- `loadUserDefinedTags()`: 加载用户自定义标签
- `showTagSelector()`: 显示标签选择器
- `selectTag()`: 选择标签
- `confirmTagSelection()`: 确认标签选择并更新客户
- `skipTagging()`: 跳过打标签
- `toggleTagging()`: 切换任务的打标签开关

#### UI组件
- 任务头部显示打标签开关（仅电话任务）
- 任务信息显示是否打标签（仅电话任务）
- 标签选择弹窗组件

### 2. 通话流程修改
- `makePhoneCallWithRecording()`: 添加 task 参数
- `startCallStatusMonitoring()`: 添加客户、任务ID、task参数
- 在通话结束时检查是否需要打标签
- 如果开启打标签，显示标签选择器
- 如果未开启，直接继续下一个号码

## API接口

### 获取标签数据
1. **电话状态标签**: `GET /system/dict/data/type/phone_status`
2. **用户自定义标签**: `GET /system/userDefinedTag/tagsByUser`

### 更新客户标签
- **接口**: `PUT /system/customer`
- **参数**: 
  ```json
  {
    "id": 客户ID,
    "tags": "标签名称"
  }
  ```

### 更新任务打标签开关
- **接口**: `PUT /system/task`
- **参数**:
  ```json
  {
    "id": 任务ID,
    "enableTagging": "1" // 或 "0"
  }
  ```

## 使用说明

1. **创建任务时**: 默认开启打标签功能

2. **执行任务前**: 可以通过任务列表中的开关控制是否打标签

3. **通话过程中**: 
   - 系统自动拨号
   - 监听通话状态
   - 通话结束后自动保存通话记录

4. **通话结束后**（如果开启了打标签）:
   - 弹出标签选择界面
   - 显示客户信息
   - 选择合适的标签
   - 点击"确定"保存并继续下一个号码
   - 或点击"跳过"直接继续

5. **如果关闭打标签**: 通话结束后直接继续下一个号码

## 注意事项

1. 打标签功能仅适用于电话类型的任务
2. 短信类型的任务不显示打标签相关功能
3. 标签选择是可选的，可以跳过
4. 每次只能选择一个标签
5. 标签会覆盖客户原有的标签（不是追加）

## 样式说明

- 打标签开关采用iOS风格的toggle开关
- 标签选择器采用底部弹窗设计
- 标签采用卡片式选择，选中后高亮显示
- 所有交互都有平滑的过渡动画

## 测试建议

1. 测试打标签开关的切换功能
2. 测试通话结束后标签选择流程
3. 测试跳过打标签功能
4. 测试标签更新是否正确保存
5. 测试关闭打标签后是否正常继续拨号
6. 测试短信任务是否不显示打标签功能

