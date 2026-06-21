$headers = @{
    "Content-Type" = "application/json"
}

$body = @{
    username = "testuser"
    password = "123456"
    name = "测试用户"
    email = "test@example.com"
    phone = "13800138000"
    role = "USER"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/users" -Method POST -Headers $headers -Body $body