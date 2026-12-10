// Calculadora: lee los campos, pide el cálculo al servidor Java (/api/calcular) y pinta el resultado.
// Las fórmulas viven solo en CalculadoraControlador.java; aquí no se calcula nada.
{
  const ESCENARIO = { viviendas: 100, participacion: 50, kgPorVivienda: 1.8, focos: 100, wattsPorFoco: 10 };
  const GUARDADO = "acopio-calculadora";

  const $ = (id) => document.getElementById(id);
  const formato = (numero, decimales = 1) =>
    new Intl.NumberFormat("es-BO", { maximumFractionDigits: decimales }).format(numero);

  const campos = {
    viviendas: $("viviendas"),
    participacion: $("participacion"),
    kgPorVivienda: $("kgPorVivienda"),
    focos: $("focos"),
    wattsPorFoco: $("wattsPorFoco"),
  };
  const rango = $("viviendas-rango");
  const resultado = document.querySelector(".calc-resultado");
  const estado = $("calc-estado");
  let espera;
  let pedidoActual = 0;

  function leer() {
    const datos = {};
    for (const [nombre, campo] of Object.entries(campos)) datos[nombre] = campo.value.trim();
    return datos;
  }

  function escribir(datos) {
    for (const [nombre, campo] of Object.entries(campos)) {
      if (datos[nombre] !== undefined) campo.value = datos[nombre];
    }
    rango.value = Math.min(500, Math.max(10, Number(campos.viviendas.value) || 100));
    actualizarTextos();
  }

  function actualizarTextos() {
    $("viviendas-texto").textContent = campos.viviendas.value || "–";
    $("participacion-texto").textContent = campos.participacion.value + " %";
    for (const atajo of document.querySelectorAll(".atajo")) {
      atajo.classList.toggle("activo", Number(atajo.dataset.kg) === Number(campos.kgPorVivienda.value));
    }
  }

  function mostrarEstado(texto, tipo = "") {
    estado.textContent = texto;
    estado.className = "estado " + tipo;
  }

  function pintar(r) {
    $("r-kwh-mes").textContent = formato(r.kwhPorMes);
    $("r-bs").textContent = `Valor de referencia: Bs ${formato(r.bsPorMes, 0)} al mes a Bs 1/kWh`;
    $("r-hogares").textContent = formato(r.hogaresQueSeparan, 0);
    $("r-kg").textContent = `${formato(r.kgPorDia)} kg`;
    $("r-biogas").textContent = `${formato(r.biogasM3PorDia)} m³`;
    $("r-kwh-dia").textContent = `${formato(r.kwhPorDia)} kWh`;

    const focos = `${formato(Number(campos.focos.value), 0)} focos de ${formato(Number(campos.wattsPorFoco.value), 0)} W`;
    if (r.cargaKw === 0) {
      $("r-horas").textContent = "Sin focos";
      $("r-horas-detalle").textContent = "escribí cuántos focos tienen las áreas comunes";
    } else if (r.cubreTodoElDia) {
      $("r-horas").textContent = "24 h al día";
      $("r-horas-detalle").textContent = `para ${focos}, y sobran ${formato(r.sobranteKwhPorDia)} kWh al día`;
    } else {
      $("r-horas").textContent = `${formato(r.horasDeLuz)} h al día`;
      $("r-horas-detalle").textContent = `de luz para ${focos}`;
    }
    $("r-barra").style.width = `${Math.min(100, (r.horasDeLuz / 24) * 100)}%`;

    document.dispatchEvent(new CustomEvent("estimacion", { detail: r }));
  }

  async function calcular() {
    const pedido = ++pedidoActual;
    const datos = leer();
    try { localStorage.setItem(GUARDADO, JSON.stringify(datos)); } catch (e) { /* sin memoria del navegador */ }
    resultado.classList.add("cargando");
    const aviso = setTimeout(() => mostrarEstado("Despertando el servidor… la primera vez puede tardar un minuto."), 2500);
    try {
      const respuesta = await fetch("/api/calcular?" + new URLSearchParams(datos));
      const cuerpo = await respuesta.json();
      if (pedido !== pedidoActual) return;
      if (!respuesta.ok) throw new Error(cuerpo.error || "No se pudo calcular.");
      pintar(cuerpo);
      resultado.classList.remove("desactualizado");
      mostrarEstado("");
    } catch (error) {
      if (pedido !== pedidoActual) return;
      resultado.classList.add("desactualizado"); // los números de antes quedan apagados hasta corregir el dato
      const sinConexion = error instanceof TypeError || error instanceof SyntaxError;
      mostrarEstado(sinConexion ? "No pudimos conectar con el servidor. Probá de nuevo en un momento." : error.message, "error");
    } finally {
      clearTimeout(aviso);
      if (pedido === pedidoActual) resultado.classList.remove("cargando");
    }
  }

  function programarCalculo() {
    actualizarTextos();
    clearTimeout(espera);
    espera = setTimeout(calcular, 250);
  }

  rango.addEventListener("input", () => { campos.viviendas.value = rango.value; programarCalculo(); });
  campos.viviendas.addEventListener("input", () => {
    rango.value = Math.min(500, Math.max(10, Number(campos.viviendas.value) || 10));
    programarCalculo();
  });
  for (const nombre of ["participacion", "kgPorVivienda", "focos", "wattsPorFoco"]) {
    campos[nombre].addEventListener("input", programarCalculo);
  }
  for (const atajo of document.querySelectorAll(".atajo")) {
    atajo.addEventListener("click", () => { campos.kgPorVivienda.value = atajo.dataset.kg; programarCalculo(); });
  }
  $("restablecer").addEventListener("click", () => { escribir(ESCENARIO); calcular(); });
  $("form-calculadora").addEventListener("submit", (evento) => { evento.preventDefault(); calcular(); });

  // Al abrir: recupera lo último que se escribió en este navegador (si hay) y calcula.
  try {
    const guardado = JSON.parse(localStorage.getItem(GUARDADO) || "null");
    if (guardado) escribir(guardado);
  } catch (e) { /* sin memoria del navegador */ }
  actualizarTextos();
  calcular();
}
