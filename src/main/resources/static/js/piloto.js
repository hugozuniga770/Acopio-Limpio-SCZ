// Formulario «Pedí un piloto»: valida en el navegador, manda los datos a /api/pilotos y avisa el resultado.
// El servidor vuelve a validar todo (PilotoControlador.java).
{
  const formulario = document.getElementById("form-piloto");
  const estado = document.getElementById("piloto-estado");
  const viviendas = document.getElementById("p-viviendas");
  const boton = formulario.querySelector("button[type=submit]");
  const cancelar = document.getElementById("cancelar-pedido");
  let ultimoPedido = null; // { id, codigo } del último pedido enviado desde este navegador

  function mostrarEstado(texto, tipo) {
    estado.textContent = texto;
    estado.className = "estado " + tipo;
  }

  // Si la persona usó la calculadora, se copia la cantidad de viviendas (mientras no la haya escrito a mano).
  viviendas.addEventListener("input", () => { viviendas.dataset.escrito = "si"; });
  document.addEventListener("estimacion", (evento) => {
    if (viviendas.dataset.escrito !== "si") viviendas.value = evento.detail.viviendas;
  });

  formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    if (!formulario.checkValidity()) {
      formulario.reportValidity();
      return;
    }
    const datos = new FormData(formulario);
    const pedido = {
      nombre: datos.get("nombre"),
      rol: datos.get("rol"),
      condominio: datos.get("condominio"),
      viviendas: datos.get("viviendas") ? Number(datos.get("viviendas")) : null,
      whatsapp: datos.get("whatsapp"),
      comentario: datos.get("comentario"),
      acepta: datos.get("acepta") === "on",
      sitio: datos.get("sitio"),
    };

    boton.disabled = true;
    mostrarEstado("Enviando…", "");
    try {
      const respuesta = await fetch("/api/pilotos", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(pedido),
      });
      const cuerpo = await respuesta.json();
      if (!respuesta.ok) throw new Error(cuerpo.error || "No se pudo enviar.");
      formulario.reset();
      viviendas.dataset.escrito = "";
      ultimoPedido = cuerpo.id > 0 ? { id: cuerpo.id, codigo: cuerpo.codigo } : null;
      cancelar.hidden = !ultimoPedido;
      mostrarEstado(`¡Listo, ${pedido.nombre.trim()}! Te escribimos por WhatsApp para coordinar el piloto.`, "ok");
    } catch (error) {
      const sinConexion = error instanceof TypeError || error instanceof SyntaxError;
      mostrarEstado(sinConexion ? "No pudimos conectar con el servidor. Probá de nuevo en un momento." : error.message, "error");
    } finally {
      boton.disabled = false;
    }
  });

  // Cancelar el pedido recién enviado: el servidor lo borra si el código coincide.
  cancelar.addEventListener("click", async () => {
    if (!ultimoPedido) return;
    cancelar.disabled = true;
    try {
      const respuesta = await fetch(`/api/pilotos/${ultimoPedido.id}`, {
        method: "DELETE",
        headers: { "X-Codigo": ultimoPedido.codigo },
      });
      const cuerpo = await respuesta.json();
      if (!respuesta.ok && respuesta.status !== 404) throw new Error(cuerpo.error || "No se pudo cancelar.");
      ultimoPedido = null;
      cancelar.hidden = true;
      mostrarEstado("Pedido cancelado. Si querés, podés enviarlo de nuevo.", "ok");
    } catch (error) {
      mostrarEstado(error instanceof TypeError ? "No pudimos conectar con el servidor." : error.message, "error");
    } finally {
      cancelar.disabled = false;
    }
  });
}
