# 07 · Pruebas

| Campo | Valor |
| :-- | :-- |
| Proyecto | Acopio Limpio SCZ (Innovación & Creación, UPB Santa Cruz) |
| Documento | Pruebas |
| Versión | 1.1 |
| Fecha | 09/12/2026 |
| Responsable | Hugo |

## 1. Pirámide 80 / 15 / 5

Como con pytest en nuestros proyectos de Python, pero en Java con **JUnit 5**. Cada prueba lleva una etiqueta (`@Tag`), igual que un *marker* de pytest:

| Piso | Etiqueta | Cuántas | % | Qué prueba | Base |
| :-- | :-- | --: | --: | :-- | :-- |
| Unitarias | `unitaria` | 52 | 80 % | Fórmulas, validaciones, clave y borrado, sin servidor ni base | Ninguna (repositorio falso en memoria) |
| Integración | `integracion` | 10 | 15 % | Spring completo + base: tabla, SQL, rutas `/api` | **PostgreSQL** en GitHub Actions; H2 en la compu |
| De punta a punta | `e2e` | 3 | 5 % | Servidor de verdad en un puerto y pedidos HTTP reales, como el navegador | PostgreSQL en GitHub Actions |
| **Total** | | **65** | 100 % | | |
| En vivo (aparte) | `en-vivo` | 3 | — | La página publicada en Render | La base de Render |

```bash
./mvnw test                          # las 65 (sin las en vivo)
./mvnw test -Dpruebas=unitaria       # solo las 52 unitarias
./mvnw test -Dpruebas=integracion    # solo las 10 de integración
./mvnw test -Dpruebas=e2e            # solo las 3 de punta a punta
ACOPIO_URL=https://acopio-limpio-scz.onrender.com ./mvnw test -Dpruebas=en-vivo -Dpruebas.excluir=ninguna
```

Para correr integración y e2e contra PostgreSQL en la compu: `PRUEBAS_DATABASE_URL=postgresql://usuario:clave@localhost:5432/base`.

## 2. GitHub Actions

| Robot | Cuándo | Qué hace |
| :-- | :-- | :-- |
| [`pruebas.yml`](../.github/workflows/pruebas.yml) | Cada push y Pull Request a `main` | Tres trabajos en orden: **1 · Unitarias** (y revisa la sintaxis de los JavaScript) → **2 · Integración** con un PostgreSQL 18 → **3 · De punta a punta** con PostgreSQL. Si un piso falla, no sigue |
| [`en-vivo.yml`](../.github/workflows/en-vivo.yml) | Después de que pasan las Pruebas en `main`, a mano y cada día a las 08:00 | Despierta Render y corre las 3 pruebas en vivo. El pedido de prueba se borra solo con su código |
| [`despierto.yml`](../.github/workflows/despierto.yml) | Cada 10 min si existe `ACOPIO_URL` | Mantiene despierto Render durante la feria |

## 3. Lista de pruebas

### Unitarias (52)

| Clase | Pruebas | Requisitos |
| :-- | :-- | :-- |
| `unitarias/CalculadoraControladorTest` (22) | Cada paso de la lámina 8 (50 hogares, 90 kg, 9 m³, 18,27 kWh/día, 548,1 kWh/mes, Bs 548, 1 kW de focos, 18,27 h), sobrante cuando alcanza 24 h, meta de 0,5 kg (152,25 kWh/mes), sin focos, sin participación, 100 % de participación, proporcionalidad, devuelve lo recibido, redondeo, límites aceptados, rechazo de viviendas, participación, kg (incluido NaN), focos y watts fuera de rango, factores de la Entrega 2 | ACO-RF-01 a 04 |
| `unitarias/PilotoControladorTest` (26) | Pedido válido, limpieza de espacios, nombre obligatorio y de 80 como máximo, rol de la lista y los cuatro roles, condominio obligatorio, viviendas opcionales y en rango, comentario de 300 como máximo y vacío como nulo, permiso obligatorio, campo trampa, pedido nulo, WhatsApp (solo números, con +591, sin letras, de 7 a 15 dígitos, obligatorio), lista con y sin clave, sin clave configurada, código distinto y de 32 caracteres, cancelar con el código, otro código no sirve, el equipo borra con la clave y un pedido inexistente avisa | ACO-RF-05 a 08, 11 |
| `unitarias/ConexionBaseDeDatosTest` (4) | Dirección interna de Render, dirección de Neon, sin dirección usa H2, dirección mal escrita avisa claro | ACO-RT-03 |

### Integración (10) · `integracion/AcopioIntegracionTest`

`laTablaTieneTodasSusColumnas`, `elRepositorioGuardaYLeeUnPedidoConSuFecha`, `laListaVaDelMasNuevoAlMasViejo`, `borrarQuitaSoloEsaFila`, `enLaBaseSeGuardaLaHuellaYNoElCodigo`, `apiCalcularDevuelveElEscenarioDeLaLamina8`, `apiCalcularConDatosMalosRespondeConMensaje`, `apiPilotosGuardaListaConClaveYBorraConCodigo`, `apiPilotosRechazaDatosMalosSinGuardar`, `laSaludYLasPaginasResponden`.

### De punta a punta (3) · `e2e/RecorridoCompletoTest`

| Prueba | Recorrido |
| :-- | :-- |
| `unVisitanteCalculaPideUnPilotoYLoCancela` | Abre la página → calcula 548,1 kWh/mes → envía un pedido → lo cancela con su código → la base queda vacía |
| `elEquipoVeLosPedidosEnElPanelYLosBorra` | Abre el panel → con clave falsa no ve nada → con la clave ve los dos pedidos → los borra |
| `todosLosArchivosQueUsanLasPaginasExisten` | Lee `index.html` y `admin.html` y pide cada CSS, JS e imagen que usan: todos responden 200, con `Cache-Control: no-cache`, y 304 si no cambiaron (así nadie se queda con una versión vieja después de publicar) |

### En vivo (3) · `envivo/PruebaEnVivoTest`

`laPaginaYLaSaludResponden`, `laCalculadoraDaLasCifrasDeLaLamina8`, `unPedidoDePruebaSeGuardaEnLaBaseYSeBorra`.

## 4. Resultados

| Fecha | Dónde | Resultado |
| :-- | :-- | :-- |
| 09/12/2026 | Compu, H2 | 65 de 65 en verde |
| 09/12/2026 | Compu, PostgreSQL 16, por piso | 52 + 10 + 3 en verde; además la columna nueva `codigo_hash` se agregó sola a una tabla de la versión 1.0 |
| 09/12/2026 | Compu, en vivo contra el `.jar` con PostgreSQL | 3 de 3 en verde; el pedido de prueba quedó borrado |

Los resultados de GitHub Actions y de Render están en la pestaña **Actions** del repositorio.

## 5. Prueba manual (antes de la feria)

| Paso | Esperado |
| :-- | :-- |
| Abrir la página en el celular | Carga sin cortes a los costados |
| Calculadora con 100 / 50 % / 1,8 kg | 548,1 kWh/mes, Bs 548, 18,3 h de luz |
| Tocar **0,5 kg · meta mínima del piloto** | 152,3 kWh/mes |
| Enviar el formulario vacío | El navegador marca los campos que faltan |
| Enviar un pedido y tocar **Cancelar este pedido** | «Pedido cancelado» y no aparece en `/admin.html` |
| En `/admin.html`, **Borrar** → **¿Seguro?** | El pedido desaparece de la lista |
| Escanear el QR impreso con dos celulares | Abre la página publicada |
