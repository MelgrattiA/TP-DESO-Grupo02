"use client";

import { useCallback, useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";

import {
  buscarCompetencias,
  crearCompetencia,
} from "../../../lib/competenciasApi";
import SessionGuard from "../../../components/SessionGuard";

const MAX_INT32 = 2147483647;
const MAX_NOMBRE = 100;
const MAX_DESCRIPCION = 500;

const FORMULARIO_ALTA_INICIAL = {
  codigo: "",
  nombre: "",
  descripcion: "",
};

function validarEnteroPositivo(valor, obligatorio) {
  const texto = String(valor ?? "").trim();
  if (!texto) {
    return obligatorio ? "El código es obligatorio." : "";
  }
  if (!/^\d+$/.test(texto)) {
    return "El código debe ser un número entero mayor a cero.";
  }
  const numero = Number(texto);
  if (!Number.isSafeInteger(numero) || numero <= 0 || numero > MAX_INT32) {
    return "El código debe ser mayor a cero y válido.";
  }
  return "";
}

function validarCampoAlta(campo, valor) {
  if (campo === "codigo") {
    return validarEnteroPositivo(valor, true);
  }
  if (campo === "nombre") {
    const limpio = String(valor ?? "").trim();
    if (!limpio) {
      return "El nombre es obligatorio.";
    }
    if (limpio.length > MAX_NOMBRE) {
      return `El nombre no puede superar los ${MAX_NOMBRE} caracteres.`;
    }
    return "";
  }
  if (campo === "descripcion") {
    const limpio = String(valor ?? "").trim();
    if (limpio.length > MAX_DESCRIPCION) {
      return `La descripción no puede superar los ${MAX_DESCRIPCION} caracteres.`;
    }
    return "";
  }
  return "";
}

function validarFormularioAlta(formulario) {
  const errores = {};
  for (const campo of ["codigo", "nombre", "descripcion"]) {
    const mensaje = validarCampoAlta(campo, formulario[campo]);
    if (mensaje) {
      errores[campo] = mensaje;
    }
  }
  return errores;
}

function mapearErroresServidor(errores) {
  const resultado = {};
  for (const [campo, mensajes] of Object.entries(errores || {})) {
    const texto = Array.isArray(mensajes)
      ? mensajes.filter(Boolean).join(" ")
      : String(mensajes);
    if (texto) {
      resultado[campo] = texto;
    }
  }
  return resultado;
}

function mensajeError(error, respaldo) {
  if (error?.name === "AbortError") {
    return "";
  }
  if (error?.status === 401 || error?.status === 403) {
    return "";
  }
  if (error instanceof TypeError) {
    return "No se pudo conectar con el servidor backend.";
  }
  return error?.message || respaldo;
}

function GestionarCompetenciasPageContent() {
  const router = useRouter();

  // Filtros y estado del listado (CU12)
  const [filtroCodigo, setFiltroCodigo] = useState("");
  const [filtroNombre, setFiltroNombre] = useState("");
  const [errorFiltroCodigo, setErrorFiltroCodigo] = useState("");
  const [competencias, setCompetencias] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [hayFiltrosActivos, setHayFiltrosActivos] = useState(false);
  const [mensajeErrorBusqueda, setMensajeErrorBusqueda] = useState("");

  // Estado del alta de competencia (CU13)
  const [mostrarAlta, setMostrarAlta] = useState(false);
  const [formularioAlta, setFormularioAlta] = useState(FORMULARIO_ALTA_INICIAL);
  const [camposEditadosAlta, setCamposEditadosAlta] = useState({});
  const [erroresAlta, setErroresAlta] = useState({});
  const [creando, setCreando] = useState(false);
  const [mensajeErrorAlta, setMensajeErrorAlta] = useState("");
  const [mensajeExito, setMensajeExito] = useState("");

  const controladorBusqueda = useRef(null);
  const envioAltaEnCurso = useRef(false);
  const refFiltroCodigo = useRef(null);
  const refCodigoAlta = useRef(null);
  const refNombreAlta = useRef(null);
  const refDescripcionAlta = useRef(null);

  const cargarListado = useCallback(async (codigo, nombre) => {
    controladorBusqueda.current?.abort();
    const controlador = new AbortController();
    controladorBusqueda.current = controlador;

    setCargando(true);
    setMensajeErrorBusqueda("");

    try {
      const datos = await buscarCompetencias(codigo, nombre, controlador.signal);
      if (!controlador.signal.aborted) {
        setCompetencias(Array.isArray(datos) ? datos : []);
        setHayFiltrosActivos(Boolean(codigo.trim() || nombre.trim()));
      }
    } catch (error) {
      if (!controlador.signal.aborted && error?.name !== "AbortError") {
        const detalle = mensajeError(
          error,
          "No se pudieron cargar las competencias.",
        );
        if (detalle) {
          setMensajeErrorBusqueda(detalle);
        }
      }
    } finally {
      if (controladorBusqueda.current === controlador) {
        controladorBusqueda.current = null;
      }
      if (!controlador.signal.aborted) {
        setCargando(false);
      }
    }
  }, []);

  useEffect(() => {
    const controlador = new AbortController();
    controladorBusqueda.current = controlador;

    buscarCompetencias("", "", controlador.signal)
      .then((datos) => {
        if (!controlador.signal.aborted) {
          setCompetencias(Array.isArray(datos) ? datos : []);
          setHayFiltrosActivos(false);
        }
      })
      .catch((error) => {
        if (!controlador.signal.aborted && error?.name !== "AbortError") {
          const detalle = mensajeError(
            error,
            "No se pudieron cargar las competencias.",
          );
          if (detalle) {
            setMensajeErrorBusqueda(detalle);
          }
        }
      })
      .finally(() => {
        if (controladorBusqueda.current === controlador) {
          controladorBusqueda.current = null;
        }
        if (!controlador.signal.aborted) {
          setCargando(false);
        }
      });

    return () => {
      controlador.abort();
      controladorBusqueda.current?.abort();
    };
  }, []);

  const enfocarPrimerCampoInvalidoAlta = (errores) => {
    if (errores.codigo) {
      refCodigoAlta.current?.focus();
    } else if (errores.nombre) {
      refNombreAlta.current?.focus();
    } else if (errores.descripcion) {
      refDescripcionAlta.current?.focus();
    }
  };

  const manejarBuscar = async (evento) => {
    evento.preventDefault();
    setMensajeExito("");

    const errorCodigo = validarEnteroPositivo(filtroCodigo, false);
    if (errorCodigo) {
      setErrorFiltroCodigo(errorCodigo);
      refFiltroCodigo.current?.focus();
      return;
    }

    setErrorFiltroCodigo("");
    await cargarListado(filtroCodigo, filtroNombre);
  };

  const manejarLimpiarFiltros = async () => {
    setFiltroCodigo("");
    setFiltroNombre("");
    setErrorFiltroCodigo("");
    setMensajeErrorBusqueda("");
    await cargarListado("", "");
  };

  const alternarPanelAlta = () => {
    setMostrarAlta((abierto) => {
      const proximo = !abierto;
      if (proximo) {
        setMensajeExito("");
        window.requestAnimationFrame(() => {
          refCodigoAlta.current?.focus();
        });
      } else {
        setFormularioAlta(FORMULARIO_ALTA_INICIAL);
        setCamposEditadosAlta({});
        setErroresAlta({});
        setMensajeErrorAlta("");
      }
      return proximo;
    });
  };

  const actualizarCampoAlta = (campo, valor) => {
    setFormularioAlta((actual) => ({ ...actual, [campo]: valor }));
    setCamposEditadosAlta((actuales) => ({ ...actuales, [campo]: true }));
    setErroresAlta((actuales) => {
      if (!actuales[campo]) return actuales;
      return { ...actuales, [campo]: "" };
    });
    setMensajeErrorAlta("");
  };

  const validarCampoAltaAlSalir = (campo) => {
    if (!camposEditadosAlta[campo]) {
      return;
    }
    const mensaje = validarCampoAlta(campo, formularioAlta[campo]);
    setErroresAlta((actuales) => ({ ...actuales, [campo]: mensaje }));
  };

  const manejarCrearCompetencia = async (evento) => {
    evento.preventDefault();
    if (envioAltaEnCurso.current || creando) {
      return;
    }

    setMensajeErrorAlta("");
    setMensajeExito("");

    const errores = validarFormularioAlta(formularioAlta);
    setErroresAlta(errores);
    if (Object.keys(errores).length > 0) {
      enfocarPrimerCampoInvalidoAlta(errores);
      return;
    }

    envioAltaEnCurso.current = true;
    setCreando(true);

    const descripcionLimpia = formularioAlta.descripcion.trim();
    const solicitud = {
      codigo: Number(formularioAlta.codigo.trim()),
      nombre: formularioAlta.nombre.trim(),
      descripcion: descripcionLimpia || null,
    };

    try {
      const creada = await crearCompetencia(solicitud);
      setFormularioAlta(FORMULARIO_ALTA_INICIAL);
      setCamposEditadosAlta({});
      setErroresAlta({});
      setMensajeErrorAlta("");
      setMostrarAlta(false);
      setFiltroCodigo("");
      setFiltroNombre("");
      setErrorFiltroCodigo("");
      setMensajeExito(
        `Competencia "${creada.nombre}" (código ${creada.codigo}) dada de alta correctamente.`,
      );
      await cargarListado("", "");
    } catch (error) {
      const erroresServidor = mapearErroresServidor(error?.payload?.errores);
      if (Object.keys(erroresServidor).length > 0) {
        setErroresAlta(erroresServidor);
        enfocarPrimerCampoInvalidoAlta(erroresServidor);
      }
      const detalle = mensajeError(
        error,
        "No se pudo dar de alta la competencia.",
      );
      if (detalle) {
        setMensajeErrorAlta(detalle);
      }
    } finally {
      envioAltaEnCurso.current = false;
      setCreando(false);
    }
  };

  return (
    <div className="flex min-h-screen flex-col justify-between bg-white p-8 text-black">
      <div className="mx-auto w-full max-w-5xl">
        <header className="mb-8 flex items-center justify-between border-b border-gray-400 pb-3">
          <h1 className="text-4xl font-bold tracking-tight">
            Gestionar Competencias
          </h1>

          <div className="flex items-center gap-3 text-right">
            <div className="text-xs leading-tight text-gray-700">
              <p className="font-semibold">&lt;Nombre usuario&gt;</p>
              <p>[rol]</p>
            </div>
            <div
              aria-hidden="true"
              className="flex h-10 w-10 items-center justify-center border border-gray-500 text-gray-500"
            >
              ✕
            </div>
          </div>
        </header>

        {/* BÚSQUEDA DE COMPETENCIAS (CU12) */}
        <search>
          <h2 id="titulo-busqueda-competencias" className="sr-only">
            Buscar competencias
          </h2>
          <form
            onSubmit={manejarBuscar}
            aria-labelledby="titulo-busqueda-competencias"
            noValidate
          >
            <div className="mb-6 grid grid-cols-1 gap-8 md:grid-cols-2">
              <div className="flex flex-col">
                <label
                  htmlFor="filtro-codigo"
                  className="mb-1 text-xs font-medium"
                >
                  Código
                </label>
                <input
                  ref={refFiltroCodigo}
                  id="filtro-codigo"
                  name="codigo"
                  type="text"
                  inputMode="numeric"
                  autoCorrect="off"
                  autoCapitalize="none"
                  spellCheck={false}
                  placeholder="Ej.: 10"
                  value={filtroCodigo}
                  onChange={(evento) => {
                    setFiltroCodigo(evento.target.value);
                    if (errorFiltroCodigo) {
                      setErrorFiltroCodigo("");
                    }
                  }}
                  onBlur={() => {
                    if (filtroCodigo.trim()) {
                      setErrorFiltroCodigo(
                        validarEnteroPositivo(filtroCodigo, false),
                      );
                    }
                  }}
                  aria-invalid={errorFiltroCodigo ? "true" : "false"}
                  aria-describedby={
                    errorFiltroCodigo ? "error-filtro-codigo" : undefined
                  }
                  className="rounded border border-gray-400 px-3 py-1.5 text-sm focus:border-black focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
                />
                {errorFiltroCodigo && (
                  <p
                    id="error-filtro-codigo"
                    className="mt-1 text-xs text-rose-700"
                  >
                    {errorFiltroCodigo}
                  </p>
                )}
              </div>

              <div className="flex flex-col">
                <label
                  htmlFor="filtro-nombre"
                  className="mb-1 text-xs font-medium"
                >
                  Nombre de competencia
                </label>
                <input
                  id="filtro-nombre"
                  name="nombre"
                  type="text"
                  maxLength={MAX_NOMBRE}
                  autoCorrect="off"
                  spellCheck={false}
                  placeholder="Ej.: Liderazgo"
                  value={filtroNombre}
                  onChange={(evento) => setFiltroNombre(evento.target.value)}
                  className="rounded border border-gray-400 px-3 py-1.5 text-sm focus:border-black focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
                />
              </div>
            </div>

            <div className="mb-6 flex flex-wrap items-center justify-between gap-3">
              <div className="flex items-center gap-3">
                <button
                  type="submit"
                  disabled={cargando}
                  className="cursor-pointer rounded bg-black px-8 py-2 text-sm font-medium text-white hover:bg-gray-800 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black disabled:cursor-not-allowed disabled:opacity-50"
                >
                  {cargando ? "Buscando..." : "Buscar"}
                </button>
                <button
                  type="button"
                  onClick={manejarLimpiarFiltros}
                  disabled={cargando}
                  className="cursor-pointer rounded border border-gray-500 bg-white px-6 py-2 text-sm font-medium text-black hover:bg-gray-100 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black disabled:cursor-not-allowed disabled:opacity-50"
                >
                  Limpiar
                </button>
              </div>

              <button
                type="button"
                onClick={alternarPanelAlta}
                aria-expanded={mostrarAlta}
                aria-controls="panel-alta-competencia"
                className="cursor-pointer rounded bg-black px-8 py-2 text-sm font-medium text-white hover:bg-gray-800 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
              >
                {mostrarAlta ? "Ocultar formulario" : "Nuevo"}
              </button>
            </div>
          </form>
        </search>

        {/* MENSAJE DE ÉXITO */}
        {mensajeExito && (
          <div className="my-4 flex justify-center">
            <div
              role="status"
              className="w-full max-w-xl rounded-lg border border-emerald-500 bg-emerald-50 px-5 py-3 text-center text-sm font-medium text-emerald-900"
            >
              {mensajeExito}
            </div>
          </div>
        )}

        {/* MENSAJE DE ERROR DE BÚSQUEDA */}
        {mensajeErrorBusqueda && (
          <div className="my-4 flex justify-center">
            <div
              role="alert"
              onClick={() => setMensajeErrorBusqueda("")}
              title="Clic para cerrar"
              className="max-w-md cursor-pointer rounded-xl bg-rose-500 px-6 py-4 text-center text-sm font-medium text-black shadow-lg"
            >
              {mensajeErrorBusqueda}
            </div>
          </div>
        )}

        {/* FORMULARIO DE ALTA DE COMPETENCIA (CU13) */}
        {mostrarAlta && (
          <section
            id="panel-alta-competencia"
            aria-labelledby="titulo-alta-competencia"
            className="mb-8 rounded-lg border border-gray-500 bg-gray-50 p-6"
          >
            <h2
              id="titulo-alta-competencia"
              className="mb-4 text-lg font-semibold"
            >
              Alta de Competencia
            </h2>

            {mensajeErrorAlta && (
              <div
                role="alert"
                className="mb-4 rounded-lg bg-rose-500 px-5 py-3 text-sm font-medium text-black shadow"
              >
                {mensajeErrorAlta}
              </div>
            )}

            <form
              onSubmit={manejarCrearCompetencia}
              aria-labelledby="titulo-alta-competencia"
              noValidate
            >
              <div className="grid grid-cols-1 gap-6 md:grid-cols-2">
                <div className="flex flex-col">
                  <label
                    htmlFor="alta-codigo"
                    className="mb-1 text-xs font-medium"
                  >
                    Código <span aria-hidden="true">(*)</span>
                  </label>
                  <input
                    ref={refCodigoAlta}
                    id="alta-codigo"
                    name="codigo"
                    type="text"
                    inputMode="numeric"
                    required
                    autoCorrect="off"
                    autoCapitalize="none"
                    spellCheck={false}
                    disabled={creando}
                    placeholder="Ej.: 20"
                    value={formularioAlta.codigo}
                    onChange={(evento) =>
                      actualizarCampoAlta("codigo", evento.target.value)
                    }
                    onBlur={() => validarCampoAltaAlSalir("codigo")}
                    aria-invalid={erroresAlta.codigo ? "true" : "false"}
                    aria-describedby={
                      erroresAlta.codigo
                        ? "hint-alta-codigo error-alta-codigo"
                        : "hint-alta-codigo"
                    }
                    className="rounded border border-gray-400 bg-white px-3 py-1.5 text-sm focus:border-black focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black disabled:bg-gray-100"
                  />
                  <span
                    id="hint-alta-codigo"
                    className="mt-1 text-xs text-gray-600"
                  >
                    Número entero positivo y único.
                  </span>
                  {erroresAlta.codigo && (
                    <p
                      id="error-alta-codigo"
                      className="mt-1 text-xs font-medium text-rose-700"
                    >
                      {erroresAlta.codigo}
                    </p>
                  )}
                </div>

                <div className="flex flex-col">
                  <label
                    htmlFor="alta-nombre"
                    className="mb-1 text-xs font-medium"
                  >
                    Nombre <span aria-hidden="true">(*)</span>
                  </label>
                  <input
                    ref={refNombreAlta}
                    id="alta-nombre"
                    name="nombre"
                    type="text"
                    required
                    maxLength={MAX_NOMBRE}
                    disabled={creando}
                    placeholder="Ej.: Comunicación efectiva"
                    value={formularioAlta.nombre}
                    onChange={(evento) =>
                      actualizarCampoAlta("nombre", evento.target.value)
                    }
                    onBlur={() => validarCampoAltaAlSalir("nombre")}
                    aria-invalid={erroresAlta.nombre ? "true" : "false"}
                    aria-describedby={
                      erroresAlta.nombre
                        ? "hint-alta-nombre error-alta-nombre"
                        : "hint-alta-nombre"
                    }
                    className="rounded border border-gray-400 bg-white px-3 py-1.5 text-sm focus:border-black focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black disabled:bg-gray-100"
                  />
                  <span
                    id="hint-alta-nombre"
                    className="mt-1 text-xs text-gray-600"
                  >
                    Máximo {MAX_NOMBRE} caracteres.
                  </span>
                  {erroresAlta.nombre && (
                    <p
                      id="error-alta-nombre"
                      className="mt-1 text-xs font-medium text-rose-700"
                    >
                      {erroresAlta.nombre}
                    </p>
                  )}
                </div>
              </div>

              <div className="mt-5 flex flex-col">
                <label
                  htmlFor="alta-descripcion"
                  className="mb-1 text-xs font-medium"
                >
                  Descripción (opcional)
                </label>
                <textarea
                  ref={refDescripcionAlta}
                  id="alta-descripcion"
                  name="descripcion"
                  rows={3}
                  maxLength={MAX_DESCRIPCION}
                  disabled={creando}
                  placeholder="Detalle breve de la competencia..."
                  value={formularioAlta.descripcion}
                  onChange={(evento) =>
                    actualizarCampoAlta("descripcion", evento.target.value)
                  }
                  onBlur={() => validarCampoAltaAlSalir("descripcion")}
                  aria-invalid={erroresAlta.descripcion ? "true" : "false"}
                  aria-describedby={
                    erroresAlta.descripcion
                      ? "hint-alta-descripcion error-alta-descripcion"
                      : "hint-alta-descripcion"
                  }
                  className="resize-y rounded border border-gray-400 bg-white px-3 py-1.5 text-sm focus:border-black focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black disabled:bg-gray-100"
                />
                <span
                  id="hint-alta-descripcion"
                  className="mt-1 text-xs text-gray-600"
                >
                  {formularioAlta.descripcion.length}/{MAX_DESCRIPCION}{" "}
                  caracteres.
                </span>
                {erroresAlta.descripcion && (
                  <p
                    id="error-alta-descripcion"
                    className="mt-1 text-xs font-medium text-rose-700"
                  >
                    {erroresAlta.descripcion}
                  </p>
                )}
              </div>

              <div className="mt-6 flex flex-wrap items-center justify-end gap-3">
                <button
                  type="button"
                  onClick={alternarPanelAlta}
                  disabled={creando}
                  className="cursor-pointer rounded border border-gray-500 bg-white px-6 py-2 text-sm font-medium text-black hover:bg-gray-100 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black disabled:cursor-not-allowed disabled:opacity-50"
                >
                  Cancelar
                </button>
                <button
                  type="submit"
                  disabled={creando}
                  className="cursor-pointer rounded bg-black px-8 py-2 text-sm font-medium text-white hover:bg-gray-800 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black disabled:cursor-not-allowed disabled:opacity-50"
                >
                  {creando ? "Guardando..." : "Guardar competencia"}
                </button>
              </div>
            </form>
          </section>
        )}

        {/* TABLA DE COMPETENCIAS (CU12) */}
        <section className="mt-6 space-y-2">
          <div className="flex items-center justify-between">
            <h2
              id="titulo-tabla-competencias"
              className="text-sm font-medium"
            >
              {hayFiltrosActivos
                ? `Competencias coincidentes (${competencias.length}):`
                : `Competencias registradas (${competencias.length}):`}
            </h2>
          </div>

          {cargando ? (
            <div
              role="status"
              className="border border-gray-500 px-3 py-4 text-sm text-gray-600"
            >
              Cargando competencias...
            </div>
          ) : competencias.length === 0 ? (
            <div className="border border-gray-500 px-3 py-4 text-sm text-gray-600">
              {hayFiltrosActivos
                ? "No se encontraron competencias que coincidan con los criterios ingresados."
                : "No hay competencias activas registradas."}
            </div>
          ) : (
            <div
              tabIndex={0}
              role="region"
              aria-labelledby="titulo-tabla-competencias"
              className="max-h-96 overflow-auto border border-gray-500 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
            >
              <table className="w-full border-collapse text-left text-sm">
                <thead className="sticky top-0 bg-gray-100 text-xs font-semibold">
                  <tr>
                    <th
                      scope="col"
                      className="w-28 border-b border-r border-gray-500 px-3 py-2"
                    >
                      Código
                    </th>
                    <th
                      scope="col"
                      className="border-b border-r border-gray-500 px-3 py-2"
                    >
                      Nombre
                    </th>
                    <th
                      scope="col"
                      className="border-b border-gray-500 px-3 py-2"
                    >
                      Descripción
                    </th>
                  </tr>
                </thead>
                <tbody>
                  {competencias.map((competencia) => (
                    <tr key={competencia.codigo} className="hover:bg-gray-50">
                      <td className="border-b border-r border-gray-300 px-3 py-2 font-medium">
                        {competencia.codigo}
                      </td>
                      <td className="border-b border-r border-gray-300 px-3 py-2">
                        {competencia.nombre}
                      </td>
                      <td className="border-b border-gray-300 px-3 py-2 text-gray-700">
                        {competencia.descripcion ? (
                          competencia.descripcion
                        ) : (
                          <span className="italic text-gray-500">
                            Sin descripción
                          </span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </div>

      <footer className="mx-auto w-full max-w-5xl pt-12">
        <button
          type="button"
          onClick={() => router.push("/menu")}
          className="cursor-pointer rounded bg-black px-9 py-2 text-sm font-medium text-white hover:bg-gray-800 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
        >
          Salir
        </button>
      </footer>
    </div>
  );
}

export default function GestionarCompetenciasPage() {
  return (
    <SessionGuard rolRequerido="CONSULTOR">
      <GestionarCompetenciasPageContent />
    </SessionGuard>
  );
}

