@echo off
echo Installing plugin to test server...

if not exist build\libs\minecraft-neural-plugin-1.0-SNAPSHOT.jar (
    echo Plugin JAR not found! Run build.bat first.
    exit /b 1
)

if not exist server\plugins (
    mkdir server\plugins
)

copy /Y build\libs\minecraft-neural-plugin-1.0-SNAPSHOT.jar server\plugins\
if %errorlevel% neq 0 (
    echo Failed to copy plugin!
    exit /b 1
)

echo Plugin installed successfully!
echo Location: server\plugins\minecraft-neural-plugin-1.0-SNAPSHOT.jar
