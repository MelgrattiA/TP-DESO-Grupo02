"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import SessionGuard from "../../../components/SessionGuard";
import { buscarOpcionesRespuesta } from "../../../lib/opcionesRespuestaApi";

function GestionarOpcionesRespuestaContent() {
  const router = useRouter();

  const [nombre, setNombre] = useState("");
  const [opciones, setOpciones] = useState([]);
  const [seleccionada, setSeleccionada] = useState(null);
  const [busquedaRealizada, setBusquedaRealizada] = useState(false);
  const [cargando, setCargando] = useState(false);
  const [mensajeError, setMensajeError] = useState("");
  const [mensajeInfo, setMensajeInfo] = useState("");

  const handleBuscar = async (e) => {
    if (e) e.preventDefault();
    setMensajeError("");
    setMensajeInfo("");
    setSeleccionada(null);

    try {
      setCargando(true);
      const data = await buscarOpcionesRespuesta(nombre);
      setOpciones(Array.isArray(data) ? data : []);
      setBusquedaRealizada(true);
    } catch (error) {
      setMensajeError(
        error?.message || "No se pudo conectar con el servidor backend.",
      );
      setBusquedaRealizada(false);
    } finally {
      setCargando(false);
    }
  };

  const handleNuevo = () => {
    router.push("/api/opciones-respuesta/nuevo");
  };

  const handleModificar = () => {
    if (!seleccionada) return;
    setMensajeInfo(
      `La funcionalidad de modificar ("${seleccionada.nombre}") corresponde al CU030 y aún no está implementada en el backend.`,
    );
  };

  const handleEliminar = () => {
    if (!seleccionada) return;
    setMensajeInfo(
      `La funcionalidad de eliminar ("${seleccionada.nombre}") corresponde al CU031 y aún no está implementada en el backend.`,
    );
  };

  return (
    <main className="min-h-screen bg-white px-6 py-10 text-black">
      <section className="mx-auto max-w-4xl">
        <div className="mb-8 flex items-center justify-between">
          <h1 className="text-3xl font-semibold">
            Gestionar Opciones de Respuestas
          </h1>
          <button
            type="button"
            onClick={() => router.push("/menu")}
            className="rounded border border-gray-500 px-4 py-2 hover:bg-gray-100"
          >
            Salir
          </button>
        </div>

        <form
          onSubmit={handleBuscar}
          className="mb-6 rounded border border-gray-300 p-5"
        >
          <div className="flex flex-col gap-4 sm:flex-row sm:items-end">
            <div className="flex-1">
              <label
                htmlFor="nombre-opcion"
                className="mb-1 block text-sm font-medium"
              >
                Nombre de la opción de respuesta
              </label>
              <input
                id="nombre-opcion"
                type="text"
                value={nombre}
                onChange={(e) => setNombre(e.target.value)}
                placeholder="Buscar por nombre (dejar vacío para listar todas)"
                className="w-full rounded border border-gray-400 px-3 py-2"
              />
            </div>

            <div className="flex gap-3">
              <button
                type="submit"
                disabled={cargando}
                className="rounded bg-black px-5 py-2 text-white disabled:opacity-50"
              >
                {cargando ? "Buscando..." : "Buscar"}
              </button>
              <button
                type="button"
                onClick={handleNuevo}
                className="rounded border border-black px-5 py-2 font-medium hover:bg-gray-100"
              >
                Nuevo
              </button>
            </div>
          </div>
        </form>

        {mensajeError && (
          <p
            role="alert"
            className="mb-4 rounded border border-rose-300 bg-rose-50 px-4 py-3 text-rose-700"
          >
            {mensajeError}
          </p>
        )}

        {mensajeInfo && (
          <p
            role="status"
            className="mb-4 rounded border border-gray-300 bg-gray-50 px-4 py-3 text-gray-800"
          >
            {mensajeInfo}
          </p>
        )}

        {busquedaRealizada && (
          <section>
            {opciones.length === 0 ? (
              <p className="rounded border border-gray-200 p-6 text-center text-gray-600">
                No se encontraron opciones de respuesta para el criterio ingresado.
              </p>
            ) : (
              <>
                <div className="overflow-x-auto rounded border border-gray-300">
                  <table className="w-full border-collapse text-left">
                    <thead>
                      <tr className="border-b border-gray-300 bg-gray-100">
                        <th className="px-4 py-3 text-sm font-semibold">
                          Nombre
                        </th>
                        <th className="px-4 py-3 text-sm font-semibold">
                          Descripción
                        </th>
                      </tr>
                    </thead>
                    <tbody>
                      {opciones.map((item) => {
                        const estaSeleccionada =
                          seleccionada?.nombre === item.nombre;
                        return (
                          <tr
                            key={item.nombre}
                            onClick={() => {
                              setSeleccionada(item);
                              setMensajeInfo("");
                            }}
                            className={`cursor-pointer border-b border-gray-200 last:border-b-0 ${
                              estaSeleccionada
                                ? "bg-gray-200 font-medium"
                                : "hover:bg-gray-50"
                            }`}
                          >
                            <td className="px-4 py-3">{item.nombre}</td>
                            <td className="px-4 py-3">{item.descripcion}</td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>

                <div className="mt-4 flex justify-end gap-3">
                  <button
                    type="button"
                    disabled={!seleccionada}
                    onClick={handleModificar}
                    className="rounded border border-gray-500 px-4 py-2 hover:bg-gray-100 disabled:cursor-not-allowed disabled:opacity-40"
                  >
                    Modificar
                  </button>
                  <button
                    type="button"
                    disabled={!seleccionada}
                    onClick={handleEliminar}
                    className="rounded border border-rose-600 px-4 py-2 text-rose-700 hover:bg-rose-50 disabled:cursor-not-allowed disabled:opacity-40"
                  >
                    Eliminar
                  </button>
                </div>
              </>
            )}
          </section>
        )}
      </section>
    </main>
  );
}

export default function GestionarOpcionesRespuestaPage() {
  return (
    <SessionGuard rolRequerido="CONSULTOR">
      <GestionarOpcionesRespuestaContent />
    </SessionGuard>
  );
}
