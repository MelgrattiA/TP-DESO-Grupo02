"use client";

import { useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";
import SessionGuard from "../../../../components/SessionGuard";
import { importarCandidatos } from "../../../../lib/candidatosApi";

const RUTA_PRINCIPAL = "/menu";

function formatearTiempo(segundos) {
  const m = String(Math.floor(segundos / 60)).padStart(2, "0");
  const s = String(segundos % 60).padStart(2, "0");
  return `${m}:${s}`;
}

function ImportarCandidatosPageContent() {
  const router = useRouter();
  const abortRef = useRef(null);
  const inputRef = useRef(null);

  const [archivo, setArchivo] = useState(null);
  const [importando, setImportando] = useState(false);
  const [segundos, setSegundos] = useState(0);
  const [estadisticas, setEstadisticas] = useState(null);
  const [errorMensaje, setErrorMensaje] = useState("");

  // Reloj de la importación en curso.
  useEffect(() => {
    if (!importando) return undefined;
    const intervalo = setInterval(() => setSegundos((s) => s + 1), 1000);
    return () => clearInterval(intervalo);
  }, [importando]);

  // Al salir de la pantalla se deja de esperar la respuesta.
  useEffect(() => () => abortRef.current?.abort(), []);

  const handleArchivo = (event) => {
    const elegido = event.target.files?.[0] ?? null;
    setErrorMensaje("");
    if (elegido && !elegido.name.toLowerCase().endsWith(".csv")) {
      setArchivo(null);
      setErrorMensaje("El archivo debe tener extensión .csv.");
      if (inputRef.current) inputRef.current.value = "";
      return;
    }
    setArchivo(elegido);
  };

  const handleImportar = async () => {
    if (!archivo) {
      setErrorMensaje("Debe seleccionar un archivo CSV.");
      return;
    }

    const controlador = new AbortController();
    abortRef.current = controlador;
    setErrorMensaje("");
    setSegundos(0);
    setImportando(true);

    try {
      setEstadisticas(await importarCandidatos(archivo, controlador.signal));
    } catch (err) {
      if (err?.name === "AbortError") return;
      setErrorMensaje(err?.message || "No se pudo importar el archivo.");
    } finally {
      setImportando(false);
    }
  };

  // Cancelar vuelve a la pantalla principal en cualquier momento.
  const handleCancelar = () => {
    abortRef.current?.abort();
    router.push(RUTA_PRINCIPAL);
  };

  const handleAceptar = () => {
    setEstadisticas(null);
    router.push(RUTA_PRINCIPAL);
  };

  return (
    <div className="flex min-h-screen flex-col justify-between bg-white p-8 text-black">
      <div className="mx-auto w-full max-w-5xl">
        <header className="mb-8 flex items-center justify-between border-b border-gray-400 pb-3">
          <h1 className="text-4xl font-bold tracking-tight">
            Importar Candidatos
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

        <section aria-labelledby="titulo-importacion">
          <h2 id="titulo-importacion" className="sr-only">
            Seleccionar archivo CSV
          </h2>

          <label htmlFor="archivo-csv" className="mb-1 block text-xs font-medium">
            Archivo CSV (columnas separadas por punto y coma)
          </label>
          <input
            ref={inputRef}
            id="archivo-csv"
            type="file"
            accept=".csv,text/csv"
            onChange={handleArchivo}
            disabled={importando || estadisticas !== null}
            className="block w-full max-w-xl rounded border border-gray-400 px-3 py-1.5 text-sm focus:border-black focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black disabled:bg-gray-100"
          />

          {importando && (
            <div className="mt-6 max-w-xl" role="status" aria-live="polite">
              <div className="mb-2 flex items-center justify-between text-sm">
                <span>Importando candidatos, por favor espere...</span>
                <span className="font-mono" aria-label="Tiempo transcurrido">
                  ⏱ {formatearTiempo(segundos)}
                </span>
              </div>
              {/* Barra indeterminada: el backend no informa porcentaje de avance. */}
              <div className="h-3 w-full overflow-hidden rounded bg-gray-200">
                <div className="h-full w-1/3 animate-[importar-barra_1.2s_ease-in-out_infinite] rounded bg-black" />
              </div>
            </div>
          )}

          <div className="mt-8 flex items-center gap-3">
            <button
              type="button"
              onClick={handleImportar}
              disabled={!archivo || importando || estadisticas !== null}
              className="cursor-pointer rounded bg-black px-8 py-2 text-sm font-medium text-white hover:bg-gray-800 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black disabled:cursor-not-allowed disabled:opacity-50"
            >
              Importar
            </button>
            <button
              type="button"
              onClick={handleCancelar}
              className="cursor-pointer rounded border border-gray-500 bg-white px-6 py-2 text-sm font-medium text-black hover:bg-gray-100 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
            >
              Cancelar
            </button>
          </div>
        </section>

        {/* CARTEL ROJO DE ERROR (CLIC PARA CERRAR) */}
        {errorMensaje && (
          <div className="my-6 flex justify-center">
            <div
              role="alert"
              onClick={() => setErrorMensaje("")}
              title="Clic para cerrar"
              className="max-w-2xl cursor-pointer whitespace-pre-line rounded-xl bg-rose-500 px-6 py-4 text-center text-sm font-medium text-black shadow-lg"
            >
              {errorMensaje}
            </div>
          </div>
        )}
      </div>

      {/* MODAL VERDE DE ÉXITO CON ESTADÍSTICAS Y BOTÓN "ACEPTAR" */}
      {estadisticas && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/20 p-4">
          <div
            role="dialog"
            aria-modal="true"
            aria-labelledby="titulo-exito"
            className="flex w-full max-w-md flex-col items-center gap-5 rounded-2xl bg-emerald-400 px-8 py-6 text-center text-black shadow-2xl"
          >
            <p id="titulo-exito" className="text-sm font-medium">
              La importación de candidatos se realizó con éxito.
            </p>
            <ul className="text-sm">
              <li>
                Cantidad Candidatos creados:{" "}
                <strong>{estadisticas.candidatosCreados}</strong>
              </li>
              <li>
                Cantidad Candidatos actualizados:{" "}
                <strong>{estadisticas.candidatosActualizados}</strong>
              </li>
              <li>
                Cantidad Candidatos eliminados:{" "}
                <strong>{estadisticas.candidatosEliminados}</strong>
              </li>
            </ul>
            <button
              type="button"
              onClick={handleAceptar}
              autoFocus
              className="rounded bg-black px-8 py-2 text-sm font-medium text-white transition hover:bg-gray-800"
            >
              Aceptar
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

export default function ImportarCandidatosPage() {
  return (
    <SessionGuard rolRequerido="CONSULTOR">
      <ImportarCandidatosPageContent />
    </SessionGuard>
  );
}
