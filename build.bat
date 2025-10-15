@echo off
echo Compiling CropInfo Application...

REM Create classes directory if it doesn't exist
if not exist "classes" mkdir classes

REM Compile all Java files
javac -d classes -cp "lib/*;src/main/java" src/main/java/com/cropinfo/*.java

echo Compilation completed.

echo.
echo To run the application, execute:
echo   java -cp "classes;lib/*" com.cropinfo.MainWindow
echo.