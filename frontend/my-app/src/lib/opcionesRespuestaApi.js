"use client";

import { backendFetch } from "./backendApi";

/**
 * Busca opciones de respuesta activas por nombre (criterio "contiene").
 * Si nombre está vacío, retorna todas las opciones de respuesta.
 */
export async function buscarOpcionesRespuesta(nombre = "") {
  const params = new URLSearchParams();
  if (nombre.trim()) {
    params.append("nombreOpcionRespuesta", nombre.trim());
  }
  const query = params.toString();
  return backendFetch(`/OpcionRespuesta${query ? `?${query}` : ""}`);
}

/**
 * Crea una nueva opción de respuesta (CU29).
 */
export async function crearOpcionRespuesta(payload) {
  return backendFetch("/OpcionRespuesta", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

/**
 * Restaura una opción de respuesta previamente eliminada con el mismo nombre.
 */
export async function restaurarOpcionRespuesta(payload) {
  return backendFetch("/OpcionRespuesta/restaurar", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}
