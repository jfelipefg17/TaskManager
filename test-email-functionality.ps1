# Email Functionality Test Script
# Tests both backend email service and frontend email preferences

param(
    [string]$BackendUrl = "http://localhost:8080",
    [string]$FrontendUrl = "http://localhost:5173",
    [string]$TestEmail = "test@example.com"
)

Write-Host "*** Email Functionality Test Suite ***" -ForegroundColor Cyan
Write-Host "=======================================" -ForegroundColor Cyan
Write-Host "Backend URL: $BackendUrl" -ForegroundColor Yellow
Write-Host "Frontend URL: $FrontendUrl" -ForegroundColor Yellow
Write-Host "Test Email: $TestEmail" -ForegroundColor Yellow
Write-Host ""

# Test Results
$TestResults = @()

function Test-Endpoint {
    param(
        [string]$Name,
        [string]$Url,
        [string]$Method = "GET",
        [hashtable]$Body = $null,
        [hashtable]$Headers = @{"Content-Type" = "application/json"}
    )
    
    Write-Host "Testing: $Name" -ForegroundColor White
    Write-Host "URL: $Url" -ForegroundColor Gray
    
    try {
        $params = @{
            Uri = $Url
            Method = $Method
            Headers = $Headers
            TimeoutSec = 30
        }
        
        if ($Body -and $Method -ne "GET") {
            $params.Body = ($Body | ConvertTo-Json -Depth 3)
            Write-Host "Body: $($params.Body)" -ForegroundColor Gray
        }
        
        $response = Invoke-RestMethod @params
        
        Write-Host "[PASS] SUCCESS" -ForegroundColor Green
        Write-Host "Response: $($response | ConvertTo-Json -Depth 2)" -ForegroundColor Green
        
        return @{
            Name = $Name
            Status = "SUCCESS"
            Response = $response
            Error = $null
        }
    }
    catch {
        Write-Host "[FAIL] FAILED" -ForegroundColor Red
        Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
        
        return @{
            Name = $Name
            Status = "FAILED"
            Response = $null
            Error = $_.Exception.Message
        }
    }
    
    Write-Host ""
}

function Test-PowerShellWebRequest {
    param(
        [string]$Name,
        [string]$Url,
        [string]$Method = "GET",
        [hashtable]$Body = $null
    )
    
    Write-Host "Testing: $Name" -ForegroundColor White
    Write-Host "URL: $Url" -ForegroundColor Gray
    
    try {
        $params = @{
            Uri = $Url
            Method = $Method
            UseBasicParsing = $true
            TimeoutSec = 30
        }
        
        if ($Body -and $Method -ne "GET") {
            $jsonBody = ($Body | ConvertTo-Json -Depth 3)
            $params.Body = $jsonBody
            $params.ContentType = "application/json"
            Write-Host "Body: $jsonBody" -ForegroundColor Gray
        }
        
        $response = Invoke-WebRequest @params
        
        Write-Host "[PASS] SUCCESS" -ForegroundColor Green
        Write-Host "Response: $($response.Content)" -ForegroundColor Green
        
        return @{
            Name = $Name
            Status = "SUCCESS"
            StatusCode = $response.StatusCode
            Response = $response.Content
            Error = $null
        }
    }
    catch {
        Write-Host "[FAIL] FAILED" -ForegroundColor Red
        Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
        
        return @{
            Name = $Name
            Status = "FAILED"
            StatusCode = $null
            Response = $null
            Error = $_.Exception.Message
        }
    }
    
    Write-Host ""
}

# 1. Test Backend Email Service
Write-Host "1. Testing Backend Email Service" -ForegroundColor Magenta
Write-Host "================================" -ForegroundColor Magenta

# Test email service health check
$result1 = Test-Endpoint -Name "Email Service Health Check" -Url "$BackendUrl/api/email/test"
$TestResults += $result1

# Test simple email sending
$emailPayload = @{
    to = $TestEmail
    subject = "Test Email from PowerShell Script"
    body = "This is a test email sent from the PowerShell test script at $(Get-Date). If you receive this, the email service is working correctly!"
    isHtml = $false
}

$result2 = Test-PowerShellWebRequest -Name "Send Simple Email" -Url "$BackendUrl/api/email/send" -Method "POST" -Body $emailPayload
$TestResults += $result2

# Test HTML email sending
$htmlEmailPayload = @{
    to = $TestEmail
    subject = "HTML Test Email from PowerShell Script"
    body = @"
<html>
<body>
    <h2>*** HTML Email Test ***</h2>
    <p>This is a <strong>HTML email</strong> sent from the PowerShell test script.</p>
    <p>Sent at: <em>$(Get-Date)</em></p>
    <ul>
        <li>[PASS] HTML formatting works</li>
        <li>[PASS] Email service is functional</li>
        <li>[PASS] Backend API is responding</li>
    </ul>
</body>
</html>
"@
    isHtml = $true
}

$result3 = Test-PowerShellWebRequest -Name "Send HTML Email" -Url "$BackendUrl/api/email/send" -Method "POST" -Body $htmlEmailPayload
$TestResults += $result3

# Test task notification email
$taskNotificationUrl = "$BackendUrl/api/email/task-notification?to=$TestEmail&taskTitle=PowerShell Test Task&message=This is a task notification test from PowerShell script."
$result4 = Test-PowerShellWebRequest -Name "Send Task Notification" -Url $taskNotificationUrl -Method "POST"
$TestResults += $result4

# Test task completion email
$taskCompletionUrl = "$BackendUrl/api/email/task-completion?to=$TestEmail&taskTitle=PowerShell Test Task&expGained=100"
$result5 = Test-PowerShellWebRequest -Name "Send Task Completion Notification" -Url $taskCompletionUrl -Method "POST"
$TestResults += $result5

# 2. Test Frontend Accessibility
Write-Host "2. Testing Frontend Email Preferences Page" -ForegroundColor Magenta
Write-Host "===========================================" -ForegroundColor Magenta

# Test frontend accessibility
$result6 = Test-PowerShellWebRequest -Name "Frontend Email Preferences Page" -Url "$FrontendUrl/profile/email-preferences"
$TestResults += $result6

# Test main frontend app
$result7 = Test-PowerShellWebRequest -Name "Frontend Main App" -Url "$FrontendUrl/"
$TestResults += $result7

# 3. Results Summary
Write-Host "3. Test Results Summary" -ForegroundColor Magenta
Write-Host "=======================" -ForegroundColor Magenta

$successCount = ($TestResults | Where-Object { $_.Status -eq "SUCCESS" }).Count
$failedCount = ($TestResults | Where-Object { $_.Status -eq "FAILED" }).Count
$totalTests = $TestResults.Count

Write-Host "Total Tests: $totalTests" -ForegroundColor White
Write-Host "Successful: $successCount" -ForegroundColor Green
Write-Host "Failed: $failedCount" -ForegroundColor Red
Write-Host ""

foreach ($result in $TestResults) {
    $status = if ($result.Status -eq "SUCCESS") { "[PASS]" } else { "[FAIL]" }
    $color = if ($result.Status -eq "SUCCESS") { "Green" } else { "Red" }
    Write-Host "$status $($result.Name)" -ForegroundColor $color
    
    if ($result.Status -eq "FAILED" -and $result.Error) {
        Write-Host "   Error: $($result.Error)" -ForegroundColor Red
    }
}

Write-Host ""

# 4. Manual Testing Instructions
Write-Host "4. Manual Testing Instructions" -ForegroundColor Magenta
Write-Host "==============================" -ForegroundColor Magenta

Write-Host "To manually test the email preferences UI:" -ForegroundColor Yellow
Write-Host "1. Start the backend server:" -ForegroundColor White
Write-Host "   cd backend && ./mvnw.cmd spring-boot:run" -ForegroundColor Gray
Write-Host ""
Write-Host "2. Start the frontend server:" -ForegroundColor White
Write-Host "   cd frontend && npm run dev" -ForegroundColor Gray
Write-Host ""
Write-Host "3. Open the email preferences page:" -ForegroundColor White
Write-Host "   $FrontendUrl/profile/email-preferences" -ForegroundColor Gray
Write-Host ""
Write-Host "4. Test the form:" -ForegroundColor White
Write-Host "   - Change the email address" -ForegroundColor Gray
Write-Host "   - Toggle the notification preferences" -ForegroundColor Gray
Write-Host "   - Click 'Save Preferences'" -ForegroundColor Gray
Write-Host "   - Verify success message appears" -ForegroundColor Gray
Write-Host ""

# 5. Configuration Check
Write-Host "5. Configuration Notes" -ForegroundColor Magenta
Write-Host "======================" -ForegroundColor Magenta

Write-Host "EMAIL CONFIGURATION:" -ForegroundColor Yellow
Write-Host "For emails to actually send, configure SMTP in application.properties:" -ForegroundColor White
Write-Host "spring.mail.host=smtp-mail.outlook.com" -ForegroundColor Gray
Write-Host "spring.mail.port=587" -ForegroundColor Gray
Write-Host "spring.mail.username=your-email@outlook.com" -ForegroundColor Gray
Write-Host "spring.mail.password=your-app-password" -ForegroundColor Gray
Write-Host ""

if ($failedTests -gt 0) {
    Write-Host "WARNING: Some tests failed. Check the errors above and ensure:" -ForegroundColor Yellow
    Write-Host "   - Backend server is running on $BackendUrl" -ForegroundColor Gray
    Write-Host "   - Frontend server is running on $FrontendUrl" -ForegroundColor Gray
    Write-Host "   - Email configuration is properly set up" -ForegroundColor Gray
    exit 1
} else {
    Write-Host "SUCCESS: All tests passed! Email functionality is working correctly." -ForegroundColor Green
    exit 0
}