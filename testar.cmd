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

rem As telas: TypeScript, ESLint e os testes do Vitest (rapidos, vem primeiro).
if not exist "%~dp0frontend\node_modules" (
    echo.
    echo   PAROU  -  faltam as dependencias das telas.
    echo   Rode uma vez:  cd frontend  e depois  npm install
    echo.
    exit /b 1
)
echo Conferindo as telas...
set "LOG_TELAS=%TEMP%\flyrpg-telas.log"
pushd "%~dp0frontend"
call npm run conferir > "%LOG_TELAS%" 2>&1
set "RESULTADO_TELAS=%ERRORLEVEL%"
popd
set "RESUMO_TELAS="
set "TESTES_TELAS="
for /f "delims=" %%L in ('findstr /R /C:"Tests  *[0-9]" "%LOG_TELAS%"') do set "RESUMO_TELAS=%%L"
for /f "tokens=2" %%N in ('findstr /R /C:"Tests  *[0-9]" "%LOG_TELAS%"') do set "TESTES_TELAS=%%N"
rem O resumo de falha tem "|" ("1 failed | 17 passed"), que o cmd leria como pipe.
if defined RESUMO_TELAS set "RESUMO_TELAS=%RESUMO_TELAS:|=,%"
rem Aqui vai com goto, nao com bloco ( ): o resumo "Tests 18 passed (18)" tem
rem parenteses, e dentro de um bloco o ")" dele fecharia o bloco antes da hora.
if "%RESULTADO_TELAS%"=="0" goto telas_ok
echo.
echo   QUEBROU nas telas
echo.
rem Erros do TypeScript e do ESLint, e os testes que falharam:
findstr /R /C:"error" /C:"FAIL" /C:"AssertionError" /C:"Expected" "%LOG_TELAS%"
echo.
if defined RESUMO_TELAS echo   %RESUMO_TELAS%
echo   Log completo: %LOG_TELAS%
echo.
exit /b 1
:telas_ok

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
    echo   OK  -  Telas: %TESTES_TELAS% testes, TypeScript e ESLint sem erros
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
