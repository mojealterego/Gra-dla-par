FROM node:20-alpine
# Punkt 128: obraz jest produkcyjny — bez NODE_ENV=production działałyby
# mocki (billing/age/dev-auth) przy przypadkowym ustawieniu env.
ENV NODE_ENV=production
WORKDIR /app
# Punkt 128: instalacja z lockfile (npm ci), nie dryfujące npm install.
COPY package.json package-lock.json ./
RUN npm ci --omit=dev
COPY src ./src
USER node
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s CMD wget -qO- http://127.0.0.1:8080/health || exit 1
CMD ["node", "src/index.js"]
