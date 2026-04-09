@echo off

set "original_dir=%CD%"

for %%I in ("%~1") do set "filepath=%%~dpI"
cd /d "%filepath%"

setlocal enabledelayedexpansion
set "filename=%~n1"
set "filename=!filename:.em=!"

op_mkema -m %filename%

set "return_code=%errorlevel%"
if %return_code% neq 0 (
    echo error: %return_code%
    cd /d "%original_dir%"
    exit /b
)

set "suffix=.dev32.i0.em.x"
set "excutable=%filename%%suffix%"
"%excutable%"

endlocal

set "return_code=%errorlevel%"
if %return_code% neq 0 (
    echo error: %return_code%
    cd /d "%original_dir%"
    exit /b
)

set "net_name=%2"
set "des_name=%net_name%-DES-1"

op_runsim -net_name %net_name%  -duration %3 -"ARP Sim Efficiency" "Disabled" -"RIP Sim Efficiency" "Disabled" -noprompt  true
pause