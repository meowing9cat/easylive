<#
.SYNOPSIS
    EasyLive chunked upload smoke test (through the gateway on port 7071).

.DESCRIPTION
    Calls the resource endpoints in order:
      1) POST {BaseUrl}/getUploadId   form: fileName, chunks -> data = uploadId
      2) POST {BaseUrl}/uploadChunk   multipart: chunkFile, chunkNo, uploadId
    The token is sent in the request header "token", the file is read from an absolute
    local path and split into chunks of ChunkSizeMB megabytes.

.PARAMETER Token
    Login token of the current user (header name: token). Required.

.PARAMETER FilePath
    Absolute path of the file to upload, e.g. E:\video\demo.mp4. Required.

.PARAMETER ChunkSizeMB
    Size of every chunk in MB, default 5. Must not exceed the server setting
    upload.chunk.size (default 5 MB), otherwise uploadChunk returns an error.

.PARAMETER BaseUrl
    Gateway base url, default http://localhost:7071/file
    (gateway route Path=/file/** + StripPrefix=1 forwards to easylive-cloud-resource:7074).

.PARAMETER SkipUpload
    Only test /getUploadId, do not upload chunks.

.EXAMPLE
    powershell -ExecutionPolicy Bypass -File .\test-file-upload.ps1 -Token "1a2b3c" -FilePath "E:\video\demo.mp4" -ChunkSizeMB 5

.EXAMPLE
    # only test getUploadId with 2 MB chunks
    powershell -ExecutionPolicy Bypass -File .\test-file-upload.ps1 -Token "1a2b3c" -FilePath "E:\video\demo.mp4" -ChunkSizeMB 2 -SkipUpload

.NOTES
    Equivalent curl commands:
      curl -X POST "http://localhost:7071/file/getUploadId" -H "token: xxx" -F "fileName=demo.mp4" -F "chunks=3"
      curl -X POST "http://localhost:7071/file/uploadChunk" -H "token: xxx" -F "chunkFile=@chunk_1.part" -F "chunkNo=1" -F "uploadId=yyy"
#>

param(
    [string]$Token = "26a1c12eea0242f0a4fe67c217881181",
    [string]$FilePath = "E:/media/video_temp/test_video.mp4",
    [double]$ChunkSizeMB = 1,
    [string]$BaseUrl = "http://localhost:7071/file",
    [switch]$SkipUpload
)

$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Net.Http

# ---------------------------------------------------------------- parameters
if ([string]::IsNullOrWhiteSpace($Token)) { throw "Token is required, e.g. -Token 'xxx'" }
if ([string]::IsNullOrWhiteSpace($FilePath)) { throw "FilePath is required, e.g. -FilePath 'E:\video\demo.mp4'" }
if (-not (Test-Path -LiteralPath $FilePath -PathType Leaf)) { throw "File not found: $FilePath" }
if ($ChunkSizeMB -le 0) { throw "ChunkSizeMB must be greater than 0" }
if ($ChunkSizeMB -gt 100) { throw "ChunkSizeMB is too large for this test script (max 100)" }
if ($ChunkSizeMB -gt 5) { Write-Warning "server limit is upload.chunk.size (default 5 MB), larger chunks will be rejected" }

$FilePath = (Resolve-Path -LiteralPath $FilePath).Path
$fileName = [System.IO.Path]::GetFileName($FilePath)
$fileLength = (Get-Item -LiteralPath $FilePath).Length
if ($fileLength -le 0) { throw "File is empty: $FilePath" }

$chunkBytes = [int64][Math]::Round($ChunkSizeMB * 1MB)
$chunks = [int][Math]::Ceiling($fileLength / [double]$chunkBytes)
$BaseUrl = $BaseUrl.TrimEnd("/")

Write-Host ("file      : {0}" -f $FilePath)
Write-Host ("fileName  : {0}" -f $fileName)
Write-Host ("fileSize  : {0} bytes" -f $fileLength)
Write-Host ("chunkSize : {0} MB ({1} bytes)" -f $ChunkSizeMB, $chunkBytes)
Write-Host ("chunks    : {0}" -f $chunks)
Write-Host ("gateway   : {0}" -f $BaseUrl)
Write-Host ""

# ---------------------------------------------------------------- http client
$client = New-Object System.Net.Http.HttpClient
$client.Timeout = [TimeSpan]::FromMinutes(30)
[void]$client.DefaultRequestHeaders.Add("token", $Token)

function Send-PostRequest {
    param(
        [string]$Url,
        [System.Net.Http.HttpContent]$Content,
        [string]$Title
    )
    $response = $null
    try {
        $response = $client.PostAsync($Url, $Content).GetAwaiter().GetResult()
        $body = $response.Content.ReadAsStringAsync().GetAwaiter().GetResult()
        Write-Host ("[{0}] HTTP {1}" -f $Title, [int]$response.StatusCode)
        Write-Host ("    body: {0}" -f $body)
        return $body
    } finally {
        if ($null -ne $Content) { $Content.Dispose() }
        if ($null -ne $response) { $response.Dispose() }
    }
}

function Assert-Success {
    param([string]$Body, [string]$Title)
    $json = $null
    try { $json = $Body | ConvertFrom-Json } catch { throw ("{0}: response is not json -> {1}" -f $Title, $Body) }
    if ($null -eq $json -or $json.status -ne "success") { throw ("{0} failed: {1}" -f $Title, $Body) }
    return $json
}

try {
    # ------------------------------------------------------------ 1. getUploadId
    $form = New-Object "System.Collections.Generic.Dictionary[string,string]"
    $form["fileName"] = $fileName
    $form["chunks"] = [string]$chunks
    $formContent = New-Object System.Net.Http.FormUrlEncodedContent -ArgumentList (,$form)
    $body = Send-PostRequest -Url "$BaseUrl/getUploadId" -Content $formContent -Title "getUploadId"
    $json = Assert-Success -Body $body -Title "getUploadId"
    $uploadId = [string]$json.data
    if ([string]::IsNullOrWhiteSpace($uploadId)) { throw ("getUploadId returned empty uploadId -> {0}" -f $body) }
    Write-Host ("uploadId  : {0}" -f $uploadId)
    Write-Host ""

    if ($SkipUpload) {
        Write-Host "DONE (SkipUpload): only /getUploadId was tested."
        return
    }

    # ------------------------------------------------------------ 2. uploadChunk
    $stream = [System.IO.File]::Open($FilePath, [System.IO.FileMode]::Open, [System.IO.FileAccess]::Read, [System.IO.FileShare]::Read)
    try {
        for ($chunkNo = 1; $chunkNo -le $chunks; $chunkNo++) {
            $offset = [int64]($chunkNo - 1) * $chunkBytes
            $size = [int][Math]::Min($chunkBytes, [int64]($fileLength - $offset))
            $buffer = New-Object byte[] $size
            $stream.Position = $offset
            $readTotal = 0
            while ($readTotal -lt $size) {
                $read = $stream.Read($buffer, $readTotal, $size - $readTotal)
                if ($read -le 0) { throw ("read file failed at offset {0}" -f $offset) }
                $readTotal += $read
            }

            $multipart = New-Object System.Net.Http.MultipartFormDataContent
            $filePart = New-Object System.Net.Http.ByteArrayContent -ArgumentList (,$buffer)
            $filePart.Headers.ContentType = [System.Net.Http.Headers.MediaTypeHeaderValue]::Parse("application/octet-stream")
            [void]$multipart.Add($filePart, "chunkFile", ("chunk_{0}.part" -f $chunkNo))
            [void]$multipart.Add((New-Object System.Net.Http.StringContent -ArgumentList ([string]$chunkNo)), "chunkNo")
            [void]$multipart.Add((New-Object System.Net.Http.StringContent -ArgumentList $uploadId), "uploadId")

            $title = "uploadChunk {0}/{1} ({2} bytes, offset {3})" -f $chunkNo, $chunks, $size, $offset
            $body = Send-PostRequest -Url "$BaseUrl/uploadChunk" -Content $multipart -Title $title
            [void](Assert-Success -Body $body -Title ("uploadChunk " + $chunkNo))
        }
    } finally {
        $stream.Dispose()
    }

    Write-Host ""
    Write-Host ("DONE: uploadId={0}, file={1}, size={2} bytes, chunks={3}, chunkSize={4} bytes" -f $uploadId, $fileName, $fileLength, $chunks, $chunkBytes)
} catch {
    $message = $_.Exception.Message
    $base = $_.Exception.GetBaseException()
    if ($null -ne $base -and $base.Message -ne $message) { $message = "{0} -> {1}" -f $message, $base.Message }
    Write-Host ("ERROR: {0}" -f $message) -ForegroundColor Red
    exit 1
} finally {
    $client.Dispose()
}
