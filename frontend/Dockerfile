# Interface Angular du CAR-HMS : construction avec Node, service par nginx (qui relaie /api vers le backend).
FROM node:22-alpine AS construction
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY . .
RUN npx ng build --configuration production

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=construction /app/dist/frontend/browser /usr/share/nginx/html
EXPOSE 80
