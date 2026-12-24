@echo off
rem Keep this window open while developing on a USB Android device.
rem Press Ctrl+C to stop the watcher.
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0watch-android-reverse.ps1"
