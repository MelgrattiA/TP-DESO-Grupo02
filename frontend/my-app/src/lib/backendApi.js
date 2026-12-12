"use client";

// Prefijo propio que Next reenvía al backend. Así no quedan llamadas directas
// al puerto 8080 en el frontend ni se mezcla /api/* con las páginas de Next.
const BACKEND_PREFIX = "/_backend";

export class BackendApiError extends Error {
  constructor(status, payload, detail) {
    super(detail);
    this.name = "BackendApiError";
    this.status = status;
    this.payload = payload;
  }
}

export function extraerMensajeError(payload, status = 0) {
  if (payload?.detail) return payload.detail;

  // La respuesta 409 de las preguntas usa ConflictoPreguntaDTO, no ProblemDetail.
  if (status === 409 && payload?.mensaje) return payload.mensaje;
  if (typeof payload === "string" && payload.trim()) return payload;

  return "Ocurrió un error inesperado.";
}

async function leerCuerpo(response) {
  const texto = await response.text();
  if (!texto) return null;

  try {
    return JSON.parse(texto);
  } catch {
    return texto;
  }
}

/**
 * Centraliza las llamadas al backend.
 *
 * options.login debe ser true únicamente para los endpoints de autenticación.
 * Así un 401 de login muestra su mensaje y no crea un bucle hacia "/".
 */
export async function backendFetch(ruta, opciones = {}) {
  const { login = false, headers, ...fetchOptions } = opciones;
  const method = (fetchOptions.method || "GET").toUpperCase();
  let csrfToken;

  if (!["GET", "HEAD", "OPTIONS", "TRACE"].includes(method)) {
    const csrfResponse = await fetch(`${BACKEND_PREFIX}/auth/csrf`, {
      credentials: "same-origin",
    });
    const csrfPayload = await leerCuerpo(csrfResponse);

    if (!csrfResponse.ok) {
      throw new BackendApiError(
        csrfResponse.status,
        csrfPayload,
        extraerMensajeError(csrfPayload, csrfResponse.status),
      );
    }

    csrfToken = csrfPayload.token;
  }

  const response = await fetch(`${BACKEND_PREFIX}${ruta}`, {
    ...fetchOptions,
    credentials: "same-origin",
    headers: {
      // Con FormData el navegador define solo el Content-Type (multipart + boundary).
      ...(opciones.body && !(opciones.body instanceof FormData)
        ? { "Content-Type": "application/json" }
        : {}),
      ...headers,
      ...(csrfToken ? { "X-CSRF-TOKEN": csrfToken } : {}),
    },
  });

  const payload = await leerCuerpo(response);

  if (!response.ok) {
    const detalle = extraerMensajeError(payload, response.status);

    if (response.status === 401 && !login && typeof window !== "undefined") {
      // Una sesión vencida vuelve siempre al selector de acceso.
      window.location.replace("/");
    }

    if (response.status === 403 && typeof window !== "undefined") {
      window.dispatchEvent(
        new CustomEvent("backend-forbidden", {
          detail: "No tenés permiso para realizar esta acción.",
        }),
      );
    }

    throw new BackendApiError(response.status, payload, detalle);
  }

  return payload;
}
