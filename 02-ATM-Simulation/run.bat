
@echo off
title Advanced ATM Simulation System

echo ======================================
echo       ADVANCED ATM SIMULATION
echo ======================================

if not exist mysql-connector-j.jar (
    echo MySQL Connector JAR not found!
    pause
    exit /b
)

javac -cp ".;mysql-connector-j.jar" ATM.java

if errorlevel 1 (
    echo Compilation failed!
    pause
    exit /b
)

java -cp ".;mysql-connector-j.jar" ATM

pause
