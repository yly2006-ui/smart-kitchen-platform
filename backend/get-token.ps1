# 获取认证Token脚本
# 使用方法: powershell -ExecutionPolicy Bypass -File .\get-token.ps1

param(
    [string]$Username = "admin",
    [string]$Password = "admin123",
    [string]$AuthUrl = "http://127.0.0.1:9200",
    [switch]$SaveToken = $false
)

# 输出标题
Write-Host "====================================" -ForegroundColor Green
Write-Host "获取认证Token" -ForegroundColor Green
Write-Host "====================================" -ForegroundColor Green
Write-Host "认证地址: $AuthUrl" -ForegroundColor Yellow
Write-Host "用户名: $Username" -ForegroundColor Yellow
Write-Host ""

try {
    # 发送登录请求
    $body = @{
        username = $Username
        password = $Password
    } | ConvertTo-Json -Compress

    Write-Host "正在发送登录请求..." -ForegroundColor Cyan
    $response = Invoke-WebRequest -Uri "$AuthUrl/login" -Method POST -Body $body -ContentType "application/json" -UseBasicParsing -ErrorAction Stop

    # 解析响应
    $json = $response.Content | ConvertFrom-Json
    Write-Host ""

    if ($json.code -eq 200 -and $json.data.access_token) {
        $token = $json.data.access_token

        Write-Host "✅ 登录成功！" -ForegroundColor Green
        Write-Host "Token类型: $($json.data.token_type)" -ForegroundColor White
        Write-Host "过期时间: $($json.data.expires_in) 秒" -ForegroundColor White
        Write-Host ""

        # 显示token信息（不显示完整token，只显示前几位）
        $tokenPreview = $token.Substring(0, [Math]::Min(20, $token.Length))
        Write-Host "Token: $tokenPreview..." -ForegroundColor Yellow

        # 如果需要保存token到文件
        if ($SaveToken) {
            $tokenFile = "token.txt"
            $token | Out-File -FilePath $tokenFile -Encoding UTF8
            Write-Host ""
            Write-Host "💾 Token已保存到: $tokenFile" -ForegroundColor Green
        }

        # 提供使用示例
        Write-Host ""
        Write-Host "====================================" -ForegroundColor Green
        Write-Host "使用示例:" -ForegroundColor Green
        Write-Host "curl -H 'Authorization: Bearer $token' http://localhost:9204/api/v1/recipes" -ForegroundColor Cyan
        Write-Host ""
        Write-Host "PowerShell 示例:" -ForegroundColor Green
        Write-Host "`$headers = @{`"Authorization`" = `"Bearer $token`"}" -ForegroundColor Cyan
        Write-Host "Invoke-RestMethod -Uri 'http://localhost:9204/api/v1/recipes' -Headers `$headers" -ForegroundColor Cyan

        # 返回token对象
        return $json.data
    } else {
        Write-Host "❌ 登录失败！" -ForegroundColor Red
        Write-Host "错误代码: $($json.code)" -ForegroundColor Red
        Write-Host "错误信息: $($json.msg)" -ForegroundColor Red
        return $null
    }
}
catch {
    Write-Host "❌ 请求失败！" -ForegroundColor Red
    Write-Host "错误信息: $($_.Exception.Message)" -ForegroundColor Red
    return $null
}

Write-Host ""
Write-Host "====================================" -ForegroundColor Green
Write-Host "请确保认证中心已启动并监听在端口9200" -ForegroundColor Yellow
pause