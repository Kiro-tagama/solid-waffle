# for service in user-service project-service task-service chat-service notification-service; do
#     echo "Instalando dependências para o serviço $service..."
#     cd backend/$service
#     npm install
#     cd ../..
# done

# echo "Instalação concluída."

echo "Run Backend in docker"

cd backend
docker compose up -d
cd ..

echo "Backend Started"