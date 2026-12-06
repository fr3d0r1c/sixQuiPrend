# ===== Étape 1 : construire le site =====
FROM node:26-alpine AS build
WORKDIR /app

# d'abord les fichiers de dépendances seuls, même astuce de cache que pour Maven
COPY package.json package-lock.json ./
RUN npm ci               # comme « npm install », mais strict : installe EXACTEMENT le package-lock

COPY . .
RUN npm run build               # produit le dossier dist/

# ===== Étape 2 : servir =====
FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/ /usr/share/nginx/html/
EXPOSE 80