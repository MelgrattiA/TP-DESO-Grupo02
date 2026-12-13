"use client";

import { backendFetch } from "./backendApi";

/**
 * CU 006: envía el CSV al backend.
 *
 * Devuelve { cantidadCreados, cantidadActualizados, cantidadEliminados }.
 * backendFetch agrega el token CSRF y no fija Content-Type para FormData.
 */
export function importarCandidatos(archivo, signal) {
  const formulario = new FormData();
  formulario.append("archivo", archivo);

  return backendFetch("/candidatos/importar", {
    method: "POST",
    body: formulario,
    signal,
  });
}
