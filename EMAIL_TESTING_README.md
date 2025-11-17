# Email Test Scripts README

This directory contains comprehensive test scripts for testing the email functionality of the InfiniteTaskLeveling application.

## 📁 Test Files

### 1. `test-email-functionality.ps1` (PowerShell)
Windows PowerShell script for testing email functionality.

**Usage:**
```powershell
# Basic usage (uses default URLs)
.\test-email-functionality.ps1

# Custom configuration
.\test-email-functionality.ps1 -BackendUrl "http://localhost:8080" -FrontendUrl "http://localhost:5173" -TestEmail "your-email@example.com"
```

### 2. `test-email-functionality.sh` (Bash)
Linux/macOS Bash script for testing email functionality.

**Usage:**
```bash
# Make executable
chmod +x test-email-functionality.sh

# Basic usage (uses default URLs)
./test-email-functionality.sh

# Custom configuration
./test-email-functionality.sh "http://localhost:8080" "http://localhost:5173" "your-email@example.com"
```

### 3. `email-test-interface.html` (HTML/JavaScript)
Interactive web-based test interface for email functionality.

**Usage:**
1. Open the file in any modern web browser
2. Configure server URLs and test email
3. Click test buttons to run individual or batch tests
4. View real-time results and summaries

## 🧪 What Gets Tested

### Backend Email Service Tests
- ✅ Email service health check (`/api/email/test`)
- ✅ Simple text email sending (`/api/email/send`)
- ✅ HTML email sending (`/api/email/send`)
- ✅ Task notification emails (`/api/email/task-notification`)
- ✅ Task completion emails (`/api/email/task-completion`)

### Frontend Tests
- ✅ Main application accessibility
- ✅ Email preferences page accessibility (`/profile/email-preferences`)

### Custom Email Tests (HTML Interface Only)
- ✅ Send custom emails with configurable content
- ✅ Toggle HTML/text format
- ✅ Real-time result feedback

## 📋 Prerequisites

### Backend Server
1. Start the Spring Boot backend:
   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```

2. Configure SMTP settings in `backend/src/main/resources/application.properties`:
   ```properties
   spring.mail.host=smtp-mail.outlook.com
   spring.mail.port=587
   spring.mail.username=your-email@outlook.com
   spring.mail.password=your-app-password
   spring.mail.properties.mail.smtp.auth=true
   spring.mail.properties.mail.smtp.starttls.enable=true
   ```

### Frontend Server
1. Start the Vue.js frontend:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

## 🎯 Test Scenarios

### Scenario 1: Development Testing
- Use default localhost URLs
- Use a test email address you control
- Verify all email types send successfully

### Scenario 2: Production Testing
- Update URLs to point to deployed servers
- Use production email addresses
- Verify email delivery and formatting

### Scenario 3: Configuration Testing
- Test with different SMTP providers
- Verify error handling for invalid credentials
- Test email validation and error messages

## 📊 Expected Results

### Successful Test Output
```
🎉 All tests passed! Email functionality is working correctly.

Total Tests: 7
Successful: 7
Failed: 0

✅ Email Service Health Check
✅ Send Simple Email
✅ Send HTML Email
✅ Send Task Notification
✅ Send Task Completion Notification
✅ Frontend Email Preferences Page
✅ Frontend Main App
```

### Common Issues and Solutions

#### Backend Not Running
```
❌ Email Service Health Check
Error: Connection refused
```
**Solution:** Start the backend server with `./mvnw spring-boot:run`

#### SMTP Not Configured
```
❌ Send Simple Email
Error: Failed to send email: Mail server connection failed
```
**Solution:** Configure SMTP settings in `application.properties`

#### Frontend Not Running
```
❌ Frontend Email Preferences Page
Error: Connection refused
```
**Solution:** Start the frontend server with `npm run dev`

## 🔧 Configuration Notes

### Email Configuration
For actual email sending, you need:
1. **Outlook/Office 365:** Use app-specific passwords, not your regular password
2. **Gmail:** Enable 2FA and use app passwords
3. **Other providers:** Check SMTP settings and authentication requirements

### Security Notes
- Never commit real passwords to version control
- Use environment variables for sensitive configuration
- Consider using email testing services (like MailHog) for development

### Performance Considerations
- Email sending may take 1-5 seconds per email
- Backend tests include timeouts (30 seconds)
- Large HTML emails may take longer to process

## 🚀 Running the Tests

### Quick Start (PowerShell)
```powershell
# Clone and setup
git clone <repository>
cd InfiniteTaskLeveling

# Start backend (Terminal 1)
cd backend
./mvnw.cmd spring-boot:run

# Start frontend (Terminal 2) 
cd frontend
npm install
npm run dev

# Run tests (Terminal 3)
.\test-email-functionality.ps1
```

### Quick Start (Bash)
```bash
# Clone and setup
git clone <repository>
cd InfiniteTaskLeveling

# Start backend (Terminal 1)
cd backend
./mvnw spring-boot:run

# Start frontend (Terminal 2)
cd frontend
npm install
npm run dev

# Run tests (Terminal 3)
chmod +x test-email-functionality.sh
./test-email-functionality.sh
```

### Interactive Testing
1. Open `email-test-interface.html` in your browser
2. Configure server URLs (default: localhost:8080 and localhost:5173)
3. Set your test email address
4. Click "Run All Backend Tests" for comprehensive testing
5. Use "Open Email Preferences Page" to test the UI manually

## 📧 Email Preferences UI Testing

### Manual Testing Steps
1. Navigate to `/profile/email-preferences`
2. Verify form loads with current user data
3. Change email address
4. Toggle notification preferences:
   - Receive task reminders
   - Receive daily summary
5. Click "Save Preferences"
6. Verify success message appears
7. Refresh page and verify changes persist

### Expected UI Behavior
- ✅ Form validation for email format
- ✅ Loading states during save operations
- ✅ Success/error message display
- ✅ Responsive design on mobile devices
- ✅ Consistent styling with app theme

---

**Need help?** Check the console output for detailed error messages and ensure all prerequisites are met.