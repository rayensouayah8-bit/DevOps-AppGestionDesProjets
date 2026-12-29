# Node 24 : Angular 22 n'accepte pas Node 20 (version de l'enonce)
FROM node:24-alpine
WORKDIR /app
ENV NG_CLI_ANALYTICS=false
COPY package*.json ./
RUN npm ci
COPY . .
EXPOSE 4200
CMD ["npx", "ng", "serve", "--host", "0.0.0.0", "--port", "4200"]
