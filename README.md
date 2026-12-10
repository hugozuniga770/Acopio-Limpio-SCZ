# Acopio Limpio SCZ

| Campo | Valor |
| :-- | :-- |
| Materia | Innovación & Creación · Entrega 2 (propuesta de valor y modelo de negocio) |
| Docente | Mgtr. Marlon Yohan Rivera Rivera · UPB Santa Cruz |
| Integrantes | Uriel, Santiago, Gonzalo, Misael y Hugo |
| Proyecto | MVP para la feria: página del biodigestor comunitario, calculadora de biogás y registro de pedidos de piloto |
| Tecnología | Java 17, Spring Boot 4.1 (JdbcTemplate), PostgreSQL en Render, HTML + CSS + JavaScript, Docker, Maven |
| Versión | 1.0 |
| Fecha | 09/12/2026 |
| Estado | Publicado en <https://acopio-limpio-scz.onrender.com> · 16 pruebas automáticas en verde y probado contra PostgreSQL |

## 1. Qué hace

| Parte | Qué hace |
| :-- | :-- |
| **Página** | Presenta la solución con el estilo del Canva de la Entrega 2: problema validado, cómo funciona, por qué cambiar y lo que **no** prometemos (luz gratis para los departamentos) |
| **Calculadora** | Pones viviendas, % que separa y kg por vivienda; el servidor Java devuelve kg orgánicos, m³ de biogás, kWh, bolivianos y **horas de luz** para las áreas comunes |
| **Pedí un piloto** | Formulario (nombre, rol, condominio, viviendas, WhatsApp). Se guarda en **PostgreSQL** en la nube |
| **QR y modo feria** | El QR apunta solo a la dirección donde está publicada la página. **Mostrar QR en grande** lo pone a pantalla completa; **Descargar QR** baja un PNG para la maqueta |
| **Panel de pedidos** | `/admin.html`: con la clave `ADMIN_CLAVE` muestra los pedidos y los baja en CSV (meta de la feria: 10) |

## 2. Fórmulas de la calculadora

Están solo en [`CalculadoraControlador.java`](src/main/java/com/acopiolimpio/controlador/CalculadoraControlador.java). La página no calcula nada: le pregunta al servidor.

| Paso | Fórmula | Escenario de la lámina 8 |
| :-- | :-- | --: |
| Viviendas que separan | viviendas × participación | 100 × 50 % = **50** |
| Orgánicos al día | × kg por vivienda | 50 × 1,8 = **90 kg** |
| Biogás al día | × 0,1 m³ por kg (Tiquipaya, Bolivia) | **9 m³** |
| Electricidad al día | × 5,8 kWh por m³ × 35 % del generador | **18,27 kWh** |
| Electricidad al mes | × 30 días | **548,1 kWh** |
| Valor de referencia | × Bs 1 por kWh | **Bs 548** |
| Horas de luz | kWh al día ÷ (focos × watts ÷ 1000) | 100 focos de 10 W → **18,3 h** |

Todo es una **estimación teórica antes de pérdidas adicionales**, por validar en el piloto. El botón **0,5 kg · meta mínima del piloto** muestra el caso conservador: 25 kg → 2,5 m³ → **152,25 kWh/mes**.

## 3. Diagrama de clases

```mermaid
classDiagram
    class CalculadoraWeb {
        +calcular(viviendas, participacion, kgPorVivienda, focos, wattsPorFoco) Estimacion
    }
    class PilotoWeb {
        +registrar(solicitud: SolicitudPiloto) Map
        +listar(clave: String) ArrayList~SolicitudPiloto~
    }
    class CalculadoraControlador {
        +M3_BIOGAS_POR_KG = 0.1
        +KWH_POR_M3 = 5.8
        +EFICIENCIA_ELECTRICA = 0.35
        +BS_POR_KWH = 1.0
        +calcular(...) Estimacion
    }
    class PilotoControlador {
        -PilotoRepositorio repositorio
        +registrar(solicitud: SolicitudPiloto) int
        +listar(clave: String) ArrayList~SolicitudPiloto~
    }
    class PilotoRepositorio {
        -JdbcTemplate jdbc
        +insertar(...) int
        +listar() ArrayList~SolicitudPiloto~
        +contar() int
    }
    class Estimacion { <<record>> }
    class SolicitudPiloto { <<record>> }
    CalculadoraWeb ..> CalculadoraControlador : llama
    PilotoWeb ..> PilotoControlador : llama
    PilotoControlador ..> PilotoRepositorio : guarda y lee
    CalculadoraControlador ..> Estimacion : crea
    PilotoRepositorio ..> SolicitudPiloto : crea
```

Las capas son las mismas que en nuestros otros proyectos: **web** (rutas), **controlador** (valida y calcula), **repositorio** (SQL con JdbcTemplate) y **modelo**. Detalle en [03 · Arquitectura](documentacion/03-arquitectura.md).

## 4. Publicarlo en la nube (Render)

No hace falta prender nada en la compu: Render compila el proyecto con el `Dockerfile` y crea la base PostgreSQL con el `render.yaml`.

1. Entrá a <https://dashboard.render.com> y entrá con **GitHub**.
2. **New → Blueprint**. Si pide permiso, en GitHub elegí **Only select repositories → Acopio-Limpio-SCZ** (el repo es privado).
3. Elegí el repo, dejá el nombre que propone y tocá **Deploy Blueprint**. Se crean dos cosas: la base `acopio-db` y el servicio `acopio-limpio-scz`.
4. Esperá el primer despliegue (el 09/12/2026 tardó unos 2 minutos). Cuando diga **Live**, abrí la dirección que muestra arriba: hoy es <https://acopio-limpio-scz.onrender.com>.
5. La clave del panel está en el servicio → **Environment → ADMIN_CLAVE**. Usala en `https://…onrender.com/admin.html`.

Cada `git push` a `main` vuelve a publicar la página sola. Si algo falla: [05 · Operación](documentacion/05-operacion.md) §4.

## 5. Para la feria

1. **El día anterior:** abrí la página publicada, tocá **Descargar QR (PNG)**, imprimilo (mínimo 4 × 4 cm) y pegalo en la maqueta. Probá escanearlo con dos celulares distintos.
2. **Que no se duerma:** el plan gratis se duerme tras 15 minutos sin visitas y tarda ~1 minuto en despertar. En GitHub → **Settings → Secrets and variables → Actions → Variables** creá `ACOPIO_URL` con la dirección de Render. El robot [`despierto.yml`](.github/workflows/despierto.yml) la visita cada 10 minutos de 08:00 a 22:00. Después de la feria, borrá la variable.
3. **En el stand:** en la laptop abrí la página y tocá **Mostrar QR en grande** (o entrá a `…/#feria`). La calculadora se muestra con el escenario de la lámina 8.
4. **Contar registros:** `/admin.html` con la clave muestra cuántos pedidos hay (meta: 10).

Guion y preguntas probables: [10 · Guía para la feria](documentacion/10-guia-para-la-feria.md).

## 6. Probarlo en tu compu (opcional)

**Necesitan:** JDK 17 o más nuevo. Maven no hace falta: el proyecto trae `mvnw`. Sin `DATABASE_URL` usa una base H2 en memoria (se borra al apagar).

```bash
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

Abrí <http://localhost:8080>. Pruebas automáticas:

```bash
./mvnw test                     # Windows: mvnw.cmd test
```

## 7. Estructura

```
pom.xml                         dependencias (Spring Boot web + JdbcTemplate, PostgreSQL, H2)
Dockerfile                      cómo Render compila y corre el proyecto
render.yaml                     el servicio web y la base PostgreSQL de Render
mvnw, mvnw.cmd, .mvn/           Maven incluido
src/main/java/com/acopiolimpio/
  AcopioApplication.java        punto de entrada (main)
  ConexionBaseDeDatos.java      DATABASE_URL de Render → conexión JDBC
  modelo/                       Estimacion, SolicitudPiloto
  controlador/                  CalculadoraControlador (fórmulas), PilotoControlador (validaciones)
  repositorio/PilotoRepositorio.java   SQL con JdbcTemplate
  web/                          rutas /api/calcular, /api/pilotos, /api/salud y manejo de errores
src/main/resources/
  application.properties        puerto, base y clave
  schema.sql                    tabla solicitud_piloto
  static/index.html             la página
  static/admin.html             el panel de pedidos
  static/css/                   estilos (colores y letras del Canva)
  static/js/                    calculadora, formulario, QR y panel
src/test/                       16 pruebas (JUnit 5 + H2)
.github/workflows/              pruebas en cada push y robot para que no se duerma
documentacion/                  01 a 10
```

## 8. Documentación

| Documento | Contenido |
| :-- | :-- |
| [01 · Visión y alcance](documentacion/01-vision-y-alcance.md) | Problema, objetivo, alcance y lo que no se hace |
| [02 · Requisitos](documentacion/02-requisitos.md) | Requisitos funcionales (ACO-RF) y técnicos (ACO-RT) |
| [03 · Arquitectura](documentacion/03-arquitectura.md) | Capas, rutas, base de datos, flujo y decisiones |
| [04 · Seguridad](documentacion/04-seguridad.md) | Validaciones, SQL con parámetros, clave del panel y datos personales |
| [05 · Operación](documentacion/05-operacion.md) | Publicar en Render, variables, la base que vence y qué hacer si algo falla |
| [06 · Manual de usuario](documentacion/06-manual-de-usuario.md) | La página, la calculadora, el formulario, el QR y el panel |
| [07 · Pruebas](documentacion/07-pruebas.md) | Pruebas automáticas, prueba manual y trazabilidad |
| [08 · Registro de cambios](documentacion/08-registro-de-cambios.md) | Historial |
| [09 · Glosario](documentacion/09-glosario.md) | Términos |
| [10 · Guía para la feria](documentacion/10-guia-para-la-feria.md) | Guion de 30 segundos, demostración y preguntas probables |

## 9. Trabajar en grupo con Git

```bash
git clone https://github.com/hugozuniga770/Acopio-Limpio-SCZ.git
git pull                        # antes de empezar, traer lo último
git add . && git commit -m "Qué cambió"
git push                        # subir (Render publica solo)
```

Cada uno hace `git pull` antes de tocar algo y `git push` al terminar, para no pisarse.
