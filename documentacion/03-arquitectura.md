# 03 · Arquitectura

| Campo | Valor |
| :-- | :-- |
| Proyecto | Acopio Limpio SCZ (Innovación & Creación, UPB Santa Cruz) |
| Documento | Arquitectura |
| Versión | 1.0 |
| Fecha | 09/12/2026 |
| Responsable | Hugo |

## 1. Capas

| Capa | Clases | Qué hace |
| :-- | :-- | :-- |
| Página | `index.html`, `admin.html`, `js/*.js`, `css/*.css` | Lo que ve la persona. Pide datos al servidor con `fetch` |
| Web | `CalculadoraWeb`, `PilotoWeb`, `SaludWeb`, `ErroresWeb` | Las rutas `/api/...`; convierte errores en `{"error": "..."}` |
| Controlador | `CalculadoraControlador`, `PilotoControlador` | Fórmulas, validaciones y la clave del panel |
| Repositorio | `PilotoRepositorio` | SQL con JdbcTemplate |
| Modelo | `Estimacion`, `SolicitudPiloto` | Los datos que viajan (records de Java) |

## 2. Rutas

| Método y ruta | Para qué | Respuesta |
| :-- | :-- | :-- |
| `GET /` | La página | `index.html` |
| `GET /api/calcular?viviendas=&participacion=&kgPorVivienda=&focos=&wattsPorFoco=` | La calculadora | `Estimacion` en JSON |
| `POST /api/pilotos` (JSON) | Guardar un pedido | `201 {"ok": true, "id": n}` |
| `GET /api/pilotos` con encabezado `X-Clave` | El panel | Lista de pedidos o `403` |
| `GET /api/salud` | Render revisa que esté vivo (y que la base responda) | `{"estado": "ok"}` |

## 3. Base de datos

Tabla `solicitud_piloto` ([`schema.sql`](../src/main/resources/schema.sql)): `id` (identidad), `nombre` VARCHAR(80), `rol` VARCHAR(30), `condominio` VARCHAR(120), `viviendas` INTEGER, `whatsapp` VARCHAR(20), `comentario` VARCHAR(300), `creado_en` TIMESTAMP WITH TIME ZONE. Se crea sola al arrancar si no existe.

## 4. Flujo

**Calculadora:** la persona mueve un control → `calculadora.js` espera 250 ms → `GET /api/calcular` → `CalculadoraWeb` → `CalculadoraControlador.calcular` → JSON → la página pinta los números y la barra de 24 h.

**Pedido de piloto:** `piloto.js` → `POST /api/pilotos` → `PilotoWeb.registrar` → `PilotoControlador.registrar` (valida) → `PilotoRepositorio.insertar` → PostgreSQL.

## 5. Decisiones

| ID | Decisión | Por qué |
| :-- | :-- | :-- |
| D-01 | Java con Spring Boot y JdbcTemplate | Es lo que ya usamos en Programación II; el cálculo y los registros quedan en el servidor |
| D-02 | Las fórmulas solo en `CalculadoraControlador` | Un solo lugar para cambiar un factor; la página no repite cuentas |
| D-03 | PostgreSQL de Render creado por `render.yaml` | Se crea con un clic, sin otra cuenta |
| D-04 | La base gratis de Render vence a los 30 días | Alcanza para la feria. Para guardarla más tiempo: base en Neon y su dirección en `DATABASE_URL` (como el Sistema Farmacia) |
| D-05 | Plan gratis + robot `despierto.yml` | El plan gratis se duerme a los 15 minutos; el robot lo mantiene despierto solo durante la feria |
| D-06 | El QR se dibuja en el navegador con la dirección real | Si Render cambia el nombre, el QR sigue bien sin tocar nada |
| D-07 | Ilustración SVG propia en la portada | Los renders de Canva no se pudieron descargar desde el entorno de trabajo; se puede reemplazar por el render (05 §6) |
