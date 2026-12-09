"use client";

import { backendFetch } from "./backendApi";

const API_BASE = "/competencias";

function solicitar(ruta = "", opciones = {}) {
  return backendFetch(`${API_BASE}${ruta}`, opciones);
}

export function buscarCompetencias(codigo = "", nombre = "", signal) {
  const parametros = new URLSearchParams();
  const codigoLimpio = String(codigo ?? "").trim();
  const nombreLimpio = String(nombre ?? "").trim();

  if (codigoLimpio) {
    parametros.set("codigo", codigoLimpio);
  }
  if (nombreLimpio) {
    parametros.set("nombre", nombreLimpio);
  }

  const consulta = parametros.toString();
  return solicitar(consulta ? `?${consulta}` : "", { signal });
}

export function crearCompetencia(solicitud) {
  return solicitar("", {
    method: "POST",
    body: JSON.stringify(solicitud),
  });
}

