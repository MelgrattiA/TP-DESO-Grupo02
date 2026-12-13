"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { backendFetch } from "../../lib/backendApi";
import SessionGuard from "../../components/SessionGuard";

const ENLACES_CONSULTOR = [
  { nombre: "Gestionar puestos", ruta: "/api/puestos" },
  { nombre: "Gestionar competencias", ruta: "/api/competencias" },
  { nombre: "Gestionar factores", ruta: "/api/factores" },
  { nombre: "Gestionar preguntas", ruta: "/api/preguntas" },
  { nombre: "Gestionar opciones de respuesta", ruta: "/api/opciones-respuesta" },
  { nombre: "Importar candidatos", ruta: "/api/candidatos/importar" },
  { nombre: "Evaluar candidatos", ruta: "/api/evaluar" },
  { nombre: "Emitir orden de mérito", ruta: "/api/orden-merito" },
];

export default function MenuConsultorPage() {
  const router = useRouter();
  const [mensajeError, setMensajeError] = useState("");

  const logout = async () => {
    try {
      await backendFetch("/auth/logout", { method: "POST" });
      router.replace("/");
    } catch (error) {
      setMensajeError(
        error?.message || "No se pudo cerrar la sesión.",
      );
    }
  };

  return (
    <SessionGuard rolRequerido="CONSULTOR">
      <main className="min-h-screen bg-white px-6 py-10 text-black">
        <section className="mx-auto max-w-3xl">
          <h1 className="mb-8 text-4xl font-semibold">Menú del consultor</h1>
          <nav className="grid gap-4 sm:grid-cols-2">
            {ENLACES_CONSULTOR.map((enlace) => (
              <button
                key={enlace.ruta}
                type="button"
                onClick={() => router.push(enlace.ruta)}
                className="rounded border border-gray-500 px-5 py-4 text-left hover:bg-gray-100"
              >
                {enlace.nombre}
              </button>
            ))}
          </nav>
          {mensajeError && (
            <p role="alert" className="mt-5 text-rose-700">
              {mensajeError}
            </p>
          )}
          <button
            type="button"
            onClick={logout}
            className="mt-10 rounded bg-black px-5 py-2 text-white"
          >
            Cerrar sesión
          </button>
        </section>
      </main>
    </SessionGuard>
  );
}
