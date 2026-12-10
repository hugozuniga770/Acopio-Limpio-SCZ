// QR de la página: apunta siempre a la dirección donde está publicada (la de Render),
// así no hay que cambiar nada si cambia el nombre del servicio.
// Usa la librería qrcode-generator (js/vendor/qrcode.js, licencia MIT).
{
  const VERDE = "#123d32";
  const CREMA = "#f4efdf";
  const direccion = location.origin + "/";

  const qr = qrcode(0, "M");
  qr.addData(direccion);
  qr.make();
  const n = qr.getModuleCount();

  // Dibujo en SVG (se ve nítido en cualquier tamaño).
  function svgDelQr() {
    let camino = "";
    for (let fila = 0; fila < n; fila++) {
      for (let col = 0; col < n; col++) {
        if (qr.isDark(fila, col)) camino += `M${col} ${fila}h1v1h-1z`;
      }
    }
    return `<svg viewBox="-2 -2 ${n + 4} ${n + 4}" shape-rendering="crispEdges" aria-hidden="true">` +
      `<rect x="-2" y="-2" width="${n + 4}" height="${n + 4}" fill="${CREMA}"/>` +
      `<path d="${camino}" fill="${VERDE}"/></svg>`;
  }

  const dibujo = svgDelQr();
  document.getElementById("qr-chico").innerHTML = dibujo;
  document.getElementById("qr-grande").innerHTML = dibujo;
  document.getElementById("qr-chico").setAttribute("aria-label", "Código QR de " + direccion);

  // PNG grande para imprimir y pegar en la maqueta.
  document.getElementById("descargar-qr").addEventListener("click", () => {
    const lado = 1200;
    const margen = 4;
    const celda = Math.floor(lado / (n + margen * 2));
    const lienzo = document.createElement("canvas");
    lienzo.width = lienzo.height = celda * (n + margen * 2);
    const dibujar = lienzo.getContext("2d");
    dibujar.fillStyle = CREMA;
    dibujar.fillRect(0, 0, lienzo.width, lienzo.height);
    dibujar.fillStyle = VERDE;
    for (let fila = 0; fila < n; fila++) {
      for (let col = 0; col < n; col++) {
        if (qr.isDark(fila, col)) dibujar.fillRect((col + margen) * celda, (fila + margen) * celda, celda, celda);
      }
    }
    const enlace = document.createElement("a");
    enlace.download = "qr-acopio-limpio-scz.png";
    enlace.href = lienzo.toDataURL("image/png");
    enlace.click();
  });

  // Tecla Esc cierra el modo feria.
  document.addEventListener("keydown", (evento) => {
    if (evento.key === "Escape" && location.hash === "#feria") location.hash = "#qr";
  });
}
