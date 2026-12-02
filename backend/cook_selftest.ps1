param(
    [Parameter(Mandatory = $true)]
    [ValidateSet('read', 'admin', 'recipe')]
    [string]$Phase
)

$ErrorActionPreference = 'Stop'

$base = 'http://127.0.0.1:9204'
$authBase = 'http://127.0.0.1:9200'
$Script:token = $null
$root = 'D:\ms_stu_pro371_server_cloud'
$resultFile = Join-Path $root 'cook_selftest_results.jsonl'
$stateFile = Join-Path $root 'cook_selftest_state.json'

function Read-ErrorBody($ex) {
    try {
        if ($ex.Response -and $ex.Response.GetResponseStream()) {
            $reader = New-Object System.IO.StreamReader($ex.Response.GetResponseStream())
            return $reader.ReadToEnd()
        }
    } catch {}
    return $ex.Message
}

function Save-State($state) {
    ($state | ConvertTo-Json -Depth 10) | Set-Content -Path $stateFile -Encoding UTF8
}

function Load-State() {
    if (Test-Path $stateFile) {
        return (Get-Content $stateFile -Raw | ConvertFrom-Json)
    }
    $tag = Get-Date -Format 'yyyyMMddHHmmss'
    $state = [ordered]@{
        tag = $tag
        mediaId = $null
        bannerId = $null
        bannerTitle = "codex-banner-$tag"
        categoryId = $null
        categoryCode = "codex$tag"
        adminRecipeId1 = $null
        adminRecipeTitle1 = "codex-admin-$tag"
        adminRecipeId2 = $null
        adminRecipeTitle2 = "codex-admin-batch-$tag"
        userRecipeId = $null
        userRecipeTitle = "codex-user-$tag"
        submitApproveId = $null
        submitApproveTitle = "codex-submit-approve-$tag"
        submitRejectId = $null
        submitRejectTitle = "codex-submit-reject-$tag"
        postCommentId = $null
        recipeCommentId = $null
    }
    Save-State $state
    return (Get-Content $stateFile -Raw | ConvertFrom-Json)
}

function Add-Result($name, $method, $path, $http, $biz, $ok, $msg, $note = '') {
    $line = [pscustomobject]@{
        phase = $Phase
        name = $name
        method = $method
        path = $path
        http = $http
        bizCode = $biz
        ok = $ok
        msg = $msg
        note = $note
        at = (Get-Date -Format 'yyyy-MM-dd HH:mm:ss')
    } | ConvertTo-Json -Compress -Depth 6
    Add-Content -Path $resultFile -Value $line -Encoding UTF8
}

function Call-Api($name, $method, $path, $body = $null, $timeout = 15) {
    $url = "$base$path"
    $headers = @{}
    if ($Script:token) { $headers['Authorization'] = "Bearer $($Script:token)" }
    try {
        if ($null -ne $body) {
            $payload = $body | ConvertTo-Json -Depth 10 -Compress
            $resp = Invoke-WebRequest -UseBasicParsing -Method $method -Uri $url -TimeoutSec $timeout -ContentType 'application/json' -Body $payload -Headers $headers
        } else {
            $resp = Invoke-WebRequest -UseBasicParsing -Method $method -Uri $url -TimeoutSec $timeout -Headers $headers
        }
        $content = [string]$resp.Content
        $biz = $null
        $msg = ''
        $json = $null
        try {
            $json = $content | ConvertFrom-Json
            $biz = $json.code
            $msg = [string]$json.msg
        } catch {}
        Add-Result $name $method $path $resp.StatusCode $biz $true $msg
        return [pscustomobject]@{
            http = $resp.StatusCode
            content = $content
            json = $json
        }
    } catch {
        $bodyText = Read-ErrorBody $_.Exception
        $http = $null
        $biz = $null
        $msg = $bodyText
        try { $http = [int]$_.Exception.Response.StatusCode.value__ } catch {}
        try {
            $json = $bodyText | ConvertFrom-Json
            $biz = $json.code
            $msg = [string]$json.msg
        } catch {}
        Add-Result $name $method $path $http $biz $false $msg
        return $null
    }
}

function Call-Upload($name, $path, $filePath, $bizType = 'common', $timeout = 20) {
    $url = "$base$path"
    try {
        $curlArgs = @('-s', '-S', '--max-time', "$timeout", '-F', "file=@$filePath", '-F', "bizType=$bizType", $url)
        if ($Script:token) { $curlArgs = @('-H', "Authorization: Bearer $($Script:token)") + $curlArgs }
        $respText = & curl.exe @curlArgs
        $json = $respText | ConvertFrom-Json
        Add-Result $name 'POST' $path 200 $json.code ($json.code -eq 200) ([string]$json.msg)
        return $json
    } catch {
        Add-Result $name 'POST' $path $null $null $false $_.Exception.Message
        return $null
    }
}

function Find-RecipeIdByKeyword($keyword) {
    $resp = Call-Api "lookup.$keyword" 'GET' "/api/admin/v1/recipes?pageNum=1&pageSize=10&keyword=$keyword"
    if ($resp -and $resp.json.data.records -and $resp.json.data.records.Count -gt 0) {
        return [long]$resp.json.data.records[0].id
    }
    return $null
}

function Find-ReviewIdByKeyword($keyword) {
    $resp = Call-Api "review.lookup.$keyword" 'GET' "/api/admin/v1/recipes/review?pageNum=1&pageSize=10&keyword=$keyword"
    if ($resp -and $resp.json.data.records -and $resp.json.data.records.Count -gt 0) {
        return [long]$resp.json.data.records[0].id
    }
    return $null
}

function Login-Admin() {
    try {
        $body = @{ username = 'admin'; password = 'admin123' } | ConvertTo-Json -Compress
        $resp = Invoke-WebRequest -UseBasicParsing -Method POST -Uri "$authBase/login" -TimeoutSec 10 -ContentType 'application/json' -Body $body
        $json = $resp.Content | ConvertFrom-Json
        if ($json.code -eq 200 -and $json.data.access_token) {
            $Script:token = $json.data.access_token
        }
    } catch {}
}

$state = Load-State

switch ($Phase) {
    'read' {
        if (Test-Path $resultFile) { Remove-Item $resultFile -Force }
        Call-Api 'user.categories' 'GET' '/api/v1/categories' | Out-Null
        Call-Api 'user.categories.groups' 'GET' '/api/v1/categories/groups' | Out-Null
        Call-Api 'user.banners' 'GET' '/api/v1/banners' | Out-Null
        Call-Api 'community.posts' 'GET' '/api/v1/posts?pageNum=1&pageSize=3' | Out-Null
        Call-Api 'community.posts.follow' 'GET' '/api/v1/posts?type=follow&pageNum=1&pageSize=3' | Out-Null
        Call-Api 'community.posts.category' 'GET' '/api/v1/posts?type=sichuan&pageNum=1&pageSize=3' | Out-Null
        Call-Api 'community.post.comments' 'GET' '/api/v1/posts/46/comments?pageNum=1&pageSize=5' | Out-Null
        Call-Api 'recipe.detail' 'GET' '/api/v1/recipes/49' | Out-Null
        Call-Api 'recipe.comments' 'GET' '/api/v1/recipes/49/comments?pageNum=1&pageSize=5' | Out-Null
        Call-Api 'recipe.favorites' 'GET' '/api/v1/recipes/favorites?pageNum=1&pageSize=5' | Out-Null
        Call-Api 'recipe.likes' 'GET' '/api/v1/recipes/likes?pageNum=1&pageSize=5' | Out-Null
        Call-Api 'recipe.user.list' 'GET' '/api/v1/recipes?pageNum=1&pageSize=5' | Out-Null
        Call-Api 'recipe.recommended' 'GET' '/api/v1/recipes/recommended?pageNum=1&pageSize=5' | Out-Null
        Call-Api 'search.global' 'GET' '/api/v1/search?keyword=%E9%B8%A1&pageNum=1&pageSize=5' | Out-Null
        Call-Api 'follow.following' 'GET' '/api/v1/follow/following' | Out-Null
        Call-Api 'follow.check' 'GET' '/api/v1/follow/59/check' | Out-Null
        Call-Api 'admin.media.detail' 'GET' '/api/admin/v1/media/143' | Out-Null
        Call-Api 'admin.banners' 'GET' '/api/admin/v1/banners' | Out-Null
        Call-Api 'admin.banner.detail' 'GET' '/api/admin/v1/banners/14' | Out-Null
        Call-Api 'admin.categories' 'GET' '/api/admin/v1/categories' | Out-Null
        Call-Api 'admin.category.detail' 'GET' '/api/admin/v1/categories/16' | Out-Null
        Call-Api 'admin.recipes' 'GET' '/api/admin/v1/recipes?pageNum=1&pageSize=3' | Out-Null
        Call-Api 'admin.recipe.detail' 'GET' '/api/admin/v1/recipes/49' | Out-Null
        Call-Api 'admin.review.stats' 'GET' '/api/admin/v1/recipes/review/stats' | Out-Null
        Call-Api 'admin.review.page' 'GET' '/api/admin/v1/recipes/review?pageNum=1&pageSize=5' | Out-Null
    }
    'admin' {
        Login-Admin
        $pngPath = Join-Path $env:TEMP "codex-$($state.tag).png"
        [IO.File]::WriteAllBytes($pngPath, [Convert]::FromBase64String('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADElEQVR42mP8/5+hHgAHggJ/Pv9eVwAAAABJRU5ErkJggg=='))
        $upload = Call-Upload 'admin.media.upload' '/api/admin/v1/media/upload' $pngPath 'common' 20
        if ($upload -and $upload.code -eq 200) {
            $state.mediaId = [long]$upload.data.id
            Save-State $state
            Call-Api 'admin.media.detail.new' 'GET' "/api/admin/v1/media/$($state.mediaId)" | Out-Null
        }

        $bannerBody = @{
            title = $state.bannerTitle
            subtitle = 'codex'
            imageMediaId = $state.mediaId
            jumpType = 'recipe'
            jumpTarget = '49'
            sortNo = 8
            status = 'online'
        }
        Call-Api 'admin.banner.add' 'POST' '/api/admin/v1/banners' $bannerBody | Out-Null
        $bannerList = Call-Api 'admin.banner.list.after.add' 'GET' '/api/admin/v1/banners'
        if ($bannerList -and $bannerList.json.data) {
            $found = @($bannerList.json.data | Where-Object { $_.title -eq $state.bannerTitle }) | Select-Object -First 1
            if ($found) {
                $state.bannerId = [long]$found.id
                Save-State $state
            }
        }
        if ($state.bannerId) {
            Call-Api 'admin.banner.update' 'PUT' '/api/admin/v1/banners' @{ id = $state.bannerId; subtitle = 'codex-updated' } | Out-Null
            Call-Api 'admin.banner.move' 'PUT' "/api/admin/v1/banners/$($state.bannerId)/move?direction=up" | Out-Null
            Call-Api 'admin.banner.status' 'PUT' "/api/admin/v1/banners/$($state.bannerId)/status?status=offline" | Out-Null
            Call-Api 'admin.banner.delete' 'DELETE' "/api/admin/v1/banners/$($state.bannerId)" | Out-Null
        }

        $catBody = @{
            categoryCode = $state.categoryCode
            name = "codex-cat-$($state.tag)"
            icon = 'C'
            color = '#123456'
            description = 'codex'
            groupCode = 'more'
            sortNo = 99
            status = 'enabled'
        }
        Call-Api 'admin.category.add' 'POST' '/api/admin/v1/categories' $catBody | Out-Null
        $catList = Call-Api 'admin.category.list.after.add' 'GET' '/api/admin/v1/categories'
        if ($catList -and $catList.json.data) {
            $found = @($catList.json.data | Where-Object { $_.categoryCode -eq $state.categoryCode }) | Select-Object -First 1
            if ($found) {
                $state.categoryId = [long]$found.id
                Save-State $state
            }
        }
        if ($state.categoryId) {
            Call-Api 'admin.category.update' 'PUT' "/api/admin/v1/categories/$($state.categoryId)" @{
                categoryCode = $state.categoryCode
                name = 'codex-cat-upd'
                icon = 'U'
                color = '#654321'
                description = 'upd'
                groupCode = 'more'
                sortNo = 98
                status = 'disabled'
            } | Out-Null
            Call-Api 'admin.category.delete' 'DELETE' "/api/admin/v1/categories/$($state.categoryId)" | Out-Null
        }
    }
    'recipe' {
        Login-Admin
        $mediaId = $state.mediaId

        $adminBody1 = @{
            title = $state.adminRecipeTitle1
            categoryCode = 'sichuan'
            difficulty = 'easy'
            cookTime = '10m'
            serving = '1'
            intro = 'codex admin'
            coverMediaId = $mediaId
            ingredientsJson = @(@{name='egg'; amount='1'})
            stepsJson = @(@{stepNo=1; content='mix'})
            tipsJson = '[]'
            videoJson = @{}
            publishStatus = 'online'
        }
        Call-Api 'admin.recipe.add' 'POST' '/api/admin/v1/recipes' $adminBody1 | Out-Null
        $state.adminRecipeId1 = Find-RecipeIdByKeyword $state.adminRecipeTitle1
        Save-State $state
        if ($state.adminRecipeId1) {
            Call-Api 'admin.recipe.update' 'PUT' "/api/admin/v1/recipes/$($state.adminRecipeId1)" @{
                title = "$($state.adminRecipeTitle1)-upd"
                categoryCode = 'sichuan'
                difficulty = 'medium'
                cookTime = '12m'
                serving = '2'
                intro = 'upd'
                coverMediaId = $mediaId
                ingredientsJson = @(@{name='egg'; amount='2'})
                stepsJson = @(@{stepNo=1; content='fry'})
                tipsJson = '[]'
                videoJson = @{}
                publishStatus = 'offline'
            } | Out-Null
            Call-Api 'admin.recipe.delete' 'DELETE' "/api/admin/v1/recipes/$($state.adminRecipeId1)" | Out-Null
        }

        $adminBody2 = @{
            title = $state.adminRecipeTitle2
            categoryCode = 'sichuan'
            difficulty = 'easy'
            cookTime = '10m'
            serving = '1'
            intro = 'codex admin batch'
            coverMediaId = $mediaId
            ingredientsJson = @(@{name='veg'; amount='1'})
            stepsJson = @(@{stepNo=1; content='boil'})
            tipsJson = '[]'
            videoJson = @{}
            publishStatus = 'online'
        }
        Call-Api 'admin.recipe.add.batch' 'POST' '/api/admin/v1/recipes' $adminBody2 | Out-Null
        $state.adminRecipeId2 = Find-RecipeIdByKeyword $state.adminRecipeTitle2
        Save-State $state
        if ($state.adminRecipeId2) {
            Call-Api 'admin.recipe.delete.batch' 'DELETE' '/api/admin/v1/recipes/batch' @{ ids = @($state.adminRecipeId2) } | Out-Null
        }

        $userBody = @{
            title = $state.userRecipeTitle
            categoryCode = 'sichuan'
            difficulty = 'easy'
            cookTime = '8m'
            serving = '1'
            intro = 'codex user'
            coverMediaId = $mediaId
            ingredientsJson = @(@{name='noodle'; amount='1'})
            stepsJson = @(@{stepNo=1; content='boil'})
            tipsJson = '[]'
            videoJson = @{}
        }
        Call-Api 'user.recipe.add' 'POST' '/api/v1/recipes?action=draft' $userBody | Out-Null
        $state.userRecipeId = Find-RecipeIdByKeyword $state.userRecipeTitle
        Save-State $state
        if ($state.userRecipeId) {
            Call-Api 'user.recipe.update' 'PUT' "/api/v1/recipes/$($state.userRecipeId)?action=draft" @{
                title = "$($state.userRecipeTitle)-upd"
                categoryCode = 'sichuan'
                difficulty = 'medium'
                cookTime = '9m'
                serving = '2'
                intro = 'upd'
                coverMediaId = $mediaId
                ingredientsJson = @(@{name='noodle'; amount='2'})
                stepsJson = @(@{stepNo=1; content='mix'})
                tipsJson = '[]'
                videoJson = @{}
            } | Out-Null
            Call-Api 'user.recipe.delete' 'DELETE' "/api/v1/recipes/$($state.userRecipeId)" | Out-Null
        }

        $approveBody = @{
            title = $state.submitApproveTitle
            categoryCode = 'sichuan'
            difficulty = 'easy'
            cookTime = '7m'
            serving = '1'
            intro = 'submit approve'
            coverMediaId = $mediaId
            ingredientsJson = @(@{name='veg'; amount='1'})
            stepsJson = @(@{stepNo=1; content='fry'})
            tipsJson = '[]'
            videoJson = @{}
        }
        Call-Api 'user.recipe.submit.for.approve' 'POST' '/api/v1/recipes?action=submit' $approveBody | Out-Null
        $state.submitApproveId = Find-ReviewIdByKeyword $state.submitApproveTitle
        Save-State $state
        if ($state.submitApproveId) {
            Call-Api 'admin.review.approve' 'PUT' "/api/admin/v1/recipes/$($state.submitApproveId)/review/approve" | Out-Null
            Call-Api 'admin.recipe.delete.after.approve' 'DELETE' "/api/admin/v1/recipes/$($state.submitApproveId)" | Out-Null
        }

        $rejectBody = @{
            title = $state.submitRejectTitle
            categoryCode = 'sichuan'
            difficulty = 'easy'
            cookTime = '7m'
            serving = '1'
            intro = 'submit reject'
            coverMediaId = $mediaId
            ingredientsJson = @(@{name='veg'; amount='1'})
            stepsJson = @(@{stepNo=1; content='steam'})
            tipsJson = '[]'
            videoJson = @{}
        }
        Call-Api 'user.recipe.submit.for.reject' 'POST' '/api/v1/recipes?action=submit' $rejectBody | Out-Null
        $state.submitRejectId = Find-ReviewIdByKeyword $state.submitRejectTitle
        Save-State $state
        if ($state.submitRejectId) {
            Call-Api 'admin.review.reject' 'PUT' "/api/admin/v1/recipes/$($state.submitRejectId)/review/reject" @{ rejectReason = 'codex reject' } | Out-Null
            Call-Api 'admin.recipe.delete.after.reject' 'DELETE' "/api/admin/v1/recipes/$($state.submitRejectId)" | Out-Null
        }

        $postComment = Call-Api 'community.post.comment.add' 'POST' '/api/v1/posts/46/comments' @{ content = "codex post comment $($state.tag)" }
        if ($postComment -and $postComment.json.data.id) {
            $state.postCommentId = [long]$postComment.json.data.id
            Save-State $state
            Call-Api 'community.comment.delete.post' 'DELETE' "/api/v1/comments/$($state.postCommentId)" | Out-Null
        }

        $recipeComment = Call-Api 'community.recipe.comment.add' 'POST' '/api/v1/recipes/49/comments' @{ content = "codex recipe comment $($state.tag)" }
        if ($recipeComment -and $recipeComment.json.data.id) {
            $state.recipeCommentId = [long]$recipeComment.json.data.id
            Save-State $state
            Call-Api 'community.comment.delete.recipe' 'DELETE' "/api/v1/comments/$($state.recipeCommentId)" | Out-Null
        }

        Call-Api 'follow.add' 'POST' '/api/v1/follow/59' | Out-Null
        Call-Api 'follow.check.after.add' 'GET' '/api/v1/follow/59/check' | Out-Null
        Call-Api 'follow.delete' 'DELETE' '/api/v1/follow/59' | Out-Null
        Call-Api 'follow.check.after.delete' 'GET' '/api/v1/follow/59/check' | Out-Null
    }
}
