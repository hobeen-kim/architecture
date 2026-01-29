FROM node:20-alpine AS build

WORKDIR /app
ARG VITE_KTX_TEST_MODE=false
ENV VITE_KTX_TEST_MODE=$VITE_KTX_TEST_MODE
COPY web-server/package*.json ./
RUN npm ci

COPY web-server/ ./
RUN npm run build

FROM nginx:1.27-alpine

COPY --from=build /app/dist/ /usr/share/nginx/html/
COPY web-server/nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
