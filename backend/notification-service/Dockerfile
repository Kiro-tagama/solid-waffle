# Usar imagem oficial do Node.js com TypeScript
FROM node:22-alpine

# Definir diretório de trabalho
WORKDIR /app

# Copiar o package.json e instalar dependências
COPY package*.json ./
RUN npm install

# Copiar os arquivos de código
COPY . .

# Rodar o TypeScript com ts-node
CMD ["npx", "ts-node", "src/app.ts"]
