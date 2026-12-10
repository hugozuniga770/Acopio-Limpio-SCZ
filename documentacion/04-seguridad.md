# 04 · Seguridad

| Campo | Valor |
| :-- | :-- |
| Proyecto | Acopio Limpio SCZ (Innovación & Creación, UPB Santa Cruz) |
| Documento | Seguridad |
| Versión | 1.1 |
| Fecha | 10/12/2026 |
| Responsable | Hugo |

| Riesgo | Qué hicimos | Dónde |
| :-- | :-- | :-- |
| Datos mal escritos | El servidor valida todo otra vez (largo, rango, rol de la lista, WhatsApp de 7 a 15 dígitos, permiso marcado) | `PilotoControlador`, `CalculadoraControlador` |
| Inyección SQL | Todo el SQL usa `?` con parámetros, nunca texto pegado | `PilotoRepositorio` |
| Ver los WhatsApp de otros | La lista solo sale con la clave `ADMIN_CLAVE` (generada por Render, comparada en tiempo constante) | `PilotoControlador.claveCorrecta` |
| Robots que llenan el formulario | Campo trampa invisible `sitio`: si viene lleno no se guarda | `PilotoControlador.registrar` |
| Que alguien borre pedidos ajenos | Borrar pide el código de ese pedido (128 bits al azar, solo lo recibe quien lo envió) o la clave del equipo. En la base se guarda solo la huella SHA-256 del código, así que ni viendo la base se puede cancelar | `PilotoControlador.borrar`, `PilotoControlador.huella` |
| Texto malicioso en el panel | El panel escribe los datos con `textContent`, nunca como HTML | `admin.js` |
| Base abierta a internet | `ipAllowList: []`: solo el servicio de Render entra a la base | `render.yaml` |
| Contraseñas en el código | No hay: la base y la clave vienen de variables de Render | `application.properties`, `render.yaml` |

**Datos personales:** se guardan nombre, condominio y WhatsApp solo para coordinar el piloto, con permiso explícito (casilla). No se comparten. Quien se equivocó puede cancelar su pedido al toque; el equipo puede borrar cualquiera desde el panel. Al terminar el proyecto, borrar la base en Render.

**Pruebas en vivo:** la prueba automática de la página publicada usa datos falsos («Prueba automática (se borra sola)», WhatsApp 70000000) y borra su pedido con su propio código. No usa `ADMIN_CLAVE`, así que la clave nunca sale de Render.
