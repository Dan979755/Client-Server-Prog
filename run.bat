@echo off
chcp 65001 > nul
rem ================================================================
rem  Запуск SmartBus. Перед первым запуском поправьте 3 строки ниже
rem  под PostgreSQL на этом компьютере (DBeaver: правый клик по
rem  подключению -> Edit Connection).
rem ================================================================
set DB_URL=jdbc:postgresql://localhost:5432/SmartBus
set DB_USERNAME=postgres
set DB_PASSWORD=postgres

cd /d "%~dp0"
java -version
if errorlevel 1 (
    echo Java не найдена. Установите JDK 17+ и повторите.
    pause
    exit /b 1
)
call mvnw.cmd -DskipTests clean spring-boot:run
pause
