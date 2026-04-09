@echo off
cd /d "D:\Workspaces\IDEAIU_space\avionics_sim_devide"
PythonUtil.exe -f %1 -o %2 -j %3

ema_run.bat "D:\Workspaces\IDEAIU_space\avionics_sim_devide\%2.em.c" %2 %4
