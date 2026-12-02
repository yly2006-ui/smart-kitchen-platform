# 简单获取认证Token脚本

$Username = "admin"
$Password = "admin123"
$AuthUrl = "http://127.0.0.1:9200"

Write-Host "====================================" -ForegroundColor Green
Write-Host "获取认证Token" -ForegroundColor Green
Write-Host "====================================" -ForegroundColor Yellow
Write-Host "认证地址: $AuthUrl" -ForegroundColor Yellow
Write-Host "用户名: $Username" -ForegroundColor Yellow
Write-Host ""

# 构建请求体
$body = @{
    username = $Username
    password = $Password
} | ConvertTo-Json

Write-Host "正在发送登录请求..." -ForegroundColor Cyan

try {
    $response = Invoke-WebRequest -Uri "$AuthUrl/login" -Method POST -Body $body -ContentType "application/json"
    $json = $response.Content | ConvertFrom-Json

    if ($json.code -eq 200) {
        $token = $json.data.access_token
        Write-Host "✅ 登录成功！" -ForegroundColor Green
        Write-Host "Token: $token" -ForegroundColor Yellow
        Write-Host ""
        Write-Host "使用方法：" -ForegroundColor Green
        Write-Host "curl -H 'Authorization: Bearer $token' http://localhost:9204/api/v1/recipes" -ForegroundColor Cyan
    } else {
        Write-Host "❌ 登录失败！" -ForegroundColor Red
        Write-Host "错误: $($json.msg)" -ForegroundColor Red
    }
}
catch {
    Write-Host "❌ 连接失败！" -ForegroundColor Red
    Write-Host "错误: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "====================================" -ForegroundColor Green