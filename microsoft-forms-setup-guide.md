# Microsoft Forms Email Request Form - Setup Guide

## 概述
这个指南将帮助您在 Microsoft Forms 中创建一个邮件请求表单，包含收件人、标题和正文三个字段。

## 创建步骤

### 1. 创建新表单
1. 访问 [Microsoft Forms](https://forms.microsoft.com)
2. 点击 "新建表单"
3. 输入表单标题：**Email Request Form**
4. 输入表单描述：**Submit an email request with recipient, subject, and message content**

### 2. 添加问题

#### 问题 1：Email Recipient (收件人)
- **问题类型**：文本
- **问题标题**：Email Recipient
- **副标题**：Enter the email address of the recipient
- **必填**：是
- **设置**：
  - 启用 "限制" → 选择 "电子邮件"
  - 占位符文本：example@company.com

#### 问题 2：Email Subject/Title (邮件标题)
- **问题类型**：文本
- **问题标题**：Email Subject/Title
- **副标题**：Enter the subject line for your email
- **必填**：是
- **设置**：
  - 字符限制：最多 255 个字符
  - 占位符文本：Enter email subject here...

#### 问题 3：Email Body/Message (邮件正文)
- **问题类型**：长答案
- **问题标题**：Email Body/Message
- **副标题**：Enter the main content of your email message
- **必填**：是
- **设置**：
  - 字符限制：最多 5000 个字符
  - 占位符文本：Type your email message here...

### 3. 表单设置
1. 点击表单右上角的 "设置" 按钮
2. 配置以下选项：
   - ✅ 要求登录
   - ❌ 允许匿名回复
   - ❌ 每人一个回复
   - ✅ 接受回复
   - ✅ 显示进度条

### 4. Power Automate 集成

#### 创建自动化流程
1. 在表单设置中，点击 "集成"
2. 选择 "Power Automate"
3. 创建新流程或选择现有流程

#### 流程配置
```
触发器：当提交新回复时
↓
获取回复详细信息
↓
发送电子邮件 (V2)
├── 收件人：从表单获取 "receiver" 字段
├── 主题：从表单获取 "title" 字段
└── 正文：从表单获取 "body" 字段
```

### 5. 测试表单
1. 点击 "预览" 按钮测试表单
2. 填写示例数据：
   - **Receiver**: test@company.com
   - **Title**: Test Email from Forms
   - **Body**: This is a test message from the Microsoft Forms integration.
3. 提交并验证 Power Automate 流程是否正常工作

## 表单字段验证

### Email Recipient 验证
- 格式：有效的电子邮件地址
- 示例：user@domain.com
- 错误消息：请输入有效的电子邮件地址

### Email Subject 验证
- 长度：1-255 个字符
- 不能为空
- 错误消息：主题不能为空且不得超过 255 个字符

### Email Body 验证
- 长度：1-5000 个字符
- 不能为空
- 支持多行文本
- 错误消息：邮件正文不能为空且不得超过 5000 个字符

## Power Automate 变量映射

| 表单字段 | Power Automate 变量 | 数据类型 | 用途 |
|---------|-------------------|---------|------|
| receiver | emailRecipient | string | 邮件收件人地址 |
| title | emailSubject | string | 邮件主题 |
| body | emailBody | string | 邮件正文内容 |

## 使用示例

### 示例 1：任务分配通知
- **Receiver**: john.doe@company.com
- **Title**: New Task Assigned: Build Company Website
- **Body**: Hello John, You have been assigned a new task: Build Company Website. Please check your task dashboard for details.

### 示例 2：系统欢迎消息
- **Receiver**: newuser@company.com
- **Title**: Welcome to Task Management System
- **Body**: Welcome! Your account has been successfully created. You can now start managing your tasks.

### 示例 3：任务完成通知
- **Receiver**: team@company.com
- **Title**: Task Completed: Server Infrastructure Upgrade
- **Body**: Great news! The task 'Server Infrastructure Upgrade' has been completed successfully. Well done team!

## 注意事项
1. 确保 Power Automate 流程中配置了正确的邮件服务连接器
2. 测试表单提交后检查邮件是否成功发送
3. 可以在 Power Automate 中添加额外的验证和处理逻辑
4. 建议设置错误处理和日志记录
5. 考虑添加邮件模板以保持格式一致性

## 故障排除
- 如果邮件未发送，检查 Power Automate 流程是否正常运行
- 验证邮件服务连接器配置是否正确
- 确保表单字段映射与 Power Automate 变量一致
- 检查收件人邮箱地址是否有效