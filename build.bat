@echo off
echo Building NeuralPlugin...
call gradle build
if %errorlevel% neq 0 (
    echo Build failed!
    exit /b %errorlevel%
)
echo Build successful!
echo JAR location: build\libs\minecraft-neural-plugin-1.0-SNAPSHOT.jar
