# 08 · Registro de cambios

| Campo | Valor |
| :-- | :-- |
| Proyecto | Acopio Limpio SCZ (Innovación & Creación, UPB Santa Cruz) |
| Documento | Registro de cambios |
| Versión | 1.1 |
| Fecha | 10/12/2026 |
| Responsable | Hugo |

| ID | Fecha | Qué cambia | Motivo | Afecta |
| :-- | :-- | :-- | :-- | :-- |
| C-01 | 09/12/2026 | Versión 1.0: página con el estilo del Canva, calculadora en Java, formulario de piloto en PostgreSQL, QR y modo feria, panel con clave, 16 pruebas, Render y documentación 01 a 10 | MVP de la Entrega 2 para la feria | Todo el repositorio |
| C-02 | 09/12/2026 | Publicado en Render (<https://acopio-limpio-scz.onrender.com>). El botón verde de los formularios pasa a lima en modo oscuro | En modo oscuro «Enviar pedido» y «Ver pedidos» casi no se veían | `estilos.css`, README |
| C-03 | 10/12/2026 | Versión 1.1: 65 pruebas en pirámide 80 / 15 / 5 (52 unitarias, 10 de integración, 3 de punta a punta) en GitHub Actions con PostgreSQL; prueba en vivo después de cada publicación; botón «Cancelar este pedido» con código propio; «Borrar» en el panel; columna `codigo_hash` | Hugo pidió al menos 50 pruebas estilo pirámide y que los registros de prueba se borren | `controlador/`, `repositorio/`, `web/`, `static/`, `schema.sql`, `src/test/`, `.github/workflows/`, documentación |
| C-04 | 10/12/2026 | Los archivos de la página se revisan en cada visita (`no-cache` + 304) en vez de guardarse 1 hora; si la calculadora recibe un dato fuera de rango, los números anteriores se apagan hasta corregirlo; las pruebas usan el `application.properties` real | Probando en Chrome, la página publicada seguía mostrando la versión anterior (sin «Cancelar este pedido») y con 99999 viviendas quedaban a la vista los números viejos | `application.properties`, `calculadora.js`, `estilos.css`, `BaseDePruebas`, `RecorridoCompletoTest` |
