@echo off
setlocal
pushd "%~dp0"

call npm install
if errorlevel 1 exit /b 1

for %%s in (user-service project-service task-service chat-service notification-service) do (
    pushd "%%s"
    call npm install
    if errorlevel 1 exit /b 1
    call npx tsc --noCheck --rootDir src --outDir dist
    if errorlevel 1 exit /b 1
    popd
)

popd
echo Backend dependencies installed and built. Run start.bat from the repository root.
