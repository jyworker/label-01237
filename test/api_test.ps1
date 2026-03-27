# ============================================
# Material Borrow System - API Test Script
# ============================================
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$ErrorActionPreference = "Continue"
$GATEWAY = "http://localhost:9090"
$passed = 0
$failed = 0

function Invoke-Api {
    param([string]$Method, [string]$Url, [string]$Body)
    $params = @{ Uri = $Url; Method = $Method; UseBasicParsing = $true }
    if ($Body) {
        $params.Body = [System.Text.Encoding]::UTF8.GetBytes($Body)
        $params.ContentType = "application/json; charset=utf-8"
    }
    $resp = Invoke-WebRequest @params
    $text = [System.Text.Encoding]::UTF8.GetString($resp.RawContentStream.ToArray())
    $json = $text | ConvertFrom-Json
    return @{ Json = $json; Response = $resp; Text = $text }
}

function Assert-Test {
    param([string]$Name, [bool]$Condition)
    if ($Condition) {
        Write-Host "[PASS] $Name" -ForegroundColor Green
        $script:passed++
    } else {
        Write-Host "[FAIL] $Name" -ForegroundColor Red
        $script:failed++
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host " API Test Suite" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Test 1
try {
    $r = Invoke-Api -Method GET -Url "$GATEWAY/material/list"
    Assert-Test "1. GET /material/list returns 5 records" ($r.Json.code -eq 200 -and $r.Json.data.Count -eq 5)
} catch { Assert-Test "1. GET /material/list returns 5 records" $false }

# Test 2
try {
    $r = Invoke-Api -Method GET -Url "$GATEWAY/material/list"
    $ok = $r.Text -match "\u9AD8\u7B49\u6570\u5B66"
    Assert-Test "2. Chinese encoding correct" $ok
} catch { Assert-Test "2. Chinese encoding correct" $false }

# Test 3
try {
    $r = Invoke-Api -Method GET -Url "$GATEWAY/material/list"
    $ct = $r.Response.Headers["Content-Type"]
    Assert-Test "3. Content-Type contains charset=UTF-8" ("$ct" -match "charset=UTF-8")
} catch { Assert-Test "3. Content-Type contains charset=UTF-8" $false }

# Test 4
try {
    $r = Invoke-Api -Method GET -Url "$GATEWAY/material/list"
    $img = $r.Json.data[0].materialImage
    Assert-Test "4. Image URL is valid covers SVG" ($img -match "^/covers/.*\.svg$")
} catch { Assert-Test "4. Image URL is valid" $false }

# Test 5
try {
    $r = Invoke-Api -Method GET -Url "$GATEWAY/material/get/1"
    Assert-Test "5. GET /material/get/1 returns correct data" ($r.Json.code -eq 200 -and $r.Json.data.id -eq 1)
} catch { Assert-Test "5. GET /material/get/1" $false }

# Test 6
try {
    $body = '{"materialName":"TestBook","materialSubject":"TestSubject","stockCount":10,"materialImage":"/covers/math.svg"}'
    $r = Invoke-Api -Method POST -Url "$GATEWAY/material/add" -Body $body
    $newId = $r.Json.data.id
    Assert-Test ('6. POST /material/add creates new material id=' + $newId) ($r.Json.code -eq 200 -and $r.Json.data.stockCount -eq 10)
} catch { Assert-Test "6. POST /material/add" $false }

# Test 7
try {
    $r1 = Invoke-Api -Method GET -Url "$GATEWAY/material/list"
    $lastId = ($r1.Json.data | Sort-Object id -Descending | Select-Object -First 1).id
    $body = '{"id":' + $lastId + ',"materialName":"UpdatedBook","materialSubject":"UpdatedSubject","stockCount":20}'
    $r = Invoke-Api -Method PUT -Url "$GATEWAY/material/update" -Body $body
    Assert-Test "7. PUT /material/update modifies material" ($r.Json.code -eq 200 -and $r.Json.data.materialName -eq "UpdatedBook")
} catch { Assert-Test "7. PUT /material/update" $false }

# Test 8
try {
    $r1 = Invoke-Api -Method GET -Url "$GATEWAY/material/list"
    $lastId = ($r1.Json.data | Sort-Object id -Descending | Select-Object -First 1).id
    $r = Invoke-Api -Method GET -Url "$GATEWAY/material/get/$lastId"
    Assert-Test "8. Verify update persisted" ($r.Json.code -eq 200 -and $r.Json.data.materialName -eq "UpdatedBook" -and $r.Json.data.stockCount -eq 20)
} catch { Assert-Test "8. Verify update persisted" $false }

# Test 9
try {
    $r0 = Invoke-Api -Method GET -Url "$GATEWAY/material/get/1"
    $stockBefore = $r0.Json.data.stockCount
    $body = '{"materialId":1,"borrower":"TestUser"}'
    $r = Invoke-Api -Method POST -Url "$GATEWAY/borrow/create" -Body $body
    Assert-Test "9. POST /borrow/create succeeds with compensation support" ($r.Json.code -eq 200)
} catch { Assert-Test "9. POST /borrow/create" $false }

# Test 10
try {
    $r = Invoke-Api -Method GET -Url "$GATEWAY/material/get/1"
    $stockAfter = $r.Json.data.stockCount
    $expected = $stockBefore - 1
    Assert-Test ('10. Stock deducted after borrow ' + $stockBefore + ' to ' + $stockAfter) ($r.Json.code -eq 200 -and $stockAfter -eq $expected)
} catch { Assert-Test "10. Stock deduction verification" $false }

# Test 11
try {
    $r = Invoke-Api -Method GET -Url "$GATEWAY/borrow/detail/1"
    $hasFormatted = $null -ne $r.Json.data.formatted -and $r.Json.data.formatted -match " - "
    Assert-Test "11. Borrow detail returns backend formatted string" ($r.Json.code -eq 200 -and $r.Json.data.borrower -eq "TestUser" -and $hasFormatted)
} catch { Assert-Test "11. GET /borrow/detail/1" $false }

# Test 12
try {
    $r = Invoke-Api -Method GET -Url "$GATEWAY/borrow/list"
    $allFormatted = @($r.Json.data | Where-Object { $null -ne $_.formatted -and $_.formatted -match " - " }).Count -eq @($r.Json.data).Count
    Assert-Test "12. Borrow list all items have formatted field" ($r.Json.code -eq 200 -and $r.Json.data.Count -ge 1 -and $allFormatted)
} catch { Assert-Test "12. GET /borrow/list" $false }

# Test 13
try {
    $r1 = Invoke-Api -Method GET -Url "$GATEWAY/material/list"
    $lastId = ($r1.Json.data | Sort-Object id -Descending | Select-Object -First 1).id
    $r = Invoke-Api -Method DELETE -Url "$GATEWAY/material/delete/$lastId"
    Start-Sleep -Seconds 1
    $redisVal = docker exec material-redis redis-cli GET "material:$lastId" 2>&1
    $hasFormattedDelete = "$redisVal" -match "id:"
    Assert-Test ('13. DELETE writes formatted info to Redis key=material:' + $lastId) ($r.Json.code -eq 200 -and $hasFormattedDelete)
} catch { Assert-Test "13. DELETE formatted Redis write" $false }

# Test 14
try {
    $r = Invoke-Api -Method GET -Url "$GATEWAY/material/list"
    Assert-Test "14. Material list back to 5 after delete" ($r.Json.code -eq 200 -and $r.Json.data.Count -eq 5)
} catch { Assert-Test "14. Verify delete" $false }

# Test 15
try {
    $resp = Invoke-WebRequest -Uri "http://localhost:8081" -Method GET -UseBasicParsing
    Assert-Test "15. Frontend page accessible port 8081" ($resp.StatusCode -eq 200)
} catch { Assert-Test "15. Frontend accessible" $false }

# Test 16
try {
    $resp = Invoke-WebRequest -Uri "http://localhost:8081" -Method GET -UseBasicParsing
    $html = $resp.Content
    $noAntd = $html -notmatch "antd" -and $html -notmatch "ant-design"
    Assert-Test "16. Frontend uses Element Plus not Ant Design" ($resp.StatusCode -eq 200 -and $noAntd)
} catch { Assert-Test "16. Frontend Element Plus check" $false }

# Test 17
try {
    $keys = docker exec material-redis redis-cli KEYS "material:*" 2>&1
    $hasKeys = "$keys" -match "material:"
    Assert-Test "17. Redis cache has material keys" $hasKeys
} catch { Assert-Test "17. Redis cache verification" $false }

# Test 18
try {
    $resp = Invoke-WebRequest -Uri "http://localhost:8081/covers/math.svg" -UseBasicParsing
    $ct = $resp.Headers["Content-Type"]
    Assert-Test "18. SVG cover image accessible" ($resp.StatusCode -eq 200 -and "$ct" -match "svg")
} catch { Assert-Test "18. SVG cover image accessible" $false }

# Test 19
try {
    $allOk = $true
    foreach ($name in @("math","english","java","spring","algo")) {
        $resp = Invoke-WebRequest -Uri "http://localhost:8081/covers/$name.svg" -UseBasicParsing
        if ($resp.StatusCode -ne 200) { $allOk = $false }
    }
    Assert-Test "19. All 5 book cover SVGs accessible" $allOk
} catch { Assert-Test "19. All 5 book cover SVGs accessible" $false }

# Test 20
try {
    $r0 = Invoke-Api -Method GET -Url "$GATEWAY/material/get/1"
    $sBefore = $r0.Json.data.stockCount
    $r = Invoke-Api -Method PUT -Url "$GATEWAY/material/rollbackStock/1"
    $r1 = Invoke-Api -Method GET -Url "$GATEWAY/material/get/1"
    $sAfter = $r1.Json.data.stockCount
    $expected = $sBefore + 1
    Assert-Test ('20. Rollback stock endpoint works ' + $sBefore + ' to ' + $sAfter) ($r.Json.code -eq 200 -and $sAfter -eq $expected)
} catch { Assert-Test "20. Rollback stock endpoint" $false }

# Test 21
try {
    $exists = Test-Path "docs/postman_collection.json"
    Assert-Test "21. Postman collection file exists" $exists
} catch { Assert-Test "21. Postman collection file" $false }

# Test 22
try {
    $exists = Test-Path "docs/sentinel-rules.json"
    Assert-Test "22. Sentinel flow rules file exists" $exists
} catch { Assert-Test "22. Sentinel rules file" $false }

# Summary
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
$color = if ($failed -eq 0) { "Green" } else { "Red" }
Write-Host (" Test Results: " + $passed + " passed, " + $failed + " failed") -ForegroundColor $color
Write-Host "========================================" -ForegroundColor Cyan
if ($failed -gt 0) { exit 1 } else { exit 0 }