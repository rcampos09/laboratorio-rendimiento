# Laboratorio de rendimiento

> Me especializo en que los sistemas no fallen cuando más importa.

Aprende los errores de rendimiento más comunes provocándolos en tu computador: rompes una tienda de artículos de computación, lo ves en Grafana, lo informas y lo corriges.

| # | Lección | Estado |
|---|---------|--------|
| 1 | [Pool de conexiones agotado](lecciones/01-pool-conexiones/README.md) | Disponible |

## Qué necesitas

Solo **Docker Desktop**. No hace falta instalar Java, Maven ni Gatling.

1. Instálalo desde https://www.docker.com/products/docker-desktop/ (en Windows, con WSL 2).
2. En **Settings → Kubernetes**, activa **Enable Kubernetes** y espera a que quede en verde.
3. En **Settings → Resources**, deja al menos 4 GB de memoria.
4. Comprueba: `kubectl config use-context docker-desktop` y `kubectl get nodes` (debe decir `Ready`).

Los puertos 8088, 3300 y 9099 deben estar libres.

Las contraseñas y el acceso abierto a Grafana son **solo para este laboratorio local**. No uses estos archivos en un servidor real.
