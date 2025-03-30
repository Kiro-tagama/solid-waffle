@echo off
setlocal enabledelayedexpansion

:: Define the list of services
set services=user-service project-service task-service chat-service notification-service api-gateway

for %%s in (%services%) do (
    if exist "%%s" (
        echo Configuring %%s...
        cd %%s

        call npm init -y
        call npm install typescript ts-node express body-parser cors dotenv 
        call npm install --save-dev @types/node @types/express @types/cors nodemon

        if not exist tsconfig.json (
            call npx tsc --init
        )

        cd ..
    ) else (
        echo Directory backend\%%s not found!
    )
)

endlocal
echo Done!
