@echo off
pushd "%~dp0"
docker compose -f backend\docker-compose.yml up --build -d
if errorlevel 1 exit /b 1
echo Solid Waffle backend started behind Nginx on port 5000.
popd
