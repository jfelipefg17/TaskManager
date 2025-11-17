#!/bin/bash

# Email Functionality Test Script (Bash version)
# Tests both backend email service and frontend email preferences

BACKEND_URL="${1:-http://localhost:8080}"
FRONTEND_URL="${2:-http://localhost:5173}" 
TEST_EMAIL="${3:-test@example.com}"

echo "🧪 Email Functionality Test Suite"
echo "================================="
echo "Backend URL: $BACKEND_URL"
echo "Frontend URL: $FRONTEND_URL"
echo "Test Email: $TEST_EMAIL"
echo ""

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
MAGENTA='\033[0;35m'
CYAN='\033[0;36m'
WHITE='\033[1;37m'
GRAY='\033[0;90m'
NC='\033[0m' # No Color

# Test counters
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

test_endpoint() {
    local name="$1"
    local url="$2"
    local method="${3:-GET}"
    local data="$4"
    
    echo -e "${WHITE}Testing: $name${NC}"
    echo -e "${GRAY}URL: $url${NC}"
    
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    
    if [ "$method" = "GET" ]; then
        response=$(curl -s -w "%{http_code}" --max-time 30 "$url")
        http_code="${response: -3}"
        body="${response%???}"
    else
        if [ -n "$data" ]; then
            echo -e "${GRAY}Body: $data${NC}"
            response=$(curl -s -w "%{http_code}" --max-time 30 -X "$method" -H "Content-Type: application/json" -d "$data" "$url")
        else
            response=$(curl -s -w "%{http_code}" --max-time 30 -X "$method" "$url")
        fi
        http_code="${response: -3}"
        body="${response%???}"
    fi
    
    if [ "$http_code" -ge 200 ] && [ "$http_code" -lt 300 ]; then
        echo -e "${GREEN}✅ SUCCESS (Status: $http_code)${NC}"
        echo -e "${GREEN}Response: $body${NC}"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        echo -e "${RED}❌ FAILED (Status: $http_code)${NC}"
        echo -e "${RED}Response: $body${NC}"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
    
    echo ""
}

# 1. Test Backend Email Service
echo -e "${MAGENTA}1️⃣ Testing Backend Email Service${NC}"
echo -e "${MAGENTA}================================${NC}"

# Test email service health check
test_endpoint "Email Service Health Check" "$BACKEND_URL/api/email/test"

# Test simple email sending
simple_email_data='{
    "to": "'$TEST_EMAIL'",
    "subject": "Test Email from Bash Script",
    "body": "This is a test email sent from the Bash test script at '$(date)'. If you receive this, the email service is working correctly!",
    "isHtml": false
}'

test_endpoint "Send Simple Email" "$BACKEND_URL/api/email/send" "POST" "$simple_email_data"

# Test HTML email sending
html_email_data='{
    "to": "'$TEST_EMAIL'",
    "subject": "HTML Test Email from Bash Script",
    "body": "<html><body><h2>🎉 HTML Email Test</h2><p>This is a <strong>HTML email</strong> sent from the Bash test script.</p><p>Sent at: <em>'$(date)'</em></p><ul><li>✅ HTML formatting works</li><li>✅ Email service is functional</li><li>✅ Backend API is responding</li></ul></body></html>",
    "isHtml": true
}'

test_endpoint "Send HTML Email" "$BACKEND_URL/api/email/send" "POST" "$html_email_data"

# Test task notification email
task_notification_url="$BACKEND_URL/api/email/task-notification?to=$TEST_EMAIL&taskTitle=Bash%20Test%20Task&message=This%20is%20a%20task%20notification%20test%20from%20Bash%20script."
test_endpoint "Send Task Notification" "$task_notification_url" "POST"

# Test task completion email
task_completion_url="$BACKEND_URL/api/email/task-completion?to=$TEST_EMAIL&taskTitle=Bash%20Test%20Task&expGained=100"
test_endpoint "Send Task Completion Notification" "$task_completion_url" "POST"

# 2. Test Frontend Accessibility
echo -e "${MAGENTA}2️⃣ Testing Frontend Email Preferences Page${NC}"
echo -e "${MAGENTA}===========================================${NC}"

# Test frontend accessibility
test_endpoint "Frontend Email Preferences Page" "$FRONTEND_URL/profile/email-preferences"

# Test main frontend app
test_endpoint "Frontend Main App" "$FRONTEND_URL/"

# 3. Results Summary
echo -e "${MAGENTA}3️⃣ Test Results Summary${NC}"
echo -e "${MAGENTA}=======================${NC}"

echo -e "${WHITE}Total Tests: $TOTAL_TESTS${NC}"
echo -e "${GREEN}Successful: $PASSED_TESTS${NC}"
echo -e "${RED}Failed: $FAILED_TESTS${NC}"
echo ""

# 4. Manual Testing Instructions
echo -e "${MAGENTA}4️⃣ Manual Testing Instructions${NC}"
echo -e "${MAGENTA}==============================${NC}"

echo -e "${YELLOW}To manually test the email preferences UI:${NC}"
echo -e "${WHITE}1. Start the backend server:${NC}"
echo -e "${GRAY}   cd backend && ./mvnw spring-boot:run${NC}"
echo ""
echo -e "${WHITE}2. Start the frontend server:${NC}"
echo -e "${GRAY}   cd frontend && npm run dev${NC}"
echo ""
echo -e "${WHITE}3. Open the email preferences page:${NC}"
echo -e "${GRAY}   $FRONTEND_URL/profile/email-preferences${NC}"
echo ""
echo -e "${WHITE}4. Test the form:${NC}"
echo -e "${GRAY}   - Change the email address${NC}"
echo -e "${GRAY}   - Toggle the notification preferences${NC}"
echo -e "${GRAY}   - Click 'Save Preferences'${NC}"
echo -e "${GRAY}   - Verify success message appears${NC}"
echo ""

# 5. Configuration Check
echo -e "${MAGENTA}5️⃣ Configuration Notes${NC}"
echo -e "${MAGENTA}======================${NC}"

echo -e "${YELLOW}📧 Email Configuration:${NC}"
echo -e "${WHITE}For emails to actually send, configure SMTP in application.properties:${NC}"
echo -e "${GRAY}spring.mail.host=smtp-mail.outlook.com${NC}"
echo -e "${GRAY}spring.mail.port=587${NC}"
echo -e "${GRAY}spring.mail.username=your-email@outlook.com${NC}"
echo -e "${GRAY}spring.mail.password=your-app-password${NC}"
echo ""

if [ $FAILED_TESTS -gt 0 ]; then
    echo -e "${YELLOW}⚠️  Some tests failed. Check the errors above and ensure:${NC}"
    echo -e "${GRAY}   - Backend server is running on $BACKEND_URL${NC}"
    echo -e "${GRAY}   - Frontend server is running on $FRONTEND_URL${NC}"
    echo -e "${GRAY}   - Email configuration is properly set up${NC}"
    exit 1
else
    echo -e "${GREEN}🎉 All tests passed! Email functionality is working correctly.${NC}"
    exit 0
fi