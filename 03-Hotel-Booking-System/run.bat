
@echo off
title Hotel Booking Management System

javac HotelBooking.java

if errorlevel 1 (
    echo Compilation Failed!
    pause
    exit /b
)

java HotelBooking
pause
