FROM node:26.15.1-alpine AS build
WORKDIR /workspace
COPY package.json package-lock.json ./
COPY Frontend/package.json Frontend/package.json
RUN npm ci
COPY Frontend Frontend
ARG PRIMEUI_LICENSE=
RUN npm run build -w web -- --define "PRIMEUI_LICENSE='$PRIMEUI_LICENSE'"

FROM nginx:alpine
COPY Frontend/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /workspace/Frontend/dist/web/browser /usr/share/nginx/html
EXPOSE 80