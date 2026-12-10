# 03 · Arquitectura

| Campo | Valor |
| :-- | :-- |
| Proyecto | Acopio Limpio SCZ (Innovación & Creación, UPB Santa Cruz) |
| Documento | Arquitectura |
| Versión | 1.1 |
| Fecha | 10/12/2026 |
| Responsable | Hugo |

## 1. Capas

| Capa | Clases | Qué hace |
| :-- | :-- | :-- |
| Página | `index.html`, `admin.html`, `js/*.js`, `css/*.css` | Lo que ve la persona. Pide datos al servidor con `fetch` |
| Web | `CalculadoraWeb`, `PilotoWeb`, `SaludWeb`, `ErroresWeb` | Las rutas `/api/...`; convierte errores en `{"error": "..."}` |
| Controlador | `CalculadoraControlador`, `PilotoControlador` | Fórmulas, validaciones y la clave del panel |
| Repositorio | `PilotoRepositorio` | SQL con JdbcTemplate |
| Modelo | `Estimacion`, `SolicitudPiloto`, `PedidoRegistrado` | Los datos que viajan (records de Java) |

## 2. Rutas

| Método y ruta | Para qué | Respuesta |
| :-- | :-- | :-- |
| `GET /` | La página | `index.html` |
| `GET /api/calcular?viviendas=&participacion=&kgPorVivienda=&focos=&wattsPorFoco=` | La calculadora | `Estimacion` en JSON |
| `POST /api/pilotos` (JSON) | Guardar un pedido | `201 {"ok": true, "id": n, "codigo": "..."}` (el código sirve para cancelarlo) |
| `GET /api/pilotos` con encabezado `X-Clave` | El panel | Lista de pedidos o `403` |
| `DELETE /api/pilotos/{id}` con `X-Codigo` (quien lo envió) o `X-Clave` (el equipo) | Cancelar o borrar un pedido | `{"ok": true}`, `403` si el código o la clave no sirven, `404` si no existe |
| `GET /api/salud` | Render revisa que esté vivo (y que la base responda) | `{"estado": "ok"}` |

## 3. Base de datos

Tabla `solicitud_piloto` ([`schema.sql`](../src/main/resources/schema.sql)): `id` (identidad), `nombre` VARCHAR(80), `rol` VARCHAR(30), `condominio` VARCHAR(120), `viviendas` INTEGER, `whatsapp` VARCHAR(20), `comentario` VARCHAR(300), `creado_en` TIMESTAMP WITH TIME ZONE, `codigo_hash` VARCHAR(64) (huella SHA-256 del código para cancelar). Se crea sola al arrancar si no existe; si viene de la versión 1.0, `ALTER TABLE ... ADD COLUMN IF NOT EXISTS` le agrega `codigo_hash` sin perder pedidos.

## 4. Flujo

**Calculadora:** la persona mueve un control → `calculadora.js` espera 250 ms → `GET /api/calcular` → `CalculadoraWeb` → `CalculadoraControlador.calcular` → JSON → la página pinta los números y la barra de 24 h.

**Pedido de piloto:** `piloto.js` → `POST /api/pilotos` → `PilotoWeb.registrar` → `PilotoControlador.registrar` (valida) → `PilotoRepositorio.insertar` → PostgreSQL → la página guarda `id` y `codigo` mientras siga abierta.

**Cancelar:** «Cancelar este pedido» → `DELETE /api/pilotos/{id}` con `X-Codigo` → `PilotoControlador.borrar` compara la huella → `PilotoRepositorio.borrar`. En el panel, «Borrar» hace lo mismo con `X-Clave`.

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
| D-08 | Cada pedido trae su propio código para cancelarlo; en la base solo queda su huella | Quien se equivocó lo arregla sin pedirle nada al equipo, y la prueba en vivo borra su pedido sin conocer `ADMIN_CLAVE` |
| D-09 | Pruebas en pirámide 80 / 15 / 5 con etiquetas de JUnit 5 (`@Tag`) | Las unitarias son rápidas y van primero; integración y punta a punta usan PostgreSQL de verdad en GitHub Actions |
| D-10 | Los archivos de la página van con `Cache-Control: no-cache` (el navegador pregunta y recibe 304 si no cambiaron) | Con 1 hora de caché, quien ya había abierto la página seguía viendo la versión vieja después de publicar (pasó con el botón «Cancelar este pedido») |
| D-11 | Las pruebas usan el mismo `application.properties` que Render (sin copia en `src/test`) | Así se prueba la configuración real; la clave de prueba la pone `BaseDePruebas` |
