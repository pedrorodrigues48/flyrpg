@echo off
rem Sobe a API em http://localhost:8080 (Swagger em /swagger-ui.html). Ctrl+C para parar.
setlocal
cd /d "%~dp0"

rem O banco roda no Docker, entao o Docker precisa estar aberto.
docker info >nul 2>&1
if errorlevel 1 (
    echo.
    echo   PAROU  -  o Docker nao esta rodando.
    echo   Abra o Docker Desktop, espere a baleia ficar verde e rode de novo.
    echo.
    exit /b 1
)

rem Se outra API ja estiver aberta, a nova nao sobe e o navegador continua
rem falando com a velha.
netstat -ano | findstr /R /C:":8080 .*LISTENING" >nul
if not errorlevel 1 (
    echo.
    echo   PAROU  -  a porta 8080 ja esta ocupada, provavelmente por uma API antiga.
    echo   Feche o terminal onde ela esta rodando ^(ou Ctrl+C nele^) e rode de novo.
    echo.
    exit /b 1
)

rem "clean" recompila tudo: assim a API nunca roda com classes que o VS Code
rem compilou sozinho (sem a opcao -parameters que o Spring precisa).
call "%~dp0mvnw.cmd" -q clean spring-boot:run
