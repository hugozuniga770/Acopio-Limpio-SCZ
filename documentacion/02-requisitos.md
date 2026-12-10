# 02 · Requisitos

| Campo | Valor |
| :-- | :-- |
| Proyecto | Acopio Limpio SCZ (Innovación & Creación, UPB Santa Cruz) |
| Documento | Requisitos |
| Versión | 1.0 |
| Fecha | 09/12/2026 |
| Responsable | Hugo |

## 1. Requisitos funcionales

| ID | Requisito | Dónde se cumple | Prueba |
| :-- | :-- | :-- | :-- |
| ACO-RF-01 | Con 100 viviendas, 50 % y 1,8 kg la calculadora da 90 kg, 9 m³, 18,27 kWh/día y 548,1 kWh/mes (lámina 8) | `CalculadoraControlador.calcular` | `escenarioDeLaPresentacion`, `calcularDevuelveElEscenarioDeLaPresentacion` |
| ACO-RF-02 | Calcula las horas de luz para los focos de las áreas comunes; si alcanza para 24 h, muestra lo que sobra | `CalculadoraControlador.calcular` | `horasDeLuzConUnKilowattDeFocos`, `siAlcanzaParaTodoElDiaMuestraElSobrante`, `sinFocosNoCalculaHoras` |
| ACO-RF-03 | Permite el escenario de la meta mínima del piloto (0,5 kg → 152,25 kWh/mes) | `index.html` (botones), `CalculadoraControlador` | `metaMinimaDelPiloto` |
| ACO-RF-04 | Rechaza datos fuera de rango con un mensaje claro | `CalculadoraControlador.validar`, `ErroresWeb` | `rechazaValoresFueraDeRango`, `calcularConDatosMalosDevuelveMensaje` |
| ACO-RF-05 | El formulario pide nombre, rol, condominio, WhatsApp y permiso; viviendas y comentario son opcionales | `index.html`, `PilotoControlador.registrar` | `pedidoIncompletoSeRechaza` |
| ACO-RF-06 | El pedido se guarda en la tabla `solicitud_piloto` | `PilotoRepositorio.insertar` | `pedirPilotoLoGuardaYSoloSeVeConLaClave` |
| ACO-RF-07 | Los pedidos solo se ven con la clave `ADMIN_CLAVE` | `PilotoControlador.listar` | `pedirPilotoLoGuardaYSoloSeVeConLaClave` |
| ACO-RF-08 | Un robot que llena el campo trampa no se guarda | `PilotoControlador.registrar` | `unRobotQueLlenaElCampoTrampaNoSeGuarda` |
| ACO-RF-09 | El QR apunta a la dirección publicada y se puede ver en grande o bajar en PNG | `feria.js` | Prueba manual (07 §2) |
| ACO-RF-10 | La página principal carga y dice «Acopio Limpio SCZ» | `static/index.html` | `laPaginaPrincipalCarga` |

## 2. Requisitos técnicos

| ID | Requisito | Dónde se cumple |
| :-- | :-- | :-- |
| ACO-RT-01 | Java 17+ con Spring Boot y JdbcTemplate | `pom.xml` |
| ACO-RT-02 | Funciona en la nube sin servidor local (Render, Docker) | `Dockerfile`, `render.yaml` |
| ACO-RT-03 | Lee la base desde `DATABASE_URL` (Render o Neon); sin ella usa H2 | `ConexionBaseDeDatos` (`ConexionBaseDeDatosTest`) |
| ACO-RT-04 | Todo el SQL usa parámetros `?` | `PilotoRepositorio` |
| ACO-RT-05 | La página se ve bien en celular (desde 360 px) y en laptop | `estilos.css` |
| ACO-RT-06 | Las pruebas corren en cada push | `.github/workflows/pruebas.yml` |
