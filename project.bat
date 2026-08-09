@echo off
echo Starting Spring Boot Backend...
start cmd /k "cd /d D:\New folder (2)\backend && mvn clean spring-boot:run"

timeout /t 5 >nul

echo Starting Frontend Server...
start cmd /k "cd /d D:\New folder (2)\frontend && npx http-server -p 8081 --cors"

echo Servers launched. Open http://localhost:8081/index.html
pause

