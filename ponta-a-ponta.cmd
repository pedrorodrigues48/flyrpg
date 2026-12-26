@echo off
rem Testes de ponta a ponta: um navegador de verdade (o Edge) usa o FlyRPG inteiro.
rem Sobe um banco so para isso, vazio, que some no fim. O seu banco nao e usado.
rem   ./ponta-a-ponta.cmd           compila e testa
rem   ./ponta-a-ponta.cmd --abrir   so sobe, para olhar em http://localhost:5183
node "%~dp0scripts\ponta-a-ponta.mjs" %*
exit /b %errorlevel%
