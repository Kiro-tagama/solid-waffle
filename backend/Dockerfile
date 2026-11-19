FROM node:22-bookworm-slim

WORKDIR /app

COPY package.json ./
RUN npm install --omit=dev

COPY . .

RUN set -eu; \
    for service in user-service project-service task-service chat-service notification-service; do \
      cd "/app/$service"; \
      npm install; \
      npx tsc --noCheck --rootDir src --outDir dist; \
    done

EXPOSE 5001 5002 5003 5004 5005

CMD ["./node_modules/.bin/pm2-runtime", "ecosystem.config.cjs"]
