FROM node:26.15.1-alpine AS build
WORKDIR /workspace
COPY package.json package-lock.json ./
COPY Frontend/package.json Frontend/package.json
RUN npm ci --ignore-scripts
COPY Frontend Frontend
ARG PRIMEUI_LICENSE=
RUN npm run build -w web -- --define "PRIMEUI_LICENSE='$PRIMEUI_LICENSE'"

FROM nginx:1.30.9-alpine
# The base image is published less often than the patches of its packages.
RUN apk upgrade --no-cache
COPY Frontend/nginx-main.conf /etc/nginx/nginx.conf
COPY Frontend/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /workspace/Frontend/dist/web/browser /usr/share/nginx/html
USER 101:101
EXPOSE 8080
