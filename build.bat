@echo off
title Build ZERNYX Quick Notes
color 0B

echo ============================================================
echo   ZERNYX QUICK NOTES - BUILD
echo ============================================================
echo.

if not exist "src" (
    echo ERROR: No existe la carpeta src.
    pause
    exit /b
)

if not exist "out" mkdir out

echo Compilando aplicacion...
javac -encoding UTF-8 -d out src\ZernyxQuickNotes.java

if %errorlevel% neq 0 (
    echo.
    echo ERROR: Fallo la compilacion.
    echo Verifica que Java JDK este instalado.
    echo.
    pause
    exit /b
)

echo.
echo Build finalizado correctamente.
echo.
echo Para ejecutar:
echo run.bat
echo.
pause