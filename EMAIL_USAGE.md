# 邮件功能使用说明

## 概述
已成功为 InfiniteTaskLeveling 应用添加了完整的邮件功能，支持从后端使用您的 Outlook 账户（zhuyitian2004@outlook.com）发送邮件，并包含自动任务提醒功能。

## 新功能：自动任务提醒 🕐
- **自动调度**: 每天凌晨 12:01 AM (00:01) 自动运行
- **提醒条件**: 检查明天到期的任务
- **发送对象**: 只向有分配用户且用户有有效邮箱的任务发送提醒
- **任务状态**: 排除已完成 (DONE) 或已取消 (CANCELED) 的任务

## 配置信息
- **SMTP 服务器**: smtp-mail.outlook.com
- **端口**: 587 (STARTTLS)
- **发送账户**: zhuyitian2004@outlook.com
- **认证**: 已启用
- **调度功能**: ✅ 已启用

## 可用的 API 端点

### 邮件服务端点

#### 1. 测试端点
```
GET /api/email/test
```
用于检查邮件服务是否正常运行。

#### 2. 发送通用邮件
```
POST /api/email/send
Content-Type: application/json

{
  "to": "recipient@example.com",
  "subject": "邮件主题",
  "body": "邮件内容",
  "isHtml": false
}
```

#### 3. 发送任务通知
```
POST /api/email/task-notification?to=user@example.com&taskTitle=任务标题&message=通知内容
```

#### 4. 发送任务完成通知
```
POST /api/email/task-completion?to=user@example.com&taskTitle=任务标题&expGained=100
```

### 任务提醒服务端点

#### 1. 健康检查
```
GET /api/task-reminders/health
```
检查任务提醒服务状态。

#### 2. 手动触发提醒检查
```
GET /api/task-reminders/trigger
```
手动触发每日提醒检查（用于测试）。

#### 3. 发送特定任务提醒
```
POST /api/task-reminders/send/{taskId}
```
为指定任务 ID 发送提醒邮件。

#### 4. 服务信息
```
GET /api/task-reminders/info
```
获取任务提醒服务的详细信息。

## 使用示例

### 测试邮件服务
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/email/test" -Method GET
```

### 测试任务提醒服务
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/task-reminders/health" -Method GET
```

### 手动触发任务提醒
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/task-reminders/trigger" -Method GET
```

### 发送特定任务提醒
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/task-reminders/send/1" -Method POST
```

### 发送通用邮件
```powershell
$emailData = @{
    to = "recipient@example.com"
    subject = "测试邮件"
    body = "这是一封测试邮件"
    isHtml = $false
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/email/send" -Method POST -Body $emailData -ContentType "application/json"
```

### 发送任务通知
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/email/task-notification?to=user@example.com&taskTitle=新任务&message=您有一个新任务需要处理" -Method POST
```

### 发送任务完成通知
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/email/task-completion?to=user@example.com&taskTitle=完成的任务&expGained=50" -Method POST
```

## 任务提醒邮件格式

自动发送的任务提醒邮件包含以下信息：
- 个性化问候语（使用用户名）
- 任务标题和描述
- 到期日期和时间
- 任务优先级
- 任务难度等级
- 经验值奖励
- 访问应用的链接

示例邮件内容：
```
Hello testuser,

This is a friendly reminder that you have a task due tomorrow:

Task: Complete project documentation
Description: Write comprehensive documentation for the project
Due: 2025-10-27 at 09:00:00
Priority: HIGH
Difficulty: 7/10
Reward: 100 EXP

Please make sure to complete this task on time.

You can view and manage your tasks at: http://localhost:5173

Best regards,
Infinite Task Leveling Team
```

## 重要提醒

⚠️ **在实际使用前需要配置密码**：
1. 打开 `backend/src/main/resources/application.properties`
2. 将 `${OUTLOOK_PASSWORD:your-app-password-here}` 替换为您的 Outlook 应用密码
3. 或者设置环境变量 `OUTLOOK_PASSWORD`

### 获取 Outlook 应用密码的步骤：
1. 登录您的 Microsoft 账户
2. 转到安全设置
3. 启用双重身份验证（如果尚未启用）
4. 生成应用密码用于邮件发送

## 服务器状态
- **后端服务器**: http://localhost:8080 ✅ 运行中
- **前端服务器**: http://localhost:5173 ✅ 运行中
- **邮件服务**: ✅ 已配置并可用
- **任务提醒服务**: ✅ 已配置并每日自动运行

## 支持的功能
- 发送纯文本邮件
- 发送 HTML 格式邮件
- 任务通知邮件
- 任务完成通知邮件
- **自动任务提醒** 🆕
- **每日定时检查** 🆕
- **智能过滤** (只提醒未完成的已分配任务) 🆕
- 完整的错误处理
- CORS 支持

## 自动任务提醒工作原理

1. **定时调度**: 每天凌晨 00:01 自动运行
2. **任务筛选**: 查找明天到期的任务
3. **用户验证**: 检查任务是否有分配用户
4. **邮箱验证**: 确认用户有有效的邮箱地址
5. **状态过滤**: 排除已完成或已取消的任务
6. **发送邮件**: 发送个性化的提醒邮件
7. **日志记录**: 记录发送状态和错误信息

## 注意事项
- 邮件发送需要网络连接
- 确保收件人邮箱地址有效
- 检查垃圾邮件文件夹
- 邮件服务已集成到现有的任务管理系统中
- 任务提醒只发送给有分配用户的任务
- 提醒邮件会在任务到期前一天的凌晨发送
- 如果任务没有指定具体时间，默认在 00:01 发送提醒