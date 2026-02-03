@echo off
REM =============================================
REM API 测试脚本 (Windows)
REM =============================================

set BASE_URL=http://localhost:8080/api/courses

echo ==========================================
echo 🧪 预付费教育合约后端服务 - API 测试
echo ==========================================
echo.

REM 1. 健康检查
echo 1️⃣ 健康检查测试...
echo 请求: GET %BASE_URL%/health
echo.
curl -X GET "%BASE_URL%/health" -H "Content-Type: application/json"
echo.
echo.
echo ==========================================
echo.

REM 2. 发布课程测试
echo 2️⃣ 发布课程测试...
echo 请求: POST %BASE_URL%/create
echo.
echo 请求体:
echo {
echo   "courseId": 1001,
echo   "totalLessons": 10,
echo   "totalPriceCfx": 100,
echo   "merchant": "0xb8A47beBC055A45d9fd13331b1DDcD88c512B44A"
echo }
echo.
echo 响应:
curl -X POST "%BASE_URL%/create" ^
  -H "Content-Type: application/json" ^
  -d "{\"courseId\": 1001, \"totalLessons\": 10, \"totalPriceCfx\": 100, \"merchant\": \"0xb8A47beBC055A45d9fd13331b1DDcD88c512B44A\"}"
echo.
echo.

echo ==========================================
echo ✅ 测试完成
echo ==========================================
pause
