
@echo off
title Student Management System

echo ======================================
echo     STUDENT MANAGEMENT SYSTEM
echo ======================================

if not exist mysql-connector-j.jar (
    echo MySQL Connector JAR not found!
    pause
    exit /b
)

javac -cp ".;mysql-connector-j.jar" StudentManagement.java

if errorlevel 1 (
    echo Compilation failed!
    pause
    exit /b
)

java -cp ".;mysql-connector-j.jar" StudentManagement

pause
