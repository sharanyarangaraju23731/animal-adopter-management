@echo off
setlocal
set ROOT=%~dp0
if "%JAVAFX_PATH%"=="" set JAVAFX_PATH=C:\Users\rssha\Downloads\openjfx-27_windows-x64_bin-sdk\javafx-sdk-27\lib
java --module-path "%JAVAFX_PATH%" --add-modules javafx.controls -cp "%ROOT%bin;%ROOT%lib\ojdbc11.jar" Main
if errorlevel 1 pause
