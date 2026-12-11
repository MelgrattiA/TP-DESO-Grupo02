"use client";

import { Suspense, useEffect, useRef, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import SessionGuard from "../../../../components/SessionGuard";
import {
  modificarPregunta,
  obtenerDetallePregunta,
  obtenerItems,
  obtenerOpcionesRespuesta,
} from "../../../../lib/preguntasApi";

const MAX_NOMBRE = 100;
const MAX_TEXTO = 500;

function ModificarPreguntaContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const codigoParam = searchParams.get("codigo") || searchParams.get("codigoPregunta");

  const nombreInputRef = useRef(null);

  const [cargandoInicial, setCargandoInicial] = useState(true);
  const [competencia, setCompetencia] = useState(
    (searchParams.get("competencia") || "").toUpperCase()
  );
  const [factor, setFactor] = useState(
    (searchParams.get("factor") || "").toUpperCase()
  );
  const [codigoCompetencia, setCodigoCompetencia] = useState(null);
  const [codigoFactor, setCodigoFactor] = useState(null);
  const [nombrePregunta, setNombrePregunta] = useState(
    (searchParams.get("pregunta") || "").toUpperCase()
  );
  const [textoPregunta, setTextoPregunta] = useState("");
  const [descripcion, setDescripcion] = useState("");

  const [opcionesRespuesta, setOpcionesRespuesta] = useState([]);
  const [idOpcionRespuesta, setIdOpcionRespuesta] = useState("");
  const [itemsPonderacion, setItemsPonderacion] = useState([]);

  const [errores, setErrores] = useState([]);
  const [enviando, setEnviando] = useState(false);
  const [exito, setExito] = useState(false);

  useEffect(() => {
    const controller = new AbortController();

    async function cargarDatos() {
      try {
        setCargandoInicial(true);
        const opciones = await obtenerOpcionesRespuesta(controller.signal);
        setOpcionesRespuesta(Array.isArray(opciones) ? opciones : []);

        if (codigoParam) {
          const detalle = await obtenerDetallePregunta(codigoParam, controller.signal);
          setCompetencia((detalle.nombreCompetencia || detalle.competencia || "").toUpperCase());
          setFactor((detalle.nombreFactor || detalle.factor || "").toUpperCase());
          setCodigoCompetencia(detalle.codigoCompetencia ?? null);
          setCodigoFactor(detalle.codigoFactor ?? null);
          setNombrePregunta((detalle.nombrePregunta || detalle.pregunta || "").toUpperCase());
          setTextoPregunta((detalle.pregunta || detalle.textoPregunta || "").toUpperCase());
          setDescripcion((detalle.descripcion || "").toUpperCase());

          const idOpc = detalle.idOpcionRespuesta ? String(detalle.idOpcionRespuesta) : "";
          setIdOpcionRespuesta(idOpc);

          if (Array.isArray(detalle.ponderaciones) && detalle.ponderaciones.length > 0) {
            setItemsPonderacion(
              [...detalle.ponderaciones]
                .sort((a, b) => (a.ordenVisualizacion ?? 0) - (b.ordenVisualizacion ?? 0))
                .map((it) => ({
                  idItemOpcion: it.idItemOpcion ?? it.idItem,
                  ordenVisualizacion: it.ordenVisualizacion,
                  descripcion: it.descripcion || "",
                  ponderacion: it.ponderacion ?? 0,
                }))
            );
          } else if (idOpc) {
            const items = await obtenerItems(idOpc, controller.signal);
            setItemsPonderacion(
              (Array.isArray(items) ? items : [])
                .sort((a, b) => (a.ordenVisualizacion ?? 0) - (b.ordenVisualizacion ?? 0))
                .map((it) => ({
                  idItemOpcion: it.idItemOpcion ?? it.idItem,
                  ordenVisualizacion: it.ordenVisualizacion,
                  descripcion: it.descripcion || "",
                  ponderacion: 0,
                }))
            );
          }
        }
      } catch (error) {
        if (controller.signal.aborted || error?.name === "AbortError") {
          return;
        }
        setErrores([error?.message || "No se pudieron cargar los datos de la pregunta."]);
      } finally {
        if (!controller.signal.aborted) {
          setCargandoInicial(false);
        }
      }
    }

    cargarDatos();
    return () => controller.abort();
  }, [codigoParam]);

  const handleCambioOpcionRespuesta = async (nuevoId) => {
    setIdOpcionRespuesta(nuevoId);
    if (!nuevoId) {
      setItemsPonderacion([]);
      return;
    }
    try {
      const items = await obtenerItems(nuevoId);
      setItemsPonderacion(
        (Array.isArray(items) ? items : [])
          .sort((a, b) => (a.ordenVisualizacion ?? 0) - (b.ordenVisualizacion ?? 0))
          .map((it) => ({
            idItemOpcion: it.idItemOpcion ?? it.idItem,
            ordenVisualizacion: it.ordenVisualizacion,
            descripcion: it.descripcion || "",
            ponderacion: 0,
          }))
      );
    } catch (error) {
      setErrores([error?.message || "No se pudieron cargar los ítems de la opción de respuesta."]);
    }
  };

  const handleCambioPonderacion = (index, valor) => {
    setItemsPonderacion((prev) =>
      prev.map((item, idx) => (idx === index ? { ...item, ponderacion: valor } : item))
    );
  };

  const validar = () => {
    const lista = [];
    if (!nombrePregunta.trim()) {
      lista.push("El campo Nombre de Pregunta es obligatorio.");
    } else if (nombrePregunta.trim().length > MAX_NOMBRE) {
      lista.push(`El campo Nombre de Pregunta no puede superar los ${MAX_NOMBRE} caracteres.`);
    }

    if (!textoPregunta.trim()) {
      lista.push("El campo Pregunta es obligatorio.");
    } else if (textoPregunta.trim().length > MAX_TEXTO) {
      lista.push(`El campo Pregunta no puede superar los ${MAX_TEXTO} caracteres.`);
    }

    if (descripcion.trim().length > MAX_TEXTO) {
      lista.push(`El campo Descripción no puede superar los ${MAX_TEXTO} caracteres.`);
    }

    if (!idOpcionRespuesta) {
      lista.push("Debe seleccionar una Opción de Respuesta.");
    } else if (itemsPonderacion.length === 0) {
      lista.push("La Opción de Respuesta seleccionada no tiene ítems.");
    } else {
      let suma = 0;
      let hayNegativo = false;
      itemsPonderacion.forEach((it) => {
        const val = Number(it.ponderacion);
        if (Number.isNaN(val) || val < 0) {
          hayNegativo = true;
        } else {
          suma += val;
        }
      });
      if (hayNegativo) {
        lista.push("Cada ponderación debe ser mayor o igual a 0.");
      }
      if (Math.abs(suma - 10) > 0.001) {
        lista.push("Las ponderaciones de las opciones de respuesta deben sumar exactamente 10 puntos.");
      }
    }

    return lista;
  };

  const handleAceptar = async (e) => {
    e.preventDefault();
    setErrores([]);

    const erroresValidacion = validar();
    if (erroresValidacion.length > 0) {
      setErrores(erroresValidacion);
      return;
    }

    if (!codigoParam) {
      setErrores(["No se recibió el código de la pregunta a modificar."]);
      return;
    }

    try {
      setEnviando(true);
      await modificarPregunta(codigoParam, {
        codigoCompetencia,
        codigoFactor,
        nombre: nombrePregunta.trim().toUpperCase(),
        pregunta: textoPregunta.trim().toUpperCase(),
        descripcion: descripcion.trim().toUpperCase(),
        idOpcionRespuesta: Number(idOpcionRespuesta),
        ponderaciones: itemsPonderacion.map((it) => ({
          idItemOpcion: it.idItemOpcion,
          ponderacion: Number(it.ponderacion),
        })),
      });
      setExito(true);
    } catch (error) {
      const msg = error?.message || "No se pudo modificar la pregunta.";
      setErrores([msg]);
      if (error?.status === 409) {
        nombreInputRef.current?.focus();
      }
    } finally {
      setEnviando(false);
    }
  };

  if (cargandoInicial) {
    return (
      <main className="flex min-h-screen items-center justify-center bg-white p-8 text-black">
        Cargando datos de la pregunta...
      </main>
    );
  }

  return (
    <main className="min-h-screen bg-white p-5 text-black sm:p-8">
      <div className="mx-auto w-full max-w-5xl">
        <header className="mb-8 flex items-center justify-between border-b border-gray-400 pb-3">
          <h1 className="text-3xl font-bold tracking-tight sm:text-4xl">
            Modificar Pregunta
          </h1>
          <div className="flex items-center gap-3 text-right text-xs text-gray-700">
            <div className="leading-tight">
              <p className="font-semibold">&lt;Nombre usuario&gt;</p>
              <p>[rol]</p>
            </div>
            <button
              type="button"
              onClick={() => router.push("/api/preguntas")}
              aria-label="Cerrar"
              className="flex h-8 w-8 items-center justify-center border border-gray-400 text-sm hover:bg-gray-100"
            >
              x
            </button>
          </div>
        </header>

        {exito ? (
          <section role="status" className="rounded border border-gray-400 bg-gray-50 p-6">
            <p className="mb-6 text-lg">La operación ha culminado con éxito.</p>
            <button
              type="button"
              onClick={() => router.push("/api/preguntas")}
              className="rounded bg-black px-5 py-2 text-sm font-medium text-white hover:bg-gray-800"
            >
              Aceptar
            </button>
          </section>
        ) : (
          <form onSubmit={handleAceptar} className="rounded border border-gray-400 p-6 space-y-6">
            {errores.length > 0 && (
              <div
                role="alert"
                className="rounded border border-rose-300 bg-rose-50 p-4 text-rose-700"
              >
                <ul className="list-inside list-disc space-y-1 text-sm">
                  {errores.map((err, idx) => (
                    <li key={idx}>{err}</li>
                  ))}
                </ul>
              </div>
            )}

            <div className="grid gap-4 sm:grid-cols-3">
              <div className="flex flex-col">
                <label className="mb-1 text-sm font-medium">
                  Competencia <span aria-hidden="true">(*)</span>
                </label>
                <input
                  type="text"
                  value={competencia}
                  disabled
                  className="rounded border border-gray-400 bg-gray-100 px-3 py-2 text-sm text-gray-700"
                />
              </div>

              <div className="flex flex-col">
                <label className="mb-1 text-sm font-medium">
                  Factor <span aria-hidden="true">(*)</span>
                </label>
                <input
                  type="text"
                  value={factor}
                  disabled
                  className="rounded border border-gray-400 bg-gray-100 px-3 py-2 text-sm text-gray-700"
                />
              </div>

              <div className="flex flex-col">
                <label htmlFor="mod-nombre" className="mb-1 text-sm font-medium">
                  Nombre de Pregunta <span aria-hidden="true">(*)</span>
                </label>
                <input
                  ref={nombreInputRef}
                  id="mod-nombre"
                  type="text"
                  value={nombrePregunta}
                  onChange={(e) => setNombrePregunta(e.target.value.toUpperCase())}
                  placeholder="Ej.: Lado de los círculos"
                  className="rounded border border-gray-400 px-3 py-2 text-sm uppercase focus:border-black focus:outline-none"
                />
              </div>

              <div className="flex flex-col">
                <label htmlFor="mod-pregunta" className="mb-1 text-sm font-medium">
                  Pregunta <span aria-hidden="true">(*)</span>
                </label>
                <input
                  id="mod-pregunta"
                  type="text"
                  value={textoPregunta}
                  onChange={(e) => setTextoPregunta(e.target.value.toUpperCase())}
                  placeholder="Ej.: ¿Cuántos lados tiene un círculo?"
                  className="rounded border border-gray-400 px-3 py-2 text-sm uppercase focus:border-black focus:outline-none"
                />
              </div>

              <div className="flex flex-col">
                <label htmlFor="mod-descripcion" className="mb-1 text-sm font-medium">
                  Descripción
                </label>
                <textarea
                  id="mod-descripcion"
                  rows={4}
                  value={descripcion}
                  onChange={(e) => setDescripcion(e.target.value.toUpperCase())}
                  placeholder="Opcional"
                  className="rounded border border-gray-400 px-3 py-2 text-sm uppercase focus:border-black focus:outline-none"
                />
              </div>

              <div className="flex flex-col">
                <label htmlFor="mod-opcion-respuesta" className="mb-1 text-sm font-medium">
                  Opción de Respuesta <span aria-hidden="true">(*)</span>
                </label>
                <select
                  id="mod-opcion-respuesta"
                  value={idOpcionRespuesta}
                  onChange={(e) => handleCambioOpcionRespuesta(e.target.value)}
                  className="rounded border border-gray-400 bg-white px-3 py-2 text-sm focus:border-black focus:outline-none"
                >
                  <option value="">Seleccione una opción</option>
                  {opcionesRespuesta.map((op) => (
                    <option key={op.idOpcionRespuesta} value={op.idOpcionRespuesta}>
                      {op.nombre}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            <div>
              <h2 className="mb-2 text-sm font-semibold">Ponderaciones por ítem</h2>
              <div className="overflow-x-auto rounded border border-gray-400">
                <table className="w-full border-collapse text-left text-sm">
                  <thead>
                    <tr className="border-b border-gray-400 bg-gray-100">
                      <th className="border-r border-gray-300 px-4 py-2 font-semibold">Orden</th>
                      <th className="border-r border-gray-300 px-4 py-2 font-semibold">Descripción</th>
                      <th className="px-4 py-2 font-semibold">Ponderación</th>
                    </tr>
                  </thead>
                  <tbody>
                    {itemsPonderacion.length === 0 ? (
                      <tr>
                        <td colSpan={3} className="px-4 py-4 text-center text-gray-600">
                          Seleccione una opción de respuesta para ver sus ítems.
                        </td>
                      </tr>
                    ) : (
                      itemsPonderacion.map((item, idx) => (
                        <tr key={item.idItemOpcion ?? idx} className="border-b border-gray-200 last:border-b-0">
                          <td className="border-r border-gray-200 px-4 py-2">{item.ordenVisualizacion}</td>
                          <td className="border-r border-gray-200 px-4 py-2">{item.descripcion}</td>
                          <td className="px-4 py-2">
                            <input
                              type="number"
                              min={0}
                              step="any"
                              value={item.ponderacion}
                              onChange={(e) => handleCambioPonderacion(idx, e.target.value)}
                              className="w-28 rounded border border-gray-400 px-2 py-1"
                            />
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>

            <div className="flex justify-end gap-3 pt-2">
              <button
                type="button"
                onClick={() => router.push("/api/preguntas")}
                className="rounded bg-black px-6 py-2 text-sm font-medium text-white hover:bg-gray-800"
              >
                Cancelar
              </button>
              <button
                type="submit"
                disabled={enviando}
                className="rounded bg-black px-6 py-2 text-sm font-medium text-white hover:bg-gray-800 disabled:opacity-50"
              >
                {enviando ? "Guardando..." : "Aceptar"}
              </button>
            </div>
          </form>
        )}
      </div>
    </main>
  );
}

export default function ModificarPreguntaPage() {
  return (
    <SessionGuard rolRequerido="CONSULTOR">
      <Suspense
        fallback={
          <main className="flex min-h-screen items-center justify-center bg-white p-8 text-black">
            Cargando...
          </main>
        }
      >
        <ModificarPreguntaContent />
      </Suspense>
    </SessionGuard>
  );
}