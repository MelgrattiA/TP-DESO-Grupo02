import assert from "node:assert/strict";
import { describe, it } from "node:test";

import {
  convertirACentavos,
  obtenerMensajesErrorModificacion,
  validarFormularioModificacion,
} from "./modificarPreguntaForm.mjs";

function formulario(overrides = {}) {
  return {
    codigoCompetencia: 1,
    codigoFactor: 2,
    nombre: "NOMBRE",
    pregunta: "TEXTO",
    descripcion: "",
    idOpcionRespuesta: "3",
    itemsPonderacion: [
      { ordenVisualizacion: 1, ponderacion: "4.25" },
      { ordenVisualizacion: 2, ponderacion: "5.75" },
    ],
    ...overrides,
  };
}

describe("validarFormularioModificacion", () => {
  it("aplica el límite de 150 caracteres al texto de la pregunta", () => {
    const errores = validarFormularioModificacion(
      formulario({ pregunta: "P".repeat(151) }),
    );

    assert.ok(
      errores.some((mensaje) =>
        mensaje.includes("Pregunta no puede superar los 150 caracteres"),
      ),
    );
  });

  it("acumula las omisiones de campos obligatorios", () => {
    const errores = validarFormularioModificacion(
      formulario({
        nombre: " ",
        pregunta: "",
        idOpcionRespuesta: "",
      }),
    );

    assert.ok(errores.some((mensaje) => mensaje.includes("Nombre de Pregunta")));
    assert.ok(errores.some((mensaje) => mensaje.includes("campo Pregunta")));
    assert.ok(errores.some((mensaje) => mensaje.includes("Opción de Respuesta")));
  });

  it("acepta ponderaciones con hasta dos decimales que suman exactamente diez", () => {
    assert.deepEqual(validarFormularioModificacion(formulario()), []);
    assert.equal(convertirACentavos("4,25"), 425n);
  });

  it("rechaza ponderaciones vacías o con más de dos decimales", () => {
    const errores = validarFormularioModificacion(
      formulario({
        itemsPonderacion: [
          { ordenVisualizacion: 1, ponderacion: "" },
          { ordenVisualizacion: 2, ponderacion: "10.001" },
        ],
      }),
    );

    assert.ok(errores.some((mensaje) => mensaje.includes("Ingrese la ponderación")));
    assert.ok(errores.some((mensaje) => mensaje.includes("dos decimales")));
  });

  it("rechaza una suma distinta de diez", () => {
    const errores = validarFormularioModificacion(
      formulario({
        itemsPonderacion: [
          { ordenVisualizacion: 1, ponderacion: "4.99" },
          { ordenVisualizacion: 2, ponderacion: "5.00" },
        ],
      }),
    );

    assert.ok(errores.some((mensaje) => mensaje.includes("exactamente 10")));
  });

  it("muestra todos los errores de validación devueltos por el backend", () => {
    const mensajes = obtenerMensajesErrorModificacion({
      message: "La solicitud contiene errores de validación",
      payload: {
        errores: {
          nombre: ["no debe estar vacío"],
          pregunta: ["supera el máximo"],
        },
      },
    });

    assert.deepEqual(mensajes, [
      "nombre: no debe estar vacío",
      "pregunta: supera el máximo",
    ]);
  });
});
