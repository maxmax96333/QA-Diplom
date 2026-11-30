FROM node:18-alpine
WORKDIR /app
COPY package*.json ./
RUN npm install --omit=dev
COPY app.js data.json ./
EXPOSE 9999
CMD ["npm", "start"]
