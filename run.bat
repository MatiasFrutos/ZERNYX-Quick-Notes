@echo off
title ZERNYX Quick Notes
color 0B

echo ============================================================
echo   ZERNYX QUICK NOTES
echo ============================================================
echo.

if not exist "out\ZernyxQuickNotes.class" (
    echo No se encontro la aplicacion compilada.
    echo Ejecutando build.bat primero...
    call build.bat
)

echo Iniciando aplicacion...
java -cp out ZernyxQuickNotes

pause