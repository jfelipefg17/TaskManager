@echo off
echo Starting InfiniteTaskLeveling servers...

echo Starting backend server...
start "Backend Server" cmd /k "cd backend && mvn spring-boot:run"

echo Waiting for backend to start...
timeout /t 10

echo Starting frontend server...
start "Frontend Server" cmd /k "cd frontend && npm run dev"

echo.
echo Both servers are starting in separate windows.
echo Backend: http://localhost:8080
echo Frontend: http://localhost:5173
echo.
echo Press any key to exit this script (servers will continue running)...
pause