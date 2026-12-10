// Panel de pedidos: pide la lista a /api/pilotos con la clave en el encabezado X-Clave.
// Los datos vienen de personas, así que se escriben con textContent (nunca como HTML).
{
  const $ = (id) => document.getElementById(id);
  const COLUMNAS = ["id", "creadoEn", "nombre", "rol", "condominio", "viviendas", "whatsapp", "comentario"];
  let pedidos = [];
  let clave = "";

  const fecha = (iso) => iso ? new Date(iso).toLocaleString("es-BO", {
    timeZone: "America/La_Paz", day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" }) : "";

  function pintar() {
    $("admin-total").textContent = pedidos.length;
    const filas = $("admin-filas");
    filas.replaceChildren();
    for (const pedido of pedidos) {
      const fila = document.createElement("tr");
      for (const columna of COLUMNAS) {
        const celda = document.createElement("td");
        celda.textContent = columna === "creadoEn" ? fecha(pedido[columna]) : (pedido[columna] ?? "");
        fila.append(celda);
      }
      fila.append(celdaBorrar(pedido.id));
      filas.append(fila);
    }
    $("admin-resultado").hidden = false;
  }

  // Borrar en dos toques: el primero pide confirmar, el segundo borra (sin ventanas emergentes).
  function celdaBorrar(id) {
    const celda = document.createElement("td");
    const boton = document.createElement("button");
    boton.type = "button";
    boton.className = "borrar";
    boton.textContent = "Borrar";
    boton.addEventListener("click", async () => {
      if (!boton.classList.contains("confirmar")) {
        boton.classList.add("confirmar");
        boton.textContent = "¿Seguro?";
        return;
      }
      boton.disabled = true;
      try {
        const respuesta = await fetch(`/api/pilotos/${id}`, { method: "DELETE", headers: { "X-Clave": clave } });
        const cuerpo = await respuesta.json();
        if (!respuesta.ok && respuesta.status !== 404) throw new Error(cuerpo.error || "No se pudo borrar.");
        pedidos = pedidos.filter((p) => p.id !== id);
        pintar();
      } catch (error) {
        $("admin-estado").textContent = error.message;
        $("admin-estado").className = "estado error";
        boton.disabled = false;
      }
    });
    celda.append(boton);
    return celda;
  }

  async function cargar(claveEscrita) {
    clave = claveEscrita;
    $("admin-estado").textContent = "Cargando…";
    $("admin-estado").className = "estado";
    try {
      const respuesta = await fetch("/api/pilotos", { headers: { "X-Clave": clave } });
      const cuerpo = await respuesta.json();
      if (!respuesta.ok) throw new Error(cuerpo.error || "No se pudo cargar.");
      pedidos = cuerpo;
      try { sessionStorage.setItem("acopio-clave", clave); } catch (e) { /* sin memoria */ }
      $("admin-estado").textContent = "";
      pintar();
    } catch (error) {
      $("admin-estado").textContent = error instanceof TypeError ? "No pudimos conectar con el servidor." : error.message;
      $("admin-estado").className = "estado error";
    }
  }

  function descargarCsv() {
    const celda = (valor) => `"${String(valor ?? "").replaceAll('"', '""')}"`;
    const lineas = [COLUMNAS.join(";")].concat(pedidos.map((p) =>
      COLUMNAS.map((c) => celda(c === "creadoEn" ? fecha(p[c]) : p[c])).join(";")));
    const archivo = new Blob(["﻿" + lineas.join("\r\n")], { type: "text/csv;charset=utf-8" });
    const enlace = document.createElement("a");
    enlace.href = URL.createObjectURL(archivo);
    enlace.download = "pedidos-piloto.csv";
    enlace.click();
    URL.revokeObjectURL(enlace.href);
  }

  $("form-clave").addEventListener("submit", (evento) => { evento.preventDefault(); cargar($("clave").value); });
  $("descargar-csv").addEventListener("click", descargarCsv);
  try {
    const guardada = sessionStorage.getItem("acopio-clave");
    if (guardada) { $("clave").value = guardada; cargar(guardada); }
  } catch (e) { /* sin memoria */ }
}
