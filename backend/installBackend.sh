#!/usr/bin/env sh
set -eu

BACKEND_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
cd "$BACKEND_DIR"
npm install

for service in user-service project-service task-service chat-service notification-service; do
  (
    cd "$BACKEND_DIR/$service"
    npm install
    npx tsc --noCheck --rootDir src --outDir dist
  )
done

echo "Backend dependencies installed and built. Run start.bat from the repository root."
