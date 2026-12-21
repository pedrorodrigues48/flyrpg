@echo off
rem Sobe a API (nesta janela) e as telas (numa janela separada), e abre o navegador
rem quando a API estiver pronta. Para parar: Ctrl+C nas duas janelas.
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

if not exist "%~dp0frontend\node_modules" (
    echo.
    echo   PAROU  -  faltam as dependencias das telas.
    echo   Rode uma vez:  cd frontend  e depois  npm install
    echo.
    exit /b 1
)

rem Se outra API ou outras telas ja estiverem abertas, as novas nao sobem.
for %%P in (8080 5173) do (
    netstat -ano | findstr /R /C:":%%P .*LISTENING" >nul
    if not errorlevel 1 (
        echo.
        echo   PAROU  -  a porta %%P ja esta ocupada, provavelmente por um FlyRPG antigo.
        echo   Feche as janelas onde ele esta rodando ^(ou Ctrl+C nelas^) e rode de novo.
        echo.
        exit /b 1
    )
)

rem As telas (Vite) numa janela separada.
start "FlyRPG - telas" /D "%~dp0frontend" cmd /k npm run dev

rem Abre o navegador sozinho assim que a API comecar a responder na porta 8080.
start "" /b powershell -NoProfile -Command "while ($true) { try { (New-Object Net.Sockets.TcpClient('localhost', 8080)).Close(); break } catch { Start-Sleep -Seconds 2 } }; Start-Process 'http://localhost:5173'"

echo.
echo   Subindo a API. O navegador abre sozinho quando ela estiver pronta:
echo   http://localhost:5173
echo.
rem "clean" recompila tudo: assim a API nunca roda com classes que o VS Code
rem compilou sozinho (sem a opcao -parameters que o Spring precisa).
call "%~dp0mvnw.cmd" -q clean spring-boot:run
