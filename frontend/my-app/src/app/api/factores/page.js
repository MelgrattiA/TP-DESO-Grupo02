"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";

import { buscarFactores } from "../../../lib/factoresApi";
import { obtenerCompetencias } from "../../../lib/preguntasApi";

export default function GestorFactoresPage() {
  const router = useRouter();
  const [competenciasDisponibles, setCompetenciasDisponibles] = useState([]);
  const [cargandoCompetencias, setCargandoCompetencias] = useState(true);
  const [errorCompetencias, setErrorCompetencias] = useState("");
  const [competencia, setCompetencia] = useState("");
  const [nombreFactor, setNombreFactor] = useState("");
  const [factores, setFactores] = useState([]);
  const [busquedaRealizada, setBusquedaRealizada] = useState(false);
  const [cargando, setCargando] = useState(false);
  const [mensajeError, setMensajeError] = useState("");

  useEffect(() => {
    const controlador = new AbortController();

    obtenerCompetencias(controlador.signal)
      .then(setCompetenciasDisponibles)
      .catch((error) => {
        if (error.name !== "AbortError") {
          setErrorCompetencias(
            error.message || "No se pudieron cargar las competencias."
          );
        }
      })
      .finally(() => {
        if (!controlador.signal.aborted) {
          setCargandoCompetencias(false);
        }
      });

    return () => controlador.abort();
  }, []);

  const buscar = async (evento) => {
    evento.preventDefault();
    setMensajeError("");
    if (!competencia.trim() && !nombreFactor.trim()) {
      setMensajeError("Ingrese al menos un criterio de búsqueda.");
      setBusquedaRealizada(false);
      setFactores([]);
      return;
    }

    setCargando(true);
    try {
      setFactores(await buscarFactores(competencia, nombreFactor));
      setBusquedaRealizada(true);
    } catch (error) {
      setMensajeError(error.message || "No se pudieron buscar los factores.");
      setBusquedaRealizada(false);
    } finally {
      setCargando(false);
    }
  };

  return (
    <div className="min-h-screen bg-white p-8 text-black flex flex-col justify-between">
      <div className="max-w-5xl w-full mx-auto">
        <header className="mb-8 flex items-center justify-between border-b border-gray-400 pb-3">
          <h1 className="text-4xl font-bold tracking-tight">
            Gestor de Factores
          </h1>
          <div className="flex items-center gap-3 text-right">
            <div className="text-xs leading-tight text-gray-700">
              <p className="font-semibold">&lt;Nombre usuario&gt;</p>
              <p>[rol]</p>
            </div>
            <div className="flex h-10 w-10 items-center justify-center border border-gray-500 text-gray-500">
              ✕
            </div>
          </div>
        </header>

        <form onSubmit={buscar}>
          <div className="mb-8 grid grid-cols-1 gap-8 md:grid-cols-2">
            <label className="flex flex-col">
              <span className="mb-1 text-xs font-medium">Competencia</span>
              <select
                value={competencia}
                onChange={(evento) => setCompetencia(evento.target.value)}
                disabled={cargandoCompetencias || Boolean(errorCompetencias)}
                className="rounded border border-gray-400 bg-white px-3 py-1.5 text-sm focus:border-black focus:outline-none disabled:bg-gray-100"
              >
                <option value="">
                  {cargandoCompetencias
                    ? "Cargando competencias..."
                    : "Select option"}
                </option>
                {competenciasDisponibles.map((item, index) => {
                  const nombre = typeof item === "string" ? item : item.nombre;
                  const key =
                    typeof item === "string" ? item : item.codigo ?? index;
                  return (
                    <option key={key} value={nombre}>
                      {nombre}
                    </option>
                  );
                })}
              </select>
            </label>
            <label className="flex flex-col">
              <span className="mb-1 text-xs font-medium">Nombre de factor</span>
              <input
                type="text"
                value={nombreFactor}
                onChange={(evento) => setNombreFactor(evento.target.value)}
                placeholder="Type here..."
                className="rounded border border-gray-400 px-3 py-1.5 text-sm focus:border-black focus:outline-none"
              />
            </label>
          </div>

          <div className="mb-6 flex items-center justify-between">
            <button
              type="submit"
              disabled={cargando}
              className="cursor-pointer rounded bg-black px-8 py-2 text-sm font-medium text-white hover:bg-gray-800 disabled:opacity-50"
            >
              {cargando ? "Buscando..." : "Buscar"}
            </button>
            <button
              type="button"
              onClick={() => router.push("/api/factores/nuevo")}
              className="cursor-pointer rounded bg-black px-8 py-2 text-sm font-medium text-white hover:bg-gray-800"
            >
              Nuevo
            </button>
          </div>
        </form>

        {mensajeError && (
          <div className="my-4 flex justify-center">
            <div
              role="alert"
              className="max-w-xs rounded-lg bg-red-500 px-6 py-4 text-center text-sm font-medium text-black shadow-lg"
            >
              {mensajeError}
            </div>
          </div>
        )}

        {errorCompetencias && (
          <div className="my-4 flex justify-center">
            <div
              role="alert"
              className="max-w-xs rounded-lg bg-red-500 px-6 py-4 text-center text-sm font-medium text-black shadow-lg"
            >
              No se pudieron cargar las competencias: {errorCompetencias}
            </div>
          </div>
        )}

        {busquedaRealizada && (
          <section className="mt-6 border border-gray-500">
            <div className="border-b border-gray-500 bg-gray-50 px-3 py-1.5 text-xs font-medium">
              Factores Coincidentes:
            </div>
            {factores.length === 0 ? (
              <div className="px-3 py-4 text-sm text-gray-600">
                No se encontraron factores que coincidan con los criterios ingresados.
              </div>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full border-collapse text-left text-sm">
                  <thead className="bg-gray-100 text-xs font-semibold">
                    <tr>
                      <th className="border-b border-gray-400 px-3 py-2">
                        Código de factor
                      </th>
                      <th className="border-b border-gray-400 px-3 py-2">
                        Factor
                      </th>
                      <th className="border-b border-gray-400 px-3 py-2">
                        Competencia
                      </th>
                      <th className="border-b border-gray-400 px-3 py-2"></th>
                    </tr>
                  </thead>
                  <tbody>
                    {factores.map((factor) => (
                      <tr key={factor.codigo} className="last:border-b-0">
                        <td className="border-b border-gray-300 px-3 py-2">
                          {factor.codigo}
                        </td>
                        <td className="border-b border-gray-300 px-3 py-2">
                          {factor.nombre}
                        </td>
                        <td className="border-b border-gray-300 px-3 py-2">
                          {factor.competencia}
                        </td>
                        <td className="border-b border-gray-300 px-3 py-2 text-right">
                          <div className="flex shrink-0 items-center justify-end gap-2">
                            <button
                              type="button"
                              className="cursor-pointer rounded bg-black px-3 py-1 text-xs text-white hover:bg-gray-800"
                            >
                              Modificar
                            </button>
                            <button
                              type="button"
                              className="cursor-pointer rounded bg-black px-3 py-1 text-xs text-white hover:bg-gray-800"
                            >
                              Eliminar
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        )}
      </div>

      <footer className="mx-auto w-full max-w-5xl pt-12">
        <button
          type="button"
          onClick={() => router.push("/")}
          className="cursor-pointer rounded bg-black px-9 py-2 text-sm font-medium text-white hover:bg-gray-800"
        >
          Salir
        </button>
      </footer>
    </div>
  );
}
