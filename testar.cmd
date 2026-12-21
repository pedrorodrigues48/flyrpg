@echo off
rem Roda todos os testes e diz OK ou QUEBROU, mostrando qual teste falhou.
setlocal
cd /d "%~dp0"
set "LOG=%TEMP%\flyrpg-testes.log"

rem Os testes da API sobem um PostgreSQL de verdade, entao o Docker precisa estar aberto.
docker info >nul 2>&1
if errorlevel 1 (
    echo.
    echo   PAROU  -  o Docker nao esta rodando.
    echo   Abra o Docker Desktop, espere a baleia ficar verde e rode de novo.
    echo.
    exit /b 1
)

echo Rodando os testes...
rem "clean" recompila tudo: assim o resultado nunca depende de classes que o
rem VS Code compilou sozinho (sem a opcao -parameters que o Spring precisa).
call "%~dp0mvnw.cmd" -B clean test > "%LOG%" 2>&1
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
