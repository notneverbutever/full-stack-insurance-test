# Build stage: production Angular bundle
FROM node:24-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npx ng build

# Runtime stage: nginx serves the app and proxies /api to the backend
FROM nginx:1.29-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/northgate-frontend/browser /usr/share/nginx/html
EXPOSE 80
