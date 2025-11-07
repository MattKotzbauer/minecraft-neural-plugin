@echo off
echo Setting up Paper test server...

cd server

if not exist paper.jar (
    echo Downloading Paper 1.21.10...
    powershell -Command "Invoke-WebRequest -Uri 'https://api.papermc.io/v2/projects/paper/versions/1.21.10/builds/105/downloads/paper-1.21.10-105.jar' -OutFile 'paper.jar'"

    if %errorlevel% neq 0 (
        echo Failed to download Paper!
        echo Please download manually from: https://papermc.io/downloads/paper
        exit /b 1
    )

    echo Paper downloaded successfully!
)

if not exist plugins (
    mkdir plugins
)

echo.
echo First-time setup: Starting server to generate files...
echo.
java -Xmx2G -Xms1G -jar paper.jar --nogui

if exist eula.txt (
    echo.
    echo ================================================================
    echo Please edit server\eula.txt and set eula=true
    echo Then run this script again to start the server.
    echo ================================================================
)

cd ..
