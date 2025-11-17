# 数据库用户实例说明

## 概述
成功为 InfiniteTaskLeveling 应用添加了测试用户实例，包括用户、角色、团队和团队成员关系的完整数据初始化。

## 创建的数据

### 用户账户 (7个用户)

| 用户名 | 邮箱 | 密码 | 角色 | 说明 |
|--------|------|------|------|------|
| admin | admin@example.com | admin123 | ADMIN | 系统管理员 |
| moderator | moderator@example.com | mod123 | MODERATOR | 版主 |
| alice | alice@example.com | alice123 | USER | 普通用户 |
| bob | bob@example.com | bob123 | USER | 普通用户 |
| charlie | charlie@example.com | charlie123 | USER | 普通用户 |
| diana | diana@example.com | diana123 | USER | 普通用户 |
| eve | eve@example.com | eve123 | USER | 普通用户 |

### 团队 (4个团队)

| 团队名称 | 描述 | 可见性 | 创建者 | 状态 |
|----------|------|--------|--------|------|
| 开发团队 | 负责项目开发的核心团队 | PUBLIC | admin | ACTIVE |
| 测试团队 | 负责质量保证和测试工作 | PUBLIC | alice | ACTIVE |
| 设计团队 | 负责UI/UX设计和用户体验 | PRIVATE | bob | ACTIVE |
| 运营团队 | 负责项目运营和推广工作 | PUBLIC | admin | ACTIVE |

### 团队成员关系

#### 开发团队
- **admin** - OWNER (所有权限)
- **alice** - ADMIN (管理权限)
- **bob** - MEMBER (普通成员)
- **charlie** - MEMBER (普通成员)
- **eve** - INVITED (待接受邀请)

#### 测试团队
- **alice** - OWNER (所有权限)
- **moderator** - ADMIN (管理权限)
- **diana** - MEMBER (普通成员)
- **eve** - MEMBER (普通成员)

#### 设计团队
- **bob** - OWNER (所有权限)
- **diana** - ADMIN (管理权限)
- **eve** - MEMBER (普通成员)
- **charlie** - INVITED (待接受邀请)

#### 运营团队
- **admin** - OWNER (所有权限)
- **moderator** - ADMIN (管理权限)
- **charlie** - MEMBER (普通成员)

## 权限说明

### 团队角色权限
- **OWNER**: 完全控制权限 (邀请、管理团队、创建任务、分配任务、查看所有任务)
- **ADMIN**: 管理权限 (邀请、管理团队、创建任务、分配任务、查看所有任务)
- **MEMBER**: 基本权限 (创建任务、查看所有任务)
- **VIEWER**: 只读权限 (仅查看所有任务)

### 成员状态
- **ACTIVE**: 活跃成员
- **INVITED**: 已邀请待接受
- **SUSPENDED**: 暂停状态
- **INACTIVE**: 已离开或被移除

## 测试建议

1. **登录测试**: 使用不同角色的用户登录测试不同的权限级别
2. **团队功能**: 测试团队创建、加入、退出等功能
3. **权限验证**: 验证不同角色用户的操作权限
4. **前端集成**: 在用户个人资料页面查看团队信息显示

## 技术实现

- **DataInitializer**: Spring Boot CommandLineRunner，在应用启动时自动执行
- **密码加密**: 使用 BCrypt 加密存储用户密码
- **数据完整性**: 建立了完整的用户-角色-团队-成员关系
- **多样化测试**: 包含各种角色组合和状态，便于全面测试

## 数据库访问

应用启动后可通过以下方式访问数据库：
- **H2 Console**: http://localhost:8080/h2-console
- **JDBC URL**: jdbc:h2:mem:testdb
- **用户名**: SA
- **密码**: (空)

## 前端测试

现在可以在前端用户个人资料页面测试团队显示功能，使用上述任一用户账户登录查看其团队信息。