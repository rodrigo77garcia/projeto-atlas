FROM ghcr.io/cirruslabs/flutter:stable AS build

WORKDIR /workspace
COPY pubspec.yaml pubspec.lock ./
RUN flutter pub get
COPY . .
ARG ATLAS_API_BASE_URL=/
RUN flutter build web --release --dart-define=ATLAS_API_BASE_URL=${ATLAS_API_BASE_URL}

FROM nginx:1.27-alpine
COPY --from=build /workspace/build/web /usr/share/nginx/html
COPY infrastructure/nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --retries=5 CMD wget -qO- http://127.0.0.1:8080/health || exit 1
