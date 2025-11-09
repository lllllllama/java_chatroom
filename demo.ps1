# Java Multi-threaded Chatroom Demo Script
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Java Multi-threaded Chatroom Demo" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "Please select the program to run:" -ForegroundColor Green
Write-Host ""
Write-Host "1. Start Server" -ForegroundColor White
Write-Host "2. Start Console Client" -ForegroundColor White
Write-Host "3. Start GUI Client" -ForegroundColor White
Write-Host "4. Run System Test" -ForegroundColor White
Write-Host "5. Exit" -ForegroundColor White
Write-Host ""

$choice = Read-Host "Please enter option (1-5)"

switch ($choice) {
    "1" {
        Write-Host ""
        Write-Host "Starting chat server..." -ForegroundColor Yellow
        java SimpleChatServer
    }
    "2" {
        Write-Host ""
        Write-Host "Starting console client..." -ForegroundColor Yellow
        java SimpleChatClient
    }
    "3" {
        Write-Host ""
        Write-Host "Starting GUI client..." -ForegroundColor Yellow
        java SimpleChatGUI
    }
    "4" {
        Write-Host ""
        Write-Host "Running system test..." -ForegroundColor Yellow
        java TestSystem
    }
    "5" {
        Write-Host ""
        Write-Host "Exiting..." -ForegroundColor Gray
        exit
    }
    default {
        Write-Host ""
        Write-Host "Invalid option, please run again!" -ForegroundColor Red
        Start-Sleep -Seconds 2
    }
}

Write-Host ""
Write-Host "Program ended!" -ForegroundColor Green
Read-Host "Press Enter to exit"