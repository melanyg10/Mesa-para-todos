# Frontend de Mesa para todos

La interfaz está hecha con React y Vite. React-Leaflet conecta los componentes de React con Leaflet para dibujar el mapa.

## Desarrollo local

1. Inicia Spring Boot desde la carpeta `demo` con `mvnw.cmd spring-boot:run`.
2. En otra terminal entra a `demo/frontend` y ejecuta `npm install` una vez.
3. Ejecuta `npm run dev` y abre `http://localhost:5173`.

Vite reenvía las rutas `/api` a `http://localhost:8080`, así el frontend usa los mismos endpoints del backend sin configurar CORS para desarrollo.

## Preparar el frontend para Spring Boot

Desde `demo/frontend`, ejecuta `npm run build`. Vite genera los archivos de React en `demo/src/main/resources/static`. Después, Spring Boot sirve la aplicación desde `http://localhost:8080/` y el mismo origen atiende las rutas `/api`.

La compilación de Maven no ejecuta Vite por sí sola; antes de empaquetar el proyecto se debe generar el frontend con `npm run build`.
