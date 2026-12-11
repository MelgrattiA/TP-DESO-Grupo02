export const MAX_NOMBRE_PREGUNTA = 100;
export const MAX_TEXTO_PREGUNTA = 150;
export const MAX_DESCRIPCION_PREGUNTA = 500;

const SUMA_REQUERIDA_CENTAVOS = 1000n;

export function convertirACentavos(valor) {
  const texto = String(valor ?? "").trim().replace(",", ".");
  if (!/^\d+(?:\.\d{1,2})?$/.test(texto)) {
    return null;
  }

  const [unidades, decimales = ""] = texto.split(".");
  return (
    BigInt(unidades) * 100n +
    BigInt(decimales.padEnd(2, "0"))
  );
}

export function validarFormularioModificacion({
  codigoCompetencia,
  codigoFactor,
  nombre,
  pregunta,
  descripcion,
  idOpcionRespuesta,
  itemsPonderacion,
}) {
  const errores = [];

  if (!codigoCompetencia) {
    errores.push("No se pudo identificar la competencia de la pregunta.");
  }
  if (!codigoFactor) {
    errores.push("No se pudo identificar el factor de la pregunta.");
  }
  if (!nombre.trim()) {
    errores.push("El campo Nombre de Pregunta es obligatorio.");
  } else if (nombre.trim().length > MAX_NOMBRE_PREGUNTA) {
    errores.push(
      `El campo Nombre de Pregunta no puede superar los ${MAX_NOMBRE_PREGUNTA} caracteres.`,
    );
  }
  if (!pregunta.trim()) {
    errores.push("El campo Pregunta es obligatorio.");
  } else if (pregunta.trim().length > MAX_TEXTO_PREGUNTA) {
    errores.push(
      `El campo Pregunta no puede superar los ${MAX_TEXTO_PREGUNTA} caracteres.`,
    );
  }
  if (descripcion.trim().length > MAX_DESCRIPCION_PREGUNTA) {
    errores.push(
      `El campo Descripción no puede superar los ${MAX_DESCRIPCION_PREGUNTA} caracteres.`,
    );
  }
  if (!idOpcionRespuesta) {
    errores.push("Debe seleccionar una Opción de Respuesta.");
  }
  if (itemsPonderacion.length === 0) {
    errores.push("La Opción de Respuesta seleccionada no tiene ítems.");
    return errores;
  }

  let sumaCentavos = 0n;
  let todasValidas = true;

  itemsPonderacion.forEach((item, index) => {
    const textoValor = String(item.ponderacion ?? "").trim();
    const centavos = convertirACentavos(textoValor);
    const etiqueta = item.ordenVisualizacion ?? index + 1;

    if (!textoValor) {
      errores.push(`Ingrese la ponderación del ítem ${etiqueta}.`);
      todasValidas = false;
    } else if (centavos === null) {
      errores.push(
        `La ponderación del ítem ${etiqueta} debe ser no negativa y tener como máximo dos decimales.`,
      );
      todasValidas = false;
    } else if (centavos > SUMA_REQUERIDA_CENTAVOS) {
      errores.push(
        `La ponderación del ítem ${etiqueta} no puede superar 10.`,
      );
      todasValidas = false;
    } else {
      sumaCentavos += centavos;
    }
  });

  if (
    todasValidas &&
    sumaCentavos !== SUMA_REQUERIDA_CENTAVOS
  ) {
    errores.push(
      "Las ponderaciones de las opciones de respuesta deben sumar exactamente 10 puntos.",
    );
  }

  return errores;
}

export function obtenerMensajesErrorModificacion(error) {
  const errores = error?.payload?.errores;
  if (errores && typeof errores === "object") {
    const mensajes = Object.entries(errores).flatMap(([campo, valores]) => {
      const lista = Array.isArray(valores) ? valores : [valores];
      return lista
        .filter(Boolean)
        .map((mensaje) => `${campo}: ${mensaje}`);
    });
    if (mensajes.length > 0) {
      return mensajes;
    }
  }

  return [error?.message || "No se pudo modificar la pregunta."];
}
