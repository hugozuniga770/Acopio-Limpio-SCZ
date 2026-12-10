# 07 · Pruebas

| Campo | Valor |
| :-- | :-- |
| Proyecto | Acopio Limpio SCZ (Innovación & Creación, UPB Santa Cruz) |
| Documento | Pruebas |
| Versión | 1.0 |
| Fecha | 09/12/2026 |
| Responsable | Hugo |

## 1. Pruebas automáticas (16, JUnit 5 + H2)

```bash
./mvnw test
```

| Clase | Prueba | Requisito |
| :-- | :-- | :-- |
| `CalculadoraControladorTest` | `escenarioDeLaPresentacion` | ACO-RF-01 |
| | `horasDeLuzConUnKilowattDeFocos` | ACO-RF-02 |
| | `siAlcanzaParaTodoElDiaMuestraElSobrante` | ACO-RF-02 |
| | `metaMinimaDelPiloto` | ACO-RF-03 |
| | `sinFocosNoCalculaHoras` | ACO-RF-02 |
| | `rechazaValoresFueraDeRango` | ACO-RF-04 |
| `ConexionBaseDeDatosTest` | `direccionInternaDeRenderSinPuerto` | ACO-RT-03 |
| | `direccionDeNeonConPuertoYOpciones` | ACO-RT-03 |
| | `sinDireccionSeQuedaConH2` | ACO-RT-03 |
| `AcopioWebTest` | `laPaginaPrincipalCarga` | ACO-RF-10 |
| | `calcularDevuelveElEscenarioDeLaPresentacion` | ACO-RF-01 |
| | `calcularConDatosMalosDevuelveMensaje` | ACO-RF-04 |
| | `pedirPilotoLoGuardaYSoloSeVeConLaClave` | ACO-RF-06, 07 |
| | `pedidoIncompletoSeRechaza` | ACO-RF-05 |
| | `unRobotQueLlenaElCampoTrampaNoSeGuarda` | ACO-RF-08 |
| | `saludResponde` | ACO-RT-02 |

Resultado del 09/12/2026: **16 de 16 en verde**. Además se probó el `.jar` contra **PostgreSQL 16** real: crea la tabla, guarda dos pedidos y los lista con la clave (sin clave responde 403).

## 2. Prueba manual (antes de la feria)

| Paso | Esperado |
| :-- | :-- |
| Abrir la dirección de Render en el celular | Carga la página; sin cortes a los costados |
| Calculadora con 100 / 50 % / 1,8 kg | 548,1 kWh/mes, Bs 548, 18,3 h de luz |
| Tocar **0,5 kg · meta mínima del piloto** | 152,3 kWh/mes |
| Enviar el formulario vacío | El navegador marca los campos que faltan |
| Enviar un pedido completo | «¡Listo, …!» y aparece en `/admin.html` |
| Escanear el QR impreso con dos celulares | Abre la página publicada |

**Prueba en vivo del 09/12/2026** (<https://acopio-limpio-scz.onrender.com>): la calculadora respondió desde el servidor (0,5 kg → Bs 152 al mes, 5,1 kWh al día), `/api/salud` pasó el chequeo de Render contra la base, y el QR del modo feria se decodificó como `https://acopio-limpio-scz.onrender.com/`.
