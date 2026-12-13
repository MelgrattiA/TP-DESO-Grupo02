"use client";

import { useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";

import SessionGuard from "../../../../components/SessionGuard";
import { crearFactor, obtenerOrdenesDisponibles } from "../../../../lib/factoresApi";
import { obtenerCompetencias } from "../../../../lib/preguntasApi";

const FORMULARIO_INICIAL = {
  codigo: "",
  nombre: "",
  descripcion: "",
  codigoCompetencia: "",
  nroOrden: "",
};

function validar(formulario) {
  const errores = {};
  const codigo = Number(formulario.codigo);

  if (!formulario.codigo.trim()) {
    errores.codigo = "Ingrese el código del factor.";
  } else if (!Number.isInteger(codigo) || codigo <= 0) {
    errores.codigo = "El código debe ser un entero positivo.";
  }
  if (!formulario.nombre.trim()) {
    errores.nombre = "Ingrese el nombre del factor.";
  } else if (formulario.nombre.trim().length > 255) {
    errores.nombre = "El nombre no puede superar los 255 caracteres.";
  }
  if (!formulario.descripcion.trim()) {
    errores.descripcion = "Ingrese la descripción del factor.";
  } else if (formulario.descripcion.trim().length > 255) {
    errores.descripcion = "La descripción no puede superar los 255 caracteres.";
  }
  if (!formulario.codigoCompetencia) {
    errores.codigoCompetencia = "Seleccione una competencia.";
  }
  if (!formulario.nroOrden) {
    errores.nroOrden = "Seleccione un número de orden.";
  }

  return errores;
}

function erroresDelServidor(error) {
  const errores = error?.payload?.errores;
  if (!errores || typeof errores !== "object") {
    return {};
  }
  return Object.fromEntries(
    Object.entries(errores).map(([campo, mensajes]) => [
      campo,
      Array.isArray(mensajes) ? mensajes.join(" ") : String(mensajes),
    ]),
  );
}

function AltaFactorPageContent() {
  const router = useRouter();
  const [formulario, setFormulario] = useState(FORMULARIO_INICIAL);
  const [competencias, setCompetencias] = useState([]);
  const [ordenesDisponibles, setOrdenesDisponibles] = useState([]);
  const [cargandoCompetencias, setCargandoCompetencias] = useState(true);
  const [cargandoOrdenes, setCargandoOrdenes] = useState(false);
  const [enviando, setEnviando] = useState(false);
  const [erroresCampo, setErroresCampo] = useState({});
  const [mensajeError, setMensajeError] = useState("");
  const [mensajeExito, setMensajeExito] = useState("");
  const controladorOrdenes = useRef(null);

  useEffect(() => {
    const controlador = new AbortController();
    obtenerCompetencias(controlador.signal)
      .then(setCompetencias)
      .catch((error) => {
        if (error.name !== "AbortError") {
          setMensajeError(
            error.message || "No se pudieron cargar las competencias.",
          );
        }
      })
      .finally(() => {
        if (!controlador.signal.aborted) {
          setCargandoCompetencias(false);
        }
      });

    return () => {
      controlador.abort();
      controladorOrdenes.current?.abort();
    };
  }, []);

  const cambiarCompetencia = async (codigoCompetencia) => {
    controladorOrdenes.current?.abort();
    setFormulario((anterior) => ({
      ...anterior,
      codigoCompetencia,
      nroOrden: "",
    }));
    setOrdenesDisponibles([]);
    setMensajeError("");
    setErroresCampo((anteriores) => ({
      ...anteriores,
      codigoCompetencia: "",
      nroOrden: "",
    }));

    if (!codigoCompetencia) {
      setCargandoOrdenes(false);
      return;
    }

    const controlador = new AbortController();
    controladorOrdenes.current = controlador;
    setCargandoOrdenes(true);
    try {
      const ordenes = await obtenerOrdenesDisponibles(
        codigoCompetencia,
        controlador.signal,
      );
      setOrdenesDisponibles(ordenes);
      setFormulario((anterior) => ({
        ...anterior,
        nroOrden: ordenes.length === 1 ? String(ordenes[0]) : "",
      }));
    } catch (error) {
      if (error.name !== "AbortError") {
        setMensajeError(
          error.message || "No se pudieron cargar los números de orden.",
        );
      }
    } finally {
      if (!controlador.signal.aborted) {
        setCargandoOrdenes(false);
      }
    }
  };

  const actualizarCampo = (campo, valor) => {
    setFormulario((anterior) => ({ ...anterior, [campo]: valor }));
    setErroresCampo((anteriores) => ({ ...anteriores, [campo]: "" }));
    setMensajeError("");
    setMensajeExito("");
  };

  const aceptar = async (evento) => {
    evento.preventDefault();
    setMensajeError("");
    setMensajeExito("");
    const errores = validar(formulario);
    setErroresCampo(errores);
    if (Object.keys(errores).length > 0) {
      return;
    }

    setEnviando(true);
    try {
      const factor = await crearFactor({
        codigo: Number(formulario.codigo),
        nombre: formulario.nombre,
        descripcion: formulario.descripcion,
        codigoCompetencia: Number(formulario.codigoCompetencia),
        nroOrden: Number(formulario.nroOrden),
      });
      setMensajeExito(
        `El factor ${factor.nombre} se creó correctamente. ¿Desea cargar otro?`,
      );
    } catch (error) {
      const erroresServidor = erroresDelServidor(error);
      setErroresCampo(erroresServidor);
      const detalle = error.message || "No se pudo crear el factor.";
      const campoDuplicado =
        error.status === 409
          ? /código/i.test(detalle)
            ? "codigo"
            : /nombre/i.test(detalle)
              ? "nombre"
              : /orden/i.test(detalle)
                ? "nroOrden"
                : null
          : null;

      if (campoDuplicado) {
        setErroresCampo({ [campoDuplicado]: detalle });
        setMensajeError("");
      } else {
        setMensajeError(detalle);
      }

      if (
        error.status === 409 &&
        /orden/i.test(detalle) &&
        formulario.codigoCompetencia
      ) {
        try {
          const ordenes = await obtenerOrdenesDisponibles(
            formulario.codigoCompetencia,
          );
          setOrdenesDisponibles(ordenes);
          setFormulario((anterior) => ({
            ...anterior,
            nroOrden: ordenes.includes(Number(anterior.nroOrden))
              ? anterior.nroOrden
              : "",
          }));
          setErroresCampo((anteriores) => ({
            ...anteriores,
            nroOrden: detalle,
          }));
        } catch (errorOrdenes) {
          setMensajeError(
            `${detalle} No se pudieron actualizar las opciones de orden: ${
              errorOrdenes.message || "error inesperado"
            }`,
          );
        }
      }
    } finally {
      setEnviando(false);
    }
  };

  const cargarOtro = () => {
    controladorOrdenes.current?.abort();
    setFormulario(FORMULARIO_INICIAL);
    setOrdenesDisponibles([]);
    setErroresCampo({});
    setMensajeError("");
    setMensajeExito("");
  };

  return (
    <main className="min-h-screen bg-white px-6 py-10 text-black">
      <section className="mx-auto max-w-3xl">
        <h1 className="mb-8 text-4xl font-semibold">Alta de factor</h1>

        <form onSubmit={aceptar} noValidate>
          <div className="grid gap-5 sm:grid-cols-2">
            <label className="flex flex-col gap-1">
              <span className="text-sm font-medium">Código</span>
              <input
                type="number"
                min="1"
                step="1"
                value={formulario.codigo}
                onChange={(evento) => actualizarCampo("codigo", evento.target.value)}
                aria-invalid={Boolean(erroresCampo.codigo)}
                className="rounded border border-gray-400 px-3 py-2 focus:border-black focus:outline-none"
              />
              {erroresCampo.codigo && (
                <p className="mt-1 text-xs font-medium text-rose-700">
                  {erroresCampo.codigo}
                </p>
              )}
            </label>

            <label className="flex flex-col gap-1">
              <span className="text-sm font-medium">Nombre</span>
              <input
                type="text"
                maxLength={255}
                value={formulario.nombre}
                onChange={(evento) =>
                  actualizarCampo("nombre", evento.target.value.toUpperCase())
                }
                aria-invalid={Boolean(erroresCampo.nombre)}
                className="rounded border border-gray-400 px-3 py-2 focus:border-black focus:outline-none"
              />
              {erroresCampo.nombre && (
                <p className="mt-1 text-xs font-medium text-rose-700">
                  {erroresCampo.nombre}
                </p>
              )}
            </label>

            <label className="flex flex-col gap-1 sm:col-span-2">
              <span className="text-sm font-medium">Descripción</span>
              <textarea
                maxLength={255}
                rows={3}
                value={formulario.descripcion}
                onChange={(evento) =>
                  actualizarCampo(
                    "descripcion",
                    evento.target.value.toUpperCase(),
                  )
                }
                aria-invalid={Boolean(erroresCampo.descripcion)}
                className="resize-y rounded border border-gray-400 px-3 py-2 focus:border-black focus:outline-none"
              />
              {erroresCampo.descripcion && (
                <p className="mt-1 text-xs font-medium text-rose-700">
                  {erroresCampo.descripcion}
                </p>
              )}
            </label>

            <label className="flex flex-col gap-1">
              <span className="text-sm font-medium">Competencia</span>
              <select
                value={formulario.codigoCompetencia}
                onChange={(evento) => cambiarCompetencia(evento.target.value)}
                disabled={cargandoCompetencias || competencias.length === 0}
                aria-invalid={Boolean(erroresCampo.codigoCompetencia)}
                className="rounded border border-gray-400 bg-white px-3 py-2 focus:border-black focus:outline-none disabled:bg-gray-100"
              >
                <option value="">
                  {cargandoCompetencias
                    ? "Cargando competencias..."
                    : "Seleccione una competencia"}
                </option>
                {competencias.map((competencia, index) => {
                  const codigo =
                    typeof competencia === "string"
                      ? competencia
                      : competencia.codigo ?? index;
                  const nombre =
                    typeof competencia === "string"
                      ? competencia
                      : competencia.nombre;
                  return (
                    <option key={codigo} value={codigo}>
                      {nombre}
                    </option>
                  );
                })}
              </select>
              {erroresCampo.codigoCompetencia && (
                <p className="mt-1 text-xs font-medium text-rose-700">
                  {erroresCampo.codigoCompetencia}
                </p>
              )}
            </label>

            <label className="flex flex-col gap-1">
              <span className="text-sm font-medium">Nro. de orden</span>
              <select
                value={formulario.nroOrden}
                onChange={(evento) => actualizarCampo("nroOrden", evento.target.value)}
                disabled={!formulario.codigoCompetencia || cargandoOrdenes}
                aria-invalid={Boolean(erroresCampo.nroOrden)}
                className="rounded border border-gray-400 bg-white px-3 py-2 focus:border-black focus:outline-none disabled:bg-gray-100"
              >
                <option value="">
                  {cargandoOrdenes
                    ? "Cargando órdenes..."
                    : "Seleccione un orden disponible"}
                </option>
                {ordenesDisponibles.map((orden) => (
                  <option key={orden} value={orden}>
                    {orden}
                  </option>
                ))}
              </select>
              {erroresCampo.nroOrden && (
                <p className="mt-1 text-xs font-medium text-rose-700">
                  {erroresCampo.nroOrden}
                </p>
              )}
            </label>
          </div>

          {mensajeError && !Object.values(erroresCampo).some(Boolean) && (
            <div
              role="alert"
              className="mb-5 rounded-lg bg-rose-100 px-4 py-3 text-sm text-rose-900"
            >
              <p>{mensajeError}</p>
            </div>
          )}

          {mensajeExito && (
            <div
              role="dialog"
              aria-modal="true"
              aria-labelledby="alta-factor-exitosa-titulo"
              className="fixed inset-0 z-10 flex items-center justify-center bg-black/40 p-4"
            >
              <section className="w-full max-w-md rounded-lg bg-white p-6 shadow-xl">
                <h2
                  id="alta-factor-exitosa-titulo"
                  className="text-lg font-semibold"
                >
                  Factor creado exitosamente
                </h2>
                <p className="mt-2 text-sm">{mensajeExito}</p>
                <div className="mt-6 flex justify-end gap-3">
                  <button
                    type="button"
                    onClick={() => router.push("/api/factores")}
                    className="rounded bg-black px-5 py-2 text-sm font-medium text-white hover:bg-gray-800"
                  >
                    No
                  </button>
                  <button
                    type="button"
                    onClick={cargarOtro}
                    className="rounded bg-black px-5 py-2 text-sm font-medium text-white hover:bg-gray-800"
                  >
                    Sí
                  </button>
                </div>
              </section>
            </div>
          )}

          {!mensajeExito && (
            <div className="mt-8 flex justify-between">
              <button
                type="button"
                onClick={() => router.push("/api/factores")}
                className="rounded border border-gray-500 px-5 py-2 hover:bg-gray-100"
              >
                Cancelar
              </button>
              <button
                type="submit"
                disabled={enviando || cargandoOrdenes}
                className="rounded bg-black px-8 py-2 text-white hover:bg-gray-800 disabled:cursor-not-allowed disabled:opacity-50"
              >
                {enviando ? "Guardando..." : "Aceptar"}
              </button>
            </div>
          )}
        </form>
      </section>
    </main>
  );
}

export default function AltaFactorPage() {
  return (
    <SessionGuard rolRequerido="CONSULTOR">
      <AltaFactorPageContent />
    </SessionGuard>
  );
}
