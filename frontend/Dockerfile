FROM node:20-alpine AS build
WORKDIR /frontend
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
ARG VITE_API_BASE_URL
ENV VITE_API_BASE_URL=${VITE_API_BASE_URL}
RUN test -n "$VITE_API_BASE_URL" && npm run build

FROM nginx:1.27-alpine
RUN apk add --no-cache curl gettext
COPY nginx.conf.template /usr/local/share/expenseflow/nginx.conf.template
COPY docker-entrypoint.sh /docker-entrypoint.sh
COPY --from=build /frontend/dist /usr/share/nginx/html
ENV PORT=80
EXPOSE 80
HEALTHCHECK --interval=15s --timeout=5s --start-period=10s --retries=5 \
  CMD-SHELL curl -fsS "http://localhost:$PORT/" || exit 1
ENTRYPOINT ["sh", "/docker-entrypoint.sh"]
