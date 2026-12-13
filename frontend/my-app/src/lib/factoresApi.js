import { backendFetch } from "./backendApi";

export function buscarFactores(competencia, factor, signal) {
  const parametros = new URLSearchParams();
  if (competencia.trim()) parametros.set("competencia", competencia.trim());
  if (factor.trim()) parametros.set("factor", factor.trim());
  return backendFetch(`/factores?${parametros.toString()}`, { signal });
}

export function obtenerOrdenesDisponibles(codigoCompetencia, signal) {
  return backendFetch(
    `/factores/competencias/${encodeURIComponent(codigoCompetencia)}/ordenes-disponibles`,
    { signal },
  );
}

export function crearFactor(solicitud) {
  return backendFetch("/factores", {
    method: "POST",
    body: JSON.stringify(solicitud),
  });
}
