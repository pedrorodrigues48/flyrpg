@echo off
rem Roda todos os testes e diz OK ou QUEBROU, mostrando qual teste falhou.
setlocal
cd /d "%~dp0"
rem O VS Code as vezes abre a pasta como d:\ em vez de D:\. O Vitest acha que sao dois lugares, carrega
rem duas copias dele mesmo e todos os testes das telas caem. Aqui a letra do disco fica sempre maiuscula.
for %%L in (A B C D E F G H I J K L M N O P Q R S T U V W X Y Z) do if /i "%CD:~0,1%"=="%%L" cd /d "%%L:%CD:~2%"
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

rem A API testa em dois processos. Se os dois procuram o Docker no mesmo instante, o Windows
rem diz a um deles que o canal nao existe. Com o endereco dado aqui, ele nem precisa procurar.
if not defined DOCKER_HOST set "DOCKER_HOST=npipe:////./pipe/docker_engine"

rem As telas: TypeScript, ESLint e os testes do Vitest (rapidos, vem primeiro).
if not exist "%~dp0frontend\node_modules" (
    echo.
    echo   PAROU  -  faltam as dependencias das telas.
    echo   Rode uma vez:  cd frontend  e depois  npm install
    echo.
    exit /b 1
)

rem A API e as telas rodam ao mesmo tempo. A API vai em segundo plano e, quando
rem termina, grava o resultado (0 = passou) no arquivo FIM_API.
rem "clean" recompila tudo: assim o resultado nunca depende de classes que o
rem VS Code compilou sozinho (sem a opcao -parameters que o Spring precisa).
set "FIM_API=%TEMP%\flyrpg-api.fim"
if exist "%FIM_API%" del "%FIM_API%"
echo Rodando os testes da API e das telas...
start "" /b cmd /v:on /c "call .\mvnw.cmd -B clean test > "%LOG%" 2>&1 & (echo !errorlevel!)>"%FIM_API%""

rem Poucos processos para as telas, para sobrar memoria para a API.
set "VITEST_MAX_WORKERS=4"
set "LOG_TELAS=%TEMP%\flyrpg-telas.log"
pushd frontend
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

:esperar_api
if not exist "%FIM_API%" (
    ping -n 2 127.0.0.1 >nul
    goto esperar_api
)
set "RESULTADO="
set /p RESULTADO=<"%FIM_API%"
rem O arquivo pode existir um instante antes de ter o numero dentro.
if not defined RESULTADO goto esperar_api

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
:telas_ok

rem A ultima linha "Tests run:" do log e o total de todos os testes.
set "RESUMO="
for /f "delims=" %%L in ('findstr /L /C:"Tests run:" "%LOG%"') do set "RESUMO=%%L"
if defined RESUMO set "RESUMO=%RESUMO:[INFO] =%"
if defined RESUMO set "RESUMO=%RESUMO:[ERROR] =%"

if not "%RESULTADO%"=="0" goto api_quebrou
echo.
echo   OK  -  API: %RESUMO%
if not "%RESULTADO_TELAS%"=="0" exit /b 1
echo   OK  -  Telas: %TESTES_TELAS% testes, TypeScript e ESLint sem erros
echo.
exit /b 0

:api_quebrou

echo.
echo   QUEBROU na API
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
