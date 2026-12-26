# Laboratorio de rendimiento

> Me especializo en que los sistemas no fallen cuando más importa.

Aprende los errores de rendimiento más comunes provocándolos en tu computador: rompes una tienda de artículos de computación, lo ves en Grafana, lo informas y lo corriges.

| # | Lección | Estado |
|---|---------|--------|
| 1 | [Pool de conexiones agotado](lecciones/01-pool-conexiones/README.md) | Disponible |

## Descarga el laboratorio

```bash
git clone https://github.com/rcampos09/laboratorio-rendimiento.git
cd laboratorio-rendimiento
```

Todos los comandos se ejecutan desde esta carpeta. En Windows usa PowerShell.

## Qué necesitas

Solo **Docker Desktop**. No hace falta instalar Java, Maven ni Gatling.

1. Instálalo desde https://www.docker.com/products/docker-desktop/ (en Windows, con WSL 2).
2. En **Kubernetes**, activa el clúster, elige el tipo **kubeadm** (con `kind` tuvimos problemas de red) y espera a que diga **Kubernetes running**.
3. En **Settings → Resources**, deja al menos 4 GB de memoria.
4. Comprueba: `kubectl config use-context docker-desktop` y `kubectl get nodes` (debe decir `Ready`).

Los puertos 8088, 3300 y 9099 deben estar libres.

## Si algo no funciona

| Síntoma | Qué hacer |
|---------|-----------|
| Los pods corren, pero `localhost:8088` no responde | Espera un par de minutos. Luego mira `kubectl -n lab-rendimiento get svc`: la columna `EXTERNAL-IP` debe decir `localhost` |
| `EXTERNAL-IP` queda en `<pending>` | Otro programa o un clúster anterior ocupa el puerto. Cierra Docker Desktop por completo (**Quit Docker Desktop**, no solo la ventana) y ábrelo de nuevo |
| Cambiaste de `kind` a `kubeadm` y sigue en `<pending>` | Pueden quedar contenedores ocultos del clúster anterior. Actívalos en **Settings → Kubernetes → Show system containers**, ve a **Containers** y elimina los que empiezan con `kindccm-` |
| La carga falla entera (100 % de errores) | La tienda no está accesible: comprueba http://localhost:8088/api/productos/7 antes de lanzar la prueba |
| Un pod no arranca | `kubectl -n lab-rendimiento describe pod <nombre>` y revisa que Docker tenga al menos 4 GB |

Las contraseñas y el acceso abierto a Grafana son **solo para este laboratorio local**. No uses estos archivos en un servidor real.
