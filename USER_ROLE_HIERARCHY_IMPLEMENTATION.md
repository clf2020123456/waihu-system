# 用户角色层级管理系统实现说明

## 概述

本次修改实现了一个完整的用户角色层级管理系统，支持以下角色：
- **超级管理员** (roleId=1)
- **子管理员** (roleId=103)
- **公司管理员** (roleId=102)
- **部长** (roleId=101)
- **业务员** (roleId=2)

## 一、数据库修改

### 新增字段

**文件**: `sql/add_sub_admin_to_user.sql`

```sql
ALTER TABLE sys_user ADD COLUMN sub_admin_user_id BIGINT(20) DEFAULT NULL COMMENT '所属子管理员用户ID';
CREATE INDEX idx_sub_admin_user_id ON sys_user(sub_admin_user_id);
```

执行此SQL脚本添加`sub_admin_user_id`字段到用户表。

## 二、角色权限和新增规则

| 角色 | 角色ID | 可新增的角色 | 说明 |
|------|--------|-------------|------|
| 超级管理员 | 1 | 子管理员(103)、公司管理员(102)、部长(101)、业务员(2) | 系统最高权限，新增用户时不显示超级管理员选项 |
| 子管理员 | 103 | 公司管理员(102)、部长(101)、业务员(2) | 管理自己创建的所有用户 |
| 公司管理员 | 102 | 部长(101)、业务员(2) | 管理自己公司下的用户 |
| 部长 | 101 | 业务员(2) | 只能新增业务员 |
| 业务员 | 2 | 无 | 不能新增用户 |

## 三、字段归属规则

### 1. 所属子管理员（subAdminUserId）

| 创建者角色 | 新增用户角色 | subAdminUserId 设置规则 |
|-----------|-------------|----------------------|
| 超级管理员 | 任何角色 | null |
| 子管理员 | 任何角色 | 当前子管理员ID |
| 公司管理员 | 部长/业务员 | 继承公司管理员的subAdminUserId |
| 部长 | 业务员 | 继承部长的subAdminUserId |

### 2. 所属公司管理员（companyUserId）

| 创建者角色 | 新增用户角色 | companyUserId 设置规则 |
|-----------|-------------|---------------------|
| 超级管理员 | 子管理员/公司管理员 | null |
| 超级管理员 | 部长 | 需要手动选择所属公司 |
| 超级管理员 | 业务员 | 需要手动选择所属公司 |
| 子管理员 | 公司管理员 | null |
| 子管理员 | 部长 | 需要手动选择所属公司 |
| 子管理员 | 业务员 | 需要手动选择所属公司 |
| 公司管理员 | 部长/业务员 | 当前公司管理员ID |
| 部长 | 业务员 | 继承部长的companyUserId |

### 3. 上级（parentUserId）

| 创建者角色 | 新增用户角色 | parentUserId 设置规则 |
|-----------|-------------|---------------------|
| 超级管理员 | 业务员 | 需要手动选择上级（部长） |
| 子管理员 | 业务员 | 需要手动选择上级（部长） |
| 公司管理员 | 业务员 | 需要手动选择上级（部长） |
| 部长 | 业务员 | 自动设为当前部长ID |

## 四、数据查看权限

| 角色 | 可查看的用户范围 |
|------|---------------|
| 超级管理员 | 所有用户 |
| 子管理员 | subAdminUserId = 自己ID 的所有用户 |
| 公司管理员 | companyUserId = 自己ID 的所有用户 |
| 部长 | companyUserId = 自己所属公司 的所有用户 |
| 业务员 | companyUserId = 自己所属公司 的所有用户 |

## 五、代码修改清单

### 1. 后端实体类
- **文件**: `ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysUser.java`
- **修改**: 添加 `subAdminUserId` 和 `subAdminUserName` 属性及其getter/setter方法

### 2. Mapper XML
- **文件**: `ruoyi-system/src/main/resources/mapper/system/SysUserMapper.xml`
- **修改**: 
  - 在resultMap中添加 `sub_admin_user_id` 和 `sub_admin_user_name` 映射
  - 在selectUserVo中添加字段和关联查询
  - 在selectUserList中添加字段
  - 在where条件中添加 `subAdminUserId` 过滤
  - 在insert和update语句中添加字段

### 3. Controller
- **文件**: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java`
- **修改内容**:

#### getInfo方法
根据当前用户角色返回可选角色列表：
- 超级管理员：返回子管理员、公司管理员、部长、业务员（过滤掉超级管理员）
- 子管理员：返回公司管理员、部长、业务员
- 公司管理员：返回部长、业务员
- 部长：返回业务员
- 业务员：返回空列表

#### add方法
完全重写新增用户逻辑，根据当前用户角色自动设置：
- `subAdminUserId`：子管理员及其下属用户自动设置
- `companyUserId`：公司管理员及其下属用户自动设置
- `parentUserId`：部长新增业务员时自动设为部长ID
- 保留人数限制检查

#### list方法
添加subAdminUserId过滤：
- 子管理员：只显示 `subAdminUserId = 当前用户ID` 的用户
- 保留原有的公司管理员、部长、业务员过滤逻辑

#### export方法
与list方法相同的过滤逻辑

### 4. 前端页面
- **文件**: `ruoyi-ui/src/views/system/user/index.vue`
- **修改内容**:

#### 表单显示优化
- 添加计算属性 `needShowCompanySelect`：控制是否显示"所属公司"选择
- 添加计算属性 `needShowParentSelect`：控制是否显示"上级"选择
- 简化 `handleRoleChange` 函数逻辑
- 简化 `handleAdd` 和 `handleUpdate` 函数

#### 表单验证
- 修改 `companyUserId` 验证规则：部长和业务员必填
- 修改 `parentUserId` 验证规则：业务员且已选择公司时必填

## 六、使用说明

### 1. 数据库迁移
在升级前，请先执行SQL脚本：
```bash
mysql -u用户名 -p密码 数据库名 < sql/add_sub_admin_to_user.sql
```

### 2. 系统重新编译
```bash
# 后端
mvn clean install

# 前端
cd ruoyi-ui
npm install
npm run build
```

### 3. 功能测试

#### 测试场景1：超级管理员创建子管理员
1. 使用超级管理员账号登录
2. 进入用户管理页面
3. 点击"新增"按钮
4. 选择角色"子管理员"
5. 填写其他信息并保存
6. 验证：新用户的 `subAdminUserId` 应为 null

#### 测试场景2：子管理员创建公司管理员
1. 使用子管理员账号登录
2. 进入用户管理页面
3. 点击"新增"按钮
4. 选择角色"公司管理员"
5. 填写其他信息并保存
6. 验证：新用户的 `subAdminUserId` 应为当前子管理员ID

#### 测试场景3：公司管理员创建部长
1. 使用公司管理员账号登录
2. 进入用户管理页面
3. 点击"新增"按钮
4. 选择角色"部长"
5. 填写其他信息并保存
6. 验证：
   - 新用户的 `subAdminUserId` 应继承自公司管理员
   - 新用户的 `companyUserId` 应为当前公司管理员ID

#### 测试场景4：部长创建业务员
1. 使用部长账号登录
2. 进入用户管理页面
3. 点击"新增"按钮
4. 选择角色"业务员"（应该是唯一可选项）
5. 填写其他信息并保存
6. 验证：
   - 新用户的 `subAdminUserId` 应继承自部长
   - 新用户的 `companyUserId` 应继承自部长
   - 新用户的 `parentUserId` 应为当前部长ID

#### 测试场景5：数据查看权限
1. 子管理员登录，应只能看到自己创建的用户及其下属
2. 公司管理员登录，应只能看到自己公司的用户
3. 部长登录，应只能看到同公司的用户

## 七、注意事项

1. **数据迁移**：现有用户的 `subAdminUserId` 字段默认为 null，需要根据实际业务需求手动更新
2. **权限控制**：业务员角色不再有"新增用户"权限
3. **角色选择**：新增用户时不会显示超级管理员选项，避免误操作
4. **人数限制**：公司管理员的人数限制继续生效
5. **数据隔离**：子管理员之间的数据完全隔离

## 八、后续优化建议

1. 添加数据迁移脚本，自动识别并设置现有用户的 `subAdminUserId`
2. 在用户列表页面添加"所属子管理员"和"所属公司"列的显示
3. 添加批量导入用户时的 `subAdminUserId` 自动设置逻辑
4. 考虑添加子管理员的用户数量限制功能
5. 添加角色转换功能的限制（防止降低权限后仍能查看高权限数据）

