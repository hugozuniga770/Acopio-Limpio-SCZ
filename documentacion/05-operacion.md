# 05 · Operación

| Campo | Valor |
| :-- | :-- |
| Proyecto | Acopio Limpio SCZ (Innovación & Creación, UPB Santa Cruz) |
| Documento | Publicación en Render y qué hacer si algo falla |
| Versión | 1.0 |
| Fecha | 09/12/2026 |
| Responsable | Hugo |

## 1. Requisitos

| Qué | Para qué |
| :-- | :-- |
| Cuenta de Render (entrar con GitHub) | Publicar la página y la base |
| Acceso de Render al repo `Acopio-Limpio-SCZ` | Leer el código (el repo es privado) |
| JDK 17+ (solo si quieren probar en la compu) | `./mvnw spring-boot:run` |

## 2. Publicar (una sola vez)

1. <https://dashboard.render.com> → **New → Blueprint**.
2. Conectar GitHub y dar acceso a **Acopio-Limpio-SCZ**.
3. Elegir el repo → **Deploy Blueprint**. Render lee `render.yaml` y crea `acopio-db` (PostgreSQL gratis) y `acopio-limpio-scz` (servicio web con Docker).
4. Esperar **Live** (5 a 10 minutos la primera vez) y abrir la dirección `https://….onrender.com`.

Después, cada `git push` a `main` publica de nuevo.

## 3. Variables

| Variable | Quién la pone | Para qué |
| :-- | :-- | :-- |
| `DATABASE_URL` | Render (desde `acopio-db`) | Conexión a PostgreSQL |
| `ADMIN_CLAVE` | Render (la genera sola) | Clave de `/admin.html`. Se ve en el servicio → **Environment** |
| `PORT` | Render | Puerto del servidor |
| `ACOPIO_URL` (variable de GitHub Actions) | Ustedes, solo para la feria | Que el robot `despierto.yml` mantenga despierto el servicio |

## 4. Si algo falla

| Síntoma | Causa | Qué hacer |
| :-- | :-- | :-- |
| La página tarda ~1 minuto en abrir | El plan gratis se durmió | Esperar; para la feria, crear `ACOPIO_URL` (README §5) |
| «No pudimos conectar con el servidor» | Se está despertando o se está publicando | Esperar un minuto y probar de nuevo |
| El despliegue falla en `mvn package` | Error de compilación | Ver **Logs** en Render; correr `./mvnw test` en la compu |
| `Failed to execute database script` en los logs | La base no está lista o no hay permiso | Revisar que `acopio-db` diga **Available** y volver a desplegar (**Manual Deploy**) |
| Render dice que ya hay una base gratis | Solo se permite una base gratis por cuenta | Borrar la otra o usar Neon y poner su dirección en `DATABASE_URL` |
| `/admin.html` dice «Clave incorrecta» | Clave mal copiada | Copiarla de nuevo desde **Environment → ADMIN_CLAVE** |

## 5. La base gratis vence

Render borra la base gratis a los **30 días** de creada (avisa y da 14 días más). Antes de eso, bajen el CSV desde `/admin.html`. Para seguir usándola: crear una base en Neon y poner su dirección en `DATABASE_URL` (Environment → editar), sin tocar código.

## 6. Cambiar la ilustración por el render de Canva

1. En Canva, descargar el render como JPG (unos 1600 px de ancho).
2. Guardarlo como `src/main/resources/static/img/render.jpg`.
3. En `index.html`, reemplazar el bloque `<svg …>…</svg>` de la portada por `<img src="img/render.jpg" alt="Render conceptual del biodigestor en un condominio" style="width:100%;border-radius:14px">`.
4. `git push`.
