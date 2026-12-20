@echo off
rem Roda todos os testes e diz OK ou QUEBROU, mostrando qual teste falhou.
setlocal
cd /d "%~dp0"
if not exist target mkdir target
set "LOG=target\testes.log"

echo Rodando os testes...
call "%~dp0mvnw.cmd" -B test > "%LOG%" 2>&1
set "RESULTADO=%ERRORLEVEL%"

rem A ultima linha "Tests run:" do log e o total de todos os testes.
set "RESUMO="
for /f "delims=" %%L in ('findstr /L /C:"Tests run:" "%LOG%"') do set "RESUMO=%%L"
if defined RESUMO set "RESUMO=%RESUMO:[INFO] =%"
if defined RESUMO set "RESUMO=%RESUMO:[ERROR] =%"

if "%RESULTADO%"=="0" (
    echo.
    echo   OK  -  %RESUMO%
    echo.
    exit /b 0
)

echo.
echo   QUEBROU
echo.
rem Testes que falharam:
findstr /B /L /C:"[ERROR]   " "%LOG%"
rem Erros de compilacao:
findstr /L /C:".java:[" "%LOG%"
echo.
if defined RESUMO echo   %RESUMO%
echo   Log completo: %LOG%
echo.
exit /b 1
