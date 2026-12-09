"use client";

import { useRouter } from "next/navigation";
import SessionGuard from "../../../../components/SessionGuard";

function EliminarPreguntaPlaceholderContent() {
  const router = useRouter();

  return (
    <main className="flex min-h-screen items-center justify-center p-8 text-black">
      <section className="text-center">
        <p className="mb-5">
          Eliminar pregunta todavía no está implementado.
        </p>
        <button
          type="button"
          onClick={() => router.push("/api/preguntas")}
          className="rounded bg-black px-5 py-2 text-white"
        >
          Volver
        </button>
      </section>
    </main>
  );
}

export default function EliminarPreguntaPlaceholderPage() {
  return (
    <SessionGuard rolRequerido="CONSULTOR">
      <EliminarPreguntaPlaceholderContent />
    </SessionGuard>
  );
}