@echo off
cd server

if not exist paper.jar (
    echo Paper server not found! Run setup-server.bat first.
    cd ..
    exit /b 1
)

echo Starting Paper server...
echo.
java -Xmx2G -Xms1G -jar paper.jar --nogui

cd ..
