# Lección 1: pool de conexiones agotado

## La historia

Es noche de ofertas en una tienda de artículos de computación. La tienda va lenta y muchos clientes ven un error. El equipo revisa la CPU: está casi en cero. "El servidor está bien". Y sin embargo, no vende.

Ejecuta los comandos desde la carpeta raíz del repositorio. Si algo falla, revisa [Si algo no funciona](../../README.md#si-algo-no-funciona).

## 1. Levanta la tienda (con el fallo)

Esta parte instala la imagen `rcampos09/lab-rendimiento-pool:1.0-con-fallo`.

```bash
kubectl apply -k lecciones/01-pool-conexiones
kubectl -n lab-rendimiento get pods -w
```

Cuando los cuatro pods estén `1/1 Running`, sal con `Ctrl+C`.

| Qué | Dónde |
|-----|-------|
| Un producto | http://localhost:8088/api/productos/7 |
| Grafana (tablero de la lección) | http://localhost:3300 |
| Prometheus | http://localhost:9099 |

Una petición sola responde en unos 200 ms. **Con un usuario todo parece perfecto.**

## 2. Lanza la carga

Deja Grafana abierto en "Last 5 minutes" y ejecuta:

```bash
docker run --rm -v "${PWD}/lecciones/01-pool-conexiones/gatling:/lab" -v lab-m2:/root/.m2 -w /lab maven:3.9.16-eclipse-temurin-21 mvn -B -q gatling:test
```

La primera vez descarga dependencias y tarda más. La prueba sube hasta 50 peticiones por segundo y dura unos 2 minutos.

El reporte queda en `lecciones/01-pool-conexiones/gatling/target/gatling/`: abre `index.html`. Que el comando termine con error es lo esperado: **la prueba no cumplió sus criterios**.

## 3. Detéctalo en Grafana

Antes de seguir leyendo, responde mirando el tablero:

1. ¿Cuántas peticiones por segundo responde bien? ¿Cuántas entran?
2. ¿Cuántas conexiones hay activas y cuántas peticiones esperan en fila?
3. ¿Cuánto tiempo se retiene cada conexión?
4. ¿Qué dice la CPU?

Mira también el log:

```bash
kubectl -n lab-rendimiento logs deploy/tienda --tail=5
```

<details>
<summary>Ver la explicación</summary>

Cada petición toma una conexión y **no la devuelve mientras espera al servicio de despacho** (200 ms). Con 5 conexiones, el tope es:

`5 conexiones / 0,2 segundos = 25 peticiones por segundo`

![Tablero de Grafana con el fallo](img/grafana-con-fallo.png)

![Reporte de Gatling con el fallo](img/gatling-con-fallo.png)

Entran 50. Las otras 25 hacen fila, y a los 3 segundos se rinden con error 503. En el reporte también pueden aparecer algunos `connection timed out`: peticiones que ni siquiera lograron conectarse. La CPU no sube porque nadie está calculando: todos están esperando.

La regla: **conexiones necesarias = peticiones por segundo × segundos que se retiene cada una** (50 × 0,2 = 10).

</details>

## 4. Infórmalo

Completa con **tus** cifras:

> **Título:** La consulta de productos falla desde ___ peticiones/s por falta de conexiones a la base de datos
> **Impacto:** ___ % de los clientes recibe error; el resto espera ___ segundos.
> **Evidencia:** activas ___ de ___, en fila ___, retención ___ ms, CPU ___ %. (Adjunta el tablero y el reporte.)
> **Cómo reproducirlo:** comando de carga y versión de la imagen.
> **Causa probable:** ___
> **Recomendación:** ___
> **Criterio de aceptación:** p95 menor a 1 s y errores bajo 1 % con 50 peticiones/s.

## 5. Instala el contenedor corregido

Ya detectaste el error. Ahora instala la versión corregida, `rcampos09/lab-rendimiento-pool:1.0-corregido`.

Es el mismo código con un solo cambio: consulta la base, **devuelve la conexión** y recién entonces llama al servicio externo (mira `ProductoController.java`).

```bash
kubectl apply -f lecciones/01-pool-conexiones/k8s/corregido.yaml
kubectl -n lab-rendimiento rollout status deploy/tienda
```

Comprueba que http://localhost:8088/api/productos/7 responde, repite la carga del paso 2 y compara.

<details>
<summary>Ver cómo se ve corregido</summary>

![Tablero de Grafana corregido](img/grafana-corregido.png)

![Reporte de Gatling corregido](img/gatling-corregido.png)

</details>

| Medido en Docker Desktop (kubeadm), MacBook Apple Silicon | Con fallo | Corregido |
|---|---|---|
| Errores | 45 % | 0 % |
| p95 | 3,2 s | 207 ms |
| Peticiones en fila (máximo) | 150 | 0 |
| Retención de la conexión | 200 ms | 0,1 ms |
| CPU de la app | cerca de 1 % | cerca de 1 % |

Tus cifras serán parecidas, no idénticas.

## 6. Para experimentar

Vuelve al fallo (`kubectl apply -f lecciones/01-pool-conexiones/k8s/con-fallo.yaml`) y prueba, de a un cambio en ese archivo:

- `DB_POOL_SIZE: "15"`. ¿Se arregla? ¿Qué pasa si la carga se duplica? ¿Cuántas conexiones admite PostgreSQL (`max_connections`)?
- `replicas: 3`. ¿Cuántas conexiones abre ahora la aplicación en total?

## Repaso

1. ¿Por qué la CPU baja no significa que el sistema esté bien?
2. Con 80 peticiones/s y 100 ms de retención, ¿cuántas conexiones necesitas?
3. ¿Por qué agrandar el pool no es el primer arreglo?

## Al terminar

```bash
kubectl delete namespace lab-rendimiento
```
