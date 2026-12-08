"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";

const API_URL = "http://localhost:8080/api/puestos";

export default function GestionarPuestosPage() {
  const router = useRouter();

  const [nombre, setNombre] = useState("");
  const [codigo, setCodigo] = useState("");
  const [empresa, setEmpresa] = useState("");

  const [puestos, setPuestos] = useState([]);
  const [busquedaRealizada, setBusquedaRealizada] = useState(false);
  const [cargando, setCargando] = useState(false);
  const [mensajeError, setMensajeError] = useState("");

  const handleBuscar = async (e) => {
    if (e) {
      e.preventDefault();
    }
    setMensajeError("");

    if (!nombre.trim() && !codigo.trim() && !empresa.trim()) {
      setMensajeError("Ingrese al menos un campo para poder realizar la busqueda.");
      setBusquedaRealizada(false);
      setPuestos([]);
      return;
    }

    try {
      setCargando(true);

      const params = new URLSearchParams();
      if (nombre.trim()) {
        params.append("nombre", nombre.trim());
      }
      if (codigo.trim()) {
        params.append("codigo", codigo.trim());
      }
      if (empresa.trim()) {
        params.append("empresa", empresa.trim());
      }

      const response = await fetch(`${API_URL}?${params.toString()}`);

      if (!response.ok) {
        if (response.status >= 500) {
          setMensajeError("Error interno del servidor al buscar los puestos.");
        } else {
          const errorTexto = await response.text();
          setMensajeError(errorTexto || "Ocurrió un error al buscar los puestos.");
        }
        setBusquedaRealizada(false);
        return;
      }

      const data = await response.json();
      setPuestos(data);
      setBusquedaRealizada(true);
    } catch {
      setMensajeError("No se pudo conectar con el servidor backend.");
      setBusquedaRealizada(false);
    } finally {
      setCargando(false);
    }
  };

  const handleNuevo = () => {
    router.push("/puestos/nuevo");
  };

  const handleSeleccionar = (item) => {
    sessionStorage.setItem("puestoSeleccionado", JSON.stringify(item));
    router.push("/");
  };

  const handleModificar = (item) => {
    const params = new URLSearchParams({
      codigo: item.codigo,
      nombre: item.nombre,
      empresa: item.empresa,
    });
    router.push(`/puestos/modificar?${params.toString()}`);
  };

  const handleEliminar = (item) => {
    const params = new URLSearchParams({
      codigo: item.codigo,
      nombre: item.nombre,
      empresa: item.empresa,
    });
    router.push(`/puestos/eliminar?${params.toString()}`);
  };

  const handleSalir = () => {
    router.push("/");
  };

  return (
    <div className="min-h-screen bg-white text-black p-8 flex flex-col justify-between">
      <div className="max-w-5xl w-full mx-auto">
        {/* ENCABEZADO */}
        <header className="flex items-center justify-between border-b border-gray-400 pb-3 mb-8">
          <h1 className="text-4xl font-bold tracking-tight">
            Gestionar Puestos o funciones
          </h1>

          <div className="flex items-center gap-3 text-right">
            <div className="text-xs leading-tight text-gray-700">
              <p className="font-semibold">&lt;Nombre usuario&gt;</p>
              <p>[rol]</p>
            </div>
            <div className="w-10 h-10 border border-gray-500 flex items-center justify-center text-gray-500">
              ✕
            </div>
          </div>
        </header>

        {/* FORMULARIO DE BÚSQUEDA */}
        <form onSubmit={handleBuscar}>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-8 mb-8">
            <div className="flex flex-col">
              <label className="text-xs font-medium mb-1">Nombre del puesto</label>
              <input
                type="text"
                placeholder="Type here..."
                value={nombre}
                onChange={(e) => setNombre(e.target.value)}
                className="border border-gray-400 rounded px-3 py-1.5 text-sm focus:outline-none focus:border-black"
              />
            </div>

            <div className="flex flex-col">
              <label className="text-xs font-medium mb-1">Código</label>
              <input
                type="text"
                placeholder="Type here..."
                value={codigo}
                onChange={(e) => setCodigo(e.target.value)}
                className="border border-gray-400 rounded px-3 py-1.5 text-sm focus:outline-none focus:border-black"
              />
            </div>

            <div className="flex flex-col">
              <label className="text-xs font-medium mb-1">Empresa</label>
              <input
                type="text"
                placeholder="Type here..."
                value={empresa}
                onChange={(e) => setEmpresa(e.target.value)}
                className="border border-gray-400 rounded px-3 py-1.5 text-sm focus:outline-none focus:border-black"
              />
            </div>
          </div>

          {/* BOTONES BUSCAR Y NUEVO */}
          <div className="flex items-center justify-between mb-8">
            <button
              type="submit"
              disabled={cargando}
              className="bg-black text-white text-sm font-medium px-8 py-2 rounded hover:bg-gray-800 cursor-pointer disabled:opacity-50"
            >
              {cargando ? "Buscando..." : "Buscar"}
            </button>

            <button
              type="button"
              onClick={handleNuevo}
              className="bg-black text-white text-sm font-medium px-8 py-2 rounded hover:bg-gray-800 cursor-pointer"
            >
              Nuevo
            </button>
          </div>
        </form>

        {/* CARTEL ROJO DE VALIDACIÓN (FLUJO ALTERNATIVO) */}
        {mensajeError && (
          <div className="flex justify-center my-6">
            <div
              onClick={() => setMensajeError("")}
              title="Clic para cerrar"
              className="bg-rose-500 text-black font-medium text-sm px-6 py-4 rounded-xl shadow-lg max-w-xs text-center cursor-pointer"
            >
              {mensajeError}
            </div>
          </div>
        )}

        {/* TABLA DE RESULTADOS DE LA BÚSQUEDA */}
        {busquedaRealizada && (
          <section className="mt-6 space-y-2">
            <h2 className="text-sm font-medium">Resultados de la busqueda:</h2>

            {puestos.length === 0 ? (
              <div className="border border-gray-500 px-3 py-4 text-sm text-gray-600">
                No se encontraron puestos que coincidan con los criterios ingresados.
              </div>
            ) : (
              <div className="border border-gray-500 max-h-72 overflow-y-auto">
                <table className="w-full text-left border-collapse text-sm">
                  <thead className="bg-gray-50 sticky top-0">
                    <tr>
                      <th className="border-b border-r border-gray-500 px-3 py-1.5 font-medium">
                        Nombre del puesto
                      </th>
                      <th className="border-b border-r border-gray-500 px-3 py-1.5 font-medium">
                        Codigo
                      </th>
                      <th className="border-b border-r border-gray-500 px-3 py-1.5 font-medium">
                        Empresa
                      </th>
                      <th className="border-b border-gray-500 px-3 py-1.5 font-medium"></th>
                    </tr>
                  </thead>
                  <tbody>
                    {puestos.map((item) => (
                      <tr key={item.codigo} className="hover:bg-gray-50">
                        <td className="border-b border-r border-gray-400 px-3 py-1.5">
                          {item.nombre}
                        </td>
                        <td className="border-b border-r border-gray-400 px-3 py-1.5">
                          {item.codigo}
                        </td>
                        <td className="border-b border-r border-gray-400 px-3 py-1.5">
                          {item.empresa}
                        </td>
                        <td className="border-b border-gray-400 px-3 py-1.5">
                          <div className="flex items-center justify-center gap-2">
                            <button
                              type="button"
                              onClick={() => handleSeleccionar(item)}
                              className="bg-black text-white text-xs px-3 py-1 rounded hover:bg-gray-800 cursor-pointer"
                            >
                              Seleccionar
                            </button>
                            <button
                              type="button"
                              onClick={() => handleModificar(item)}
                              className="bg-black text-white text-xs px-3 py-1 rounded hover:bg-gray-800 cursor-pointer"
                            >
                              Modificar
                            </button>
                            <button
                              type="button"
                              onClick={() => handleEliminar(item)}
                              className="bg-black text-white text-xs px-3 py-1 rounded hover:bg-gray-800 cursor-pointer"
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

      {/* BOTÓN SALIR ABAJO A LA IZQUIERDA */}
      <footer className="max-w-5xl w-full mx-auto pt-12">
        <button
          type="button"
          onClick={handleSalir}
          className="bg-black text-white text-sm font-medium px-9 py-2 rounded hover:bg-gray-800 cursor-pointer"
        >
          Salir
        </button>
      </footer>
    </div>
  );
}