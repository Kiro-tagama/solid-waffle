# Loop para configurar cada serviço dentro do diretório backend
for service in user-service project-service task-service chat-service notification-service api-gateway; do
    # Navega até o diretório do serviço
    if [ -d "$service" ]; then
        echo "Configurando $service..."
        cd $service
        
        # npm init -y
        # npm install typescript ts-node express body-parser cors dotenv 
        # npm install --save-dev @types/node @types/express @types/cors nodemon

        npm i

        if [ ! -f "tsconfig.json" ]; then
            npx tsc --init
        fi
        
        # Volta para a pasta anterior
        cd - > /dev/null
    else
        echo "Diretório backend/$service não encontrado!"
    fi
done
