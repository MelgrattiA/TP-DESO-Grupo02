"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";

const API_BASE = "http://localhost:8080/api/puestos";

export default function AltaPuestoPage() {
  const router = useRouter();

  // Campos del formulario
  const [codigo, setCodigo] = useState("");
  const [nombre, setNombre] = useState("");
  const [empresa, setEmpresa] = useState("");
  const [descripcion, setDescripcion] = useState("");

  // Catálogo de competencias activas y selección actual
  const [competenciasDisponibles, setCompetenciasDisponibles] = useState([]);
  const [competenciaSeleccionada, setCompetenciaSeleccionada] = useState("");
  const [seleccionadas, setSeleccionadas] = useState([]);

  // Estados de interfaz
  const [errorMensaje, setErrorMensaje] = useState("");
  const [mensajeExito, setMensajeExito] = useState("");
  const [cargando, setCargando] = useState(false);

  // Cargar competencias activas al montar la pantalla
  useEffect(() => {
    const cargarCompetencias = async () => {
      try {
        const res = await fetch(`${API_BASE}/competencias`);
        if (!res.ok) {
          throw new Error("No se pudieron cargar las competencias activas.");
        }
        const data = await res.json();
        setCompetenciasDisponibles(data);
      } catch (err) {
        setErrorMensaje(err.message || "Error al conectar con el servidor.");
      }
    };

    cargarCompetencias();
  }, []);

  // Filtrar en el dropdown las competencias que todavía no fueron agregadas
  const opcionesSelect = competenciasDisponibles.filter(
    (comp) => !seleccionadas.some((sel) => sel.codigo === comp.codigo)
  );

  const handleAgregarCompetencia = () => {
    if (!competenciaSeleccionada) return;

    const codigoNum = Number(competenciaSeleccionada);
    const comp = competenciasDisponibles.find((c) => c.codigo === codigoNum);
    if (!comp) return;

    setSeleccionadas((prev) => [
      ...prev,
      {
        codigo: comp.codigo,
        nombre: comp.nombre,
        ponderacion: "",
      },
    ]);
    setCompetenciaSeleccionada("");
    setErrorMensaje("");
  };

  const handleCambioPonderacion = (codigoComp, valor) => {
    setSeleccionadas((prev) =>
      prev.map((item) =>
        item.codigo === codigoComp ? { ...item, ponderacion: valor } : item
      )
    );
  };

  const handleEliminarCompetencia = (codigoComp) => {
    setSeleccionadas((prev) =>
      prev.filter((item) => item.codigo !== codigoComp)
    );
  };

  const limpiarFormulario = () => {
    setCodigo("");
    setNombre("");
    setEmpresa("");
    setDescripcion("");
    setCompetenciaSeleccionada("");
    setSeleccionadas([]);
    setErrorMensaje("");
    setMensajeExito("");
  };

  const handleAceptar = async (e) => {
    e.preventDefault();
    setErrorMensaje("");
    setCargando(true);

    const payload = {
      codigo,
      nombre,
      descripcion,
      empresa,
      caracteristicas: seleccionadas.map((item) => ({
        codigo: item.codigo,
        ponderacion:
          item.ponderacion === "" || item.ponderacion === null
            ? null
            : Number(item.ponderacion),
      })),
    };

    try {
      const res = await fetch(`${API_BASE}/nuevo`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });

      const textoRespuesta = await res.text();

      if (!res.ok) {
        setErrorMensaje(
          textoRespuesta || "Ocurrió un error al validar los datos del puesto."
        );
        return;
      }

      setMensajeExito(textoRespuesta);
    } catch {
      setErrorMensaje("No se pudo establecer conexión con el servidor.");
    } finally {
      setCargando(false);
    }
  };

  const handleCancelar = () => {
    router.push("/puestos");
  };

  return (
    <div className="min-h-screen bg-white text-black px-8 py-6">
      {/* Encabezado */}
      <header className="flex items-center justify-between border-b border-gray-400 pb-4 mb-8">
        <h1 className="text-4xl font-bold tracking-tight">Alta de Puestos</h1>
        <div className="flex items-center gap-3">
          <div className="text-right text-xs leading-tight">
            <p className="font-medium">&lt;Nombre usuario&gt;</p>
            <p className="text-gray-600">[rol]</p>
          </div>
          <div className="w-10 h-10 border border-black flex items-center justify-center text-xs text-gray-500">
            ✕
          </div>
        </div>
      </header>

      {/* Formulario principal */}
      <form onSubmit={handleAceptar} className="max-w-6xl mx-auto space-y-6">
        {/* Fila 1: Código, Nombre del puesto, Empresa */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
          <div>
            <label className="block text-sm font-medium mb-1">
              Código(*)
            </label>
            <input
              type="text"
              placeholder="Ingrese el código..."
              value={codigo}
              onChange={(e) => setCodigo(e.target.value)}
              className="w-full border border-gray-500 rounded px-3 py-2 text-sm focus:outline-none focus:border-black"
            />
          </div>

          <div>
            <label className="block text-sm font-medium mb-1">
              Nombre del puesto(*)
            </label>
            <input
              type="text"
              placeholder="Ingrese el nombre..."
              value={nombre}
              onChange={(e) => setNombre(e.target.value)}
              className="w-full border border-gray-500 rounded px-3 py-2 text-sm focus:outline-none focus:border-black"
            />
          </div>

          <div>
            <label className="block text-sm font-medium mb-1">
              Empresa(*)
            </label>
            <input
              type="text"
              placeholder="Ingrese la empresa..."
              value={empresa}
              onChange={(e) => setEmpresa(e.target.value)}
              className="w-full border border-gray-500 rounded px-3 py-2 text-sm focus:outline-none focus:border-black"
            />
          </div>
        </div>

        {/* Fila 2: Descripción a ancho completo */}
        <div>
          <label className="block text-sm font-medium mb-1">
            Descripción(*)
          </label>
          <textarea
            rows={4}
            placeholder="Ingrese una descripción del puesto..."
            value={descripcion}
            onChange={(e) => setDescripcion(e.target.value)}
            className="w-full border border-gray-500 rounded px-3 py-2 text-sm focus:outline-none focus:border-black resize-y"
          />
        </div>

        {/* Fila 3: Competencias a ancho completo + Botón Agregar */}
        <div className="space-y-3">
          <div>
            <label className="block text-sm font-medium mb-1">
              Competencias(*)
            </label>
            <select
              value={competenciaSeleccionada}
              onChange={(e) => setCompetenciaSeleccionada(e.target.value)}
              className="w-full border border-gray-500 rounded px-3 py-2 text-sm bg-white focus:outline-none focus:border-black"
            >
              <option value="">Seleccione una competencia...</option>
              {opcionesSelect.map((comp) => (
                <option key={comp.codigo} value={comp.codigo}>
                  {comp.codigo} - {comp.nombre}
                </option>
              ))}
            </select>
          </div>

          <div className="flex flex-col sm:flex-row sm:items-start gap-4">
            <button
              type="button"
              onClick={handleAgregarCompetencia}
              disabled={!competenciaSeleccionada}
              className="bg-black text-white font-semibold text-sm px-10 py-2.5 rounded hover:bg-gray-800 disabled:bg-gray-400 disabled:cursor-not-allowed transition shrink-0"
            >
              Agregar
            </button>

            {/* Cartel rojo de flujos alternativos: ubicado en flujo normal para no tapar nada */}
            {errorMensaje && (
              <div
                role="alert"
                className="flex-1 bg-[#ff424f] text-black font-medium text-sm px-5 py-3 rounded-xl shadow-sm"
              >
                {errorMensaje}
              </div>
            )}
          </div>
        </div>

        {/* Tabla de Competencias seleccionadas */}
        <div>
          <p className="text-xs font-medium mb-1">(*)Campos obligatorios</p>

          <div className="border border-black">
            <div className="px-4 py-2 border-b border-black font-medium text-sm bg-gray-50">
              Competencias seleccionadas:
            </div>

            <div className="max-h-56 overflow-y-auto divide-y divide-black">
              {seleccionadas.length === 0 ? (
                <div className="px-4 py-6 text-sm text-gray-500 text-center">
                  Aún no se han agregado competencias al puesto.
                </div>
              ) : (
                seleccionadas.map((item) => (
                  <div
                    key={item.codigo}
                    className="flex flex-wrap items-center justify-between gap-4 px-4 py-2 text-sm"
                  >
                    <span className="font-medium">
                      {item.codigo} - {item.nombre}
                    </span>

                    <div className="flex items-center gap-3 ml-auto">
                      <label className="text-sm">
                        Ponderación(0-10)(*):
                      </label>
                      <input
                        type="number"
                        step="0.01"
                        min="0"
                        max="10"
                        value={item.ponderacion}
                        onChange={(e) =>
                          handleCambioPonderacion(item.codigo, e.target.value)
                        }
                        className="w-28 border border-gray-500 rounded px-2 py-1 text-sm focus:outline-none focus:border-black"
                      />
                      <button
                        type="button"
                        onClick={() => handleEliminarCompetencia(item.codigo)}
                        className="bg-black text-white text-xs font-semibold px-4 py-1.5 rounded hover:bg-gray-800 transition"
                      >
                        Eliminar
                      </button>
                    </div>
                  </div>
                ))
              )}
            </div>
          </div>
        </div>

        {/* Botones inferiores */}
        <div className="flex justify-end gap-4 pt-2">
          <button
            type="button"
            onClick={handleCancelar}
            className="bg-black text-white font-semibold text-base px-8 py-2.5 rounded hover:bg-gray-800 transition"
          >
            Cancelar
          </button>
          <button
            type="submit"
            disabled={cargando}
            className="bg-black text-white font-semibold text-base px-8 py-2.5 rounded hover:bg-gray-800 disabled:bg-gray-400 transition"
          >
            {cargando ? "Guardando..." : "Aceptar"}
          </button>
        </div>
      </form>

      {/* Modal verde de éxito */}
      {mensajeExito && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/30 px-4">
          <div className="bg-[#34f56b] text-black rounded-2xl shadow-xl max-w-2xl w-full px-8 py-8">
            <p className="text-xl font-medium leading-snug mb-1">
              {mensajeExito}
            </p>
            <p className="text-xl font-medium mb-6">¿Desea cargar otro?</p>

            <div className="flex justify-center gap-6">
              <button
                type="button"
                onClick={() => router.push("/puestos")}
                className="bg-black text-white font-semibold text-sm px-14 py-3 rounded hover:bg-gray-800 transition"
              >
                No
              </button>
              <button
                type="button"
                onClick={limpiarFormulario}
                className="bg-black text-white font-semibold text-sm px-14 py-3 rounded hover:bg-gray-800 transition"
              >
                Si
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}