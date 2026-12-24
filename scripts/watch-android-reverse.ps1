<#
.SYNOPSIS
Keeps an Android USB reverse mapping alive for local backend development.

.DESCRIPTION
Watches the connected Android device(s) and the local Spring Boot port. Whenever
the backend is reachable and the reverse mapping is missing (for example after
a device reconnect or backend restart), runs:
    adb -s <serial> reverse tcp:8080 tcp:8080

Run this once after connecting the phone. It keeps working while IDEA restarts
the backend. No backend source changes are required. Windows PowerShell 5.1+.

.EXAMPLE
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts\watch-android-reverse.ps1
.EXAMPLE
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts\watch-android-reverse.ps1 -Serial 5d668f13 -Port 8080
#>
[CmdletBinding()]
param(
    [string]$AdbPath = 'D:\HBuilderX\plugins\launcher-tools\tools\adbs\adb.exe',
    [string]$Serial = '',
    [int]$Port = 8080,
    [ValidateRange(1, 60)]
    [int]$PollSeconds = 2,
    [string]$LogPath = (Join-Path $env:TEMP 'miaoji-adb-reverse-watch.log')
)

$ErrorActionPreference = 'Continue'

if (-not (Test-Path -LiteralPath $AdbPath)) {
    $adbCommand = Get-Command adb -ErrorAction SilentlyContinue
    if ($adbCommand) {
        $AdbPath = $adbCommand.Source
    } else {
        throw "adb not found. Pass -AdbPath pointing to adb.exe."
    }
}

$logDirectory = Split-Path -Parent $LogPath
if ($logDirectory -and -not (Test-Path -LiteralPath $logDirectory)) {
    New-Item -ItemType Directory -Path $logDirectory -Force | Out-Null
}

function Write-WatchLog {
    param([string]$Message)
    $line = (Get-Date).ToString('yyyy-MM-dd HH:mm:ss') + ' ' + $Message
    Add-Content -LiteralPath $LogPath -Value $line -Encoding UTF8
    Write-Output $line
}

function Get-ReadyDeviceSerial {
    $lines = @(& $AdbPath devices 2>$null)
    foreach ($line in $lines) {
        if ($line -match '^(\S+)\s+device(\s|$)') {
            $candidate = $Matches[1]
            if (-not $Serial -or $candidate -eq $Serial) {
                return $candidate
            }
        }
    }
    return $null
}

function Test-LocalBackend {
    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $async = $client.BeginConnect('127.0.0.1', $Port, $null, $null)
        if (-not $async.AsyncWaitHandle.WaitOne(700)) {
            return $false
        }
        $client.EndConnect($async)
        return $true
    } catch {
        return $false
    } finally {
        $client.Close()
    }
}

function Test-ReverseMapping {
    param([string]$DeviceSerial)
    $output = @(& $AdbPath -s $DeviceSerial reverse --list 2>$null)
    return (($output -join "`n") -match ('tcp:' + $Port + '\s+tcp:' + $Port + '\b'))
}

# Only one watcher per interactive Windows session. The mutex is released when
# this process exits; a second launch simply reports that one is already active.
$mutex = New-Object -TypeName System.Threading.Mutex -ArgumentList $false, 'Local\MiaojiAdbReverseWatcher'
$ownsMutex = $false
try {
    $ownsMutex = $mutex.WaitOne(0)
} catch [System.Threading.AbandonedMutexException] {
    $ownsMutex = $true
}
if (-not $ownsMutex) {
    Write-Output 'Miaoji ADB reverse watcher is already running.'
    exit 0
}

Write-WatchLog ("Watcher started (pid=$PID, adb=$AdbPath, port=$Port, poll=${PollSeconds}s).")
$lastStatus = ''

try {
    while ($true) {
        $deviceSerial = Get-ReadyDeviceSerial
        if (-not $deviceSerial) {
            $status = 'waiting: no ready Android device'
            if ($status -ne $lastStatus) {
                Write-WatchLog $status
                $lastStatus = $status
            }
            Start-Sleep -Seconds $PollSeconds
            continue
        }

        if (-not (Test-LocalBackend)) {
            $status = "$deviceSerial backend not ready on tcp:$Port"
            if ($status -ne $lastStatus) {
                Write-WatchLog $status
                $lastStatus = $status
            }
            Start-Sleep -Seconds $PollSeconds
            continue
        }

        $mapped = Test-ReverseMapping -DeviceSerial $deviceSerial
        if (-not $mapped) {
            Write-WatchLog "$deviceSerial backend ready; restoring adb reverse tcp:$Port"
            $result = @(& $AdbPath -s $deviceSerial reverse ("tcp:$Port") ("tcp:$Port") 2>&1)
            Start-Sleep -Milliseconds 300
            $mapped = Test-ReverseMapping -DeviceSerial $deviceSerial
            if ($mapped) {
                Write-WatchLog "$deviceSerial mapping restored: tcp:$Port -> tcp:$Port"
            } else {
                Write-WatchLog ("$deviceSerial mapping failed: " + ($result -join ' '))
            }
        }

        $status = "$deviceSerial backend up; reverse mapped=$mapped"
        if ($status -ne $lastStatus) {
            Write-WatchLog $status
            $lastStatus = $status
        }
        Start-Sleep -Seconds $PollSeconds
    }
} finally {
    if ($ownsMutex) {
        $mutex.ReleaseMutex()
    }
    $mutex.Dispose()
}
