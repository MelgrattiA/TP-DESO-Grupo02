"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import SessionGuard from "../../../../components/SessionGuard";
import {
  crearOpcionRespuesta,
  restaurarOpcionRespuesta,
} from "../../../../lib/opcionesRespuestaApi";

const crearItemVacio = (orden) => ({
  ordenVisualizacion: orden,
  descripcion: "",
});

function AltaOpcionRespuestaContent() {
  const router = useRouter();

  const [nombre, setNombre] = useState("");
  const [descripcion, setDescripcion] = useState("");
  const [items, setItems] = useState([crearItemVacio(1)]);

  const [errores, setErrores] = useState([]);
  const [enviando, setEnviando] = useState(false);

  // Estado para el flujo de restauración cuando existe una opción eliminada con el mismo nombre
  const [solicitudRestaurar, setSolicitudRestaurar] = useState(null);

  // Estado para el flujo de éxito (paso 3-5 del CU29)
  const [opcionCreadaNombre, setOpcionCreadaNombre] = useState(null);

  const limpiarFormulario = () => {
    setNombre("");
    setDescripcion("");
    setItems([crearItemVacio(1)]);
    setErrores([]);
    setSolicitudRestaurar(null);
    setOpcionCreadaNombre(null);
  };

  const agregarItem = () => {
    setItems((prev) => [...prev, crearItemVacio(prev.length + 1)]);
  };

  const quitarItem = (index) => {
    if (items.length <= 1) return;
    setItems((prev) => prev.filter((_, i) => i !== index));
  };

  const actualizarItem = (index, campo, valor) => {
    setItems((prev) =>
      prev.map((item, i) => (i === index ? { ...item, [campo]: valor } : item)),
    );
  };

  const validarFormulario = () => {
    const listaErrores = [];

    if (!nombre.trim()) {
      listaErrores.push("El campo Nombre es obligatorio.");
    } else if (nombre.trim().length > 100) {
      listaErrores.push("El Nombre no puede superar los 100 caracteres.");
    }

    if (!descripcion.trim()) {
      listaErrores.push("El campo Descripción es obligatorio.");
    } else if (descripcion.trim().length > 255) {
      listaErrores.push("La Descripción no puede superar los 255 caracteres.");
    }

    if (items.length === 0) {
      listaErrores.push("Debe ingresar al menos una opción en la lista.");
    } else {
      const ordenes = [];
      const descripcionesNormalizadas = new Set();
      let hayDescripcionDuplicada = false;

      items.forEach((item, idx) => {
        const fila = idx + 1;
        const ordenNum = Number(item.ordenVisualizacion);
        if (
          item.ordenVisualizacion === "" ||
          item.ordenVisualizacion === null ||
          Number.isNaN(ordenNum) ||
          !Number.isInteger(ordenNum)
        ) {
          listaErrores.push(
            `Fila ${fila}: el orden de visualización es obligatorio y debe ser un número entero.`,
          );
        } else {
          ordenes.push(ordenNum);
        }

        const descItem = item.descripcion.trim();
        if (!descItem) {
          listaErrores.push(
            `Fila ${fila}: la descripción de la opción es obligatoria.`,
          );
        } else if (descItem.length > 255) {
          listaErrores.push(
            `Fila ${fila}: la descripción no puede superar los 255 caracteres.`,
          );
        } else {
          const norm = descItem.toUpperCase();
          if (descripcionesNormalizadas.has(norm)) {
            hayDescripcionDuplicada = true;
          }
          descripcionesNormalizadas.add(norm);
        }
      });

      if (hayDescripcionDuplicada) {
        listaErrores.push(
          "La descripción de una opción no puede aparecer más de una vez en la Opción de Respuesta.",
        );
      }

      if (ordenes.length === items.length) {
        const ordenesUnicos = new Set(ordenes);
        const esConsecutivo =
          ordenesUnicos.size === items.length &&
          ordenes.every((o) => o >= 1 && o <= items.length);
        if (!esConsecutivo) {
          listaErrores.push(
            `El orden de visualización debe ser consecutivo entre 1 y ${items.length} sin repetidos.`,
          );
        }
      }
    }

    return listaErrores;
  };

  const construirPayload = () => ({
    nombre: nombre.trim(),
    descripcion: descripcion.trim(),
    opciones: items.map((item) => ({
      ordenVisualizacion: Number(item.ordenVisualizacion),
      descripcion: item.descripcion.trim(),
    })),
  });

  const handleAceptar = async (e) => {
    e.preventDefault();
    setErrores([]);
    setSolicitudRestaurar(null);

    const erroresValidacion = validarFormulario();
    if (erroresValidacion.length > 0) {
      setErrores(erroresValidacion);
      return;
    }

    const payload = construirPayload();

    try {
      setEnviando(true);
      const creada = await crearOpcionRespuesta(payload);
      setOpcionCreadaNombre(creada?.nombre || payload.nombre);
    } catch (error) {
      const mensaje = error?.message || "No se pudo crear la opción de respuesta.";
      if (
        error?.status === 400 &&
        mensaje.toLowerCase().includes("eliminada")
      ) {
        setSolicitudRestaurar({
          mensaje,
          payload,
        });
      } else {
        setErrores([mensaje]);
      }
    } finally {
      setEnviando(false);
    }
  };

  const handleConfirmarRestaurar = async () => {
    if (!solicitudRestaurar) return;
    setErrores([]);

    try {
      setEnviando(true);
      const restaurada = await restaurarOpcionRespuesta(
        solicitudRestaurar.payload,
      );
      setSolicitudRestaurar(null);
      setOpcionCreadaNombre(
        restaurada?.nombre || solicitudRestaurar.payload.nombre,
      );
    } catch (error) {
      setSolicitudRestaurar(null);
      setErrores([
        error?.message || "No se pudo restaurar la opción de respuesta.",
      ]);
    } finally {
      setEnviando(false);
    }
  };

  const handleCancelarRestaurar = () => {
    setSolicitudRestaurar(null);
  };

  return (
    <main className="min-h-screen bg-white px-6 py-10 text-black">
      <section className="mx-auto max-w-3xl">
        <h1 className="mb-8 text-3xl font-semibold">
          Dar de alta Opción de Respuesta
        </h1>

        {opcionCreadaNombre ? (
          <section
            role="status"
            className="rounded border border-gray-300 bg-gray-50 p-6"
          >
            <p className="mb-6 text-lg">
              La opción <strong>{opcionCreadaNombre}</strong> se ha creado
              correctamente. ¿Desea cargar otra?
            </p>
            <div className="flex gap-3">
              <button
                type="button"
                onClick={limpiarFormulario}
                className="rounded bg-black px-5 py-2 text-white"
              >
                SI
              </button>
              <button
                type="button"
                onClick={() => router.push("/api/opciones-respuesta")}
                className="rounded border border-gray-500 px-5 py-2 hover:bg-gray-100"
              >
                NO
              </button>
            </div>
          </section>
        ) : (
          <form onSubmit={handleAceptar} className="space-y-6">
            {errores.length > 0 && (
              <div
                role="alert"
                className="rounded border border-rose-300 bg-rose-50 p-4 text-rose-700"
              >
                <p className="mb-1 font-semibold">
                  Se encontraron los siguientes errores:
                </p>
                <ul className="list-inside list-disc space-y-1 text-sm">
                  {errores.map((err, idx) => (
                    <li key={idx}>{err}</li>
                  ))}
                </ul>
              </div>
            )}

            {solicitudRestaurar && (
              <div
                role="alertdialog"
                aria-label="Restaurar opción de respuesta eliminada"
                className="rounded border border-amber-400 bg-amber-50 p-4 text-black"
              >
                <p className="mb-3 font-medium">{solicitudRestaurar.mensaje}</p>
                <div className="flex gap-3">
                  <button
                    type="button"
                    disabled={enviando}
                    onClick={handleConfirmarRestaurar}
                    className="rounded bg-black px-4 py-1.5 text-sm text-white disabled:opacity-50"
                  >
                    {enviando ? "Restaurando..." : "Sí"}
                  </button>
                  <button
                    type="button"
                    disabled={enviando}
                    onClick={handleCancelarRestaurar}
                    className="rounded border border-gray-500 bg-white px-4 py-1.5 text-sm hover:bg-gray-100"
                  >
                    No
                  </button>
                </div>
              </div>
            )}

            <div>
              <label
                htmlFor="alta-nombre"
                className="mb-1 block text-sm font-medium"
              >
                Nombre
              </label>
              <input
                id="alta-nombre"
                type="text"
                maxLength={100}
                value={nombre}
                onChange={(e) => setNombre(e.target.value)}
                className="w-full rounded border border-gray-400 px-3 py-2"
              />
            </div>

            <div>
              <label
                htmlFor="alta-descripcion"
                className="mb-1 block text-sm font-medium"
              >
                Descripción
              </label>
              <textarea
                id="alta-descripcion"
                maxLength={255}
                rows={3}
                value={descripcion}
                onChange={(e) => setDescripcion(e.target.value)}
                className="w-full rounded border border-gray-400 px-3 py-2"
              />
            </div>

            <div>
              <div className="mb-2 flex items-center justify-between">
                <h2 className="text-lg font-medium">Lista de Opciones</h2>
                <button
                  type="button"
                  onClick={agregarItem}
                  className="rounded border border-gray-500 px-3 py-1 text-sm hover:bg-gray-100"
                >
                  Agregar opción
                </button>
              </div>

              <div className="space-y-3 rounded border border-gray-300 p-4">
                {items.map((item, index) => (
                  <div
                    key={index}
                    className="flex flex-col gap-3 sm:flex-row sm:items-center"
                  >
                    <div className="w-full sm:w-36">
                      <label className="mb-1 block text-xs text-gray-600">
                        Orden
                      </label>
                      <input
                        type="number"
                        min={1}
                        value={item.ordenVisualizacion}
                        onChange={(e) =>
                          actualizarItem(
                            index,
                            "ordenVisualizacion",
                            e.target.value,
                          )
                        }
                        className="w-full rounded border border-gray-400 px-3 py-2"
                      />
                    </div>
                    <div className="flex-1">
                      <label className="mb-1 block text-xs text-gray-600">
                        Descripción
                      </label>
                      <input
                        type="text"
                        maxLength={255}
                        value={item.descripcion}
                        onChange={(e) =>
                          actualizarItem(index, "descripcion", e.target.value)
                        }
                        className="w-full rounded border border-gray-400 px-3 py-2"
                      />
                    </div>
                    <button
                      type="button"
                      disabled={items.length <= 1}
                      onClick={() => quitarItem(index)}
                      className="mt-5 rounded border border-rose-500 px-3 py-2 text-sm text-rose-700 hover:bg-rose-50 disabled:cursor-not-allowed disabled:opacity-40"
                    >
                      Quitar
                    </button>
                  </div>
                ))}
              </div>
            </div>

            <div className="flex justify-end gap-3 pt-2">
              <button
                type="button"
                onClick={() => router.push("/api/opciones-respuesta")}
                className="rounded border border-gray-500 px-5 py-2 hover:bg-gray-100"
              >
                Cancelar
              </button>
              <button
                type="submit"
                disabled={enviando}
                className="rounded bg-black px-5 py-2 text-white disabled:opacity-50"
              >
                {enviando ? "Guardando..." : "Aceptar"}
              </button>
            </div>
          </form>
        )}
      </section>
    </main>
  );
}

export default function AltaOpcionRespuestaPage() {
  return (
    <SessionGuard rolRequerido="CONSULTOR">
      <AltaOpcionRespuestaContent />
    </SessionGuard>
  );
}
