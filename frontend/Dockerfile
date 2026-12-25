# Etape 1 : Node installe les dependances, lance les tests et construit le site
FROM node:24-alpine AS construction
WORKDIR /app
# Copies en premier : tant qu'ils ne changent pas, Docker garde les dependances deja installees
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY . .
RUN npm test -- --no-watch --no-progress
RUN npm run build

# Etape 2 : l'image finale contient seulement Nginx et le site construit, sans Node
FROM nginx:1.30-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=construction /app/dist/frontend/browser /usr/share/nginx/html
EXPOSE 80
