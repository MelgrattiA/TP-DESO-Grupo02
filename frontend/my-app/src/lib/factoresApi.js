const API_BASE = "http://localhost:8080/api/factores";

async function solicitar(ruta, opciones = {}) {
  const respuesta = await fetch(`${API_BASE}${ruta}`, opciones);
  const texto = await respuesta.text();
  let cuerpo = texto;

  if (texto) {
    try {
      cuerpo = JSON.parse(texto);
    } catch {
      cuerpo = texto;
    }
  }

  if (!respuesta.ok) {
    throw new Error(
      typeof cuerpo === "object"
        ? cuerpo?.detail || cuerpo?.mensaje || `Error HTTP ${respuesta.status}`
        : cuerpo || `Error HTTP ${respuesta.status}`
    );
  }

  return cuerpo;
}

export function buscarFactores(competencia, factor, signal) {
  const parametros = new URLSearchParams();
  if (competencia.trim()) parametros.set("competencia", competencia.trim());
  if (factor.trim()) parametros.set("factor", factor.trim());
  return solicitar(`?${parametros.toString()}`, { signal });
}
