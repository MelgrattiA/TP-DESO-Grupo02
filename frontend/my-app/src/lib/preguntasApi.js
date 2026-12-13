import { backendFetch } from "./backendApi";

const API_BASE = "/preguntas";

export class PreguntasApiError extends Error {
  constructor(status, payload, detail) {
    super(
      detail ||
        payload?.detail ||
        payload?.mensaje ||
        (typeof payload === "string" ? payload : `Error HTTP ${status}`),
    );
    this.name = "PreguntasApiError";
    this.status = status;
    this.payload = payload;
  }
}

async function solicitar(ruta, opciones = {}) {
  try {
    return await backendFetch(`${API_BASE}${ruta}`, opciones);
  } catch (error) {
    if (error.name === "AbortError") {
      throw error;
    }
    throw new PreguntasApiError(
      error.status,
      error.payload,
      error.message,
    );
  }
}

export function obtenerCompetencias(signal) {
  return solicitar("/competencias", { signal });
}

export function obtenerFactores(codigoCompetencia, signal) {
  return solicitar(
    `/competencias/${encodeURIComponent(codigoCompetencia)}/factores`,
    { signal }
  );
}

export function obtenerOpcionesRespuesta(signal) {
  return solicitar("/opciones-respuesta", { signal });
}

export function obtenerItems(idOpcionRespuesta, signal) {
  return solicitar(
    `/opciones-respuesta/${encodeURIComponent(idOpcionRespuesta)}/items`,
    { signal }
  );
}

export function crearPregunta(solicitud) {
  return solicitar("", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(solicitud),
  });
}

export function generarPreguntaIA(solicitud) {
  return solicitar("/generar-ia", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(solicitud),
  });
}

export function restaurarPregunta(codigo) {
  return solicitar(`/${encodeURIComponent(codigo)}/restaurar`, {
    method: "POST",
  });
}

export function obtenerDetallePregunta(codigoPregunta, signal) {
  return solicitar(`/${encodeURIComponent(codigoPregunta)}`, { signal });
}

export function modificarPregunta(codigoPregunta, solicitud) {
  return solicitar(`/${encodeURIComponent(codigoPregunta)}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(solicitud),
  });
}

export function eliminarPregunta(preguntaDTO) {
  return solicitar("/eliminar", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(preguntaDTO),
  });
}
