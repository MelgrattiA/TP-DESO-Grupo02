"use client";

import { useCallback, useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { backendFetch } from "../lib/backendApi";

const RUTAS_PRINCIPALES = {
  CONSULTOR: "/menu",
  CANDIDATO: "/api/cuestionario/instrucciones",
};

/**
 * Evita mostrar pantallas de otro perfil o con sesión vencida.
 *
 * Esta comprobación del frontend es solo una mejora de experiencia de usuario;
 * la protección real debe aplicarse también en Spring Security.
 */
export default function SessionGuard({ rolRequerido, children }) {
  const router = useRouter();
  const [estado, setEstado] = useState("validando");
  const [mensaje, setMensaje] = useState("");

  const validarSesion = useCallback(async () => {
    setEstado("validando");
    setMensaje("");

    try {
      const sesion = await backendFetch("/auth/me");
      if (sesion?.rol === rolRequerido) {
        setEstado("permitido");
        return;
      }

      if (
        sesion?.rol === "CONSULTOR" ||
        sesion?.rol === "CANDIDATO"
      ) {
        setEstado("denegado");
        return;
      }

      router.replace("/");
    } catch (error) {
      if (error?.status === 401) {
        router.replace("/");
        return;
      }

      setMensaje(
        error?.message || "No se pudo verificar la sesión.",
      );
      setEstado("error");
    }
  }, [rolRequerido, router]);

  useEffect(() => {
    const frameId = window.requestAnimationFrame(() => {
      validarSesion();
    });

    const revalidarAlRestaurar = (event) => {
      if (event.persisted) validarSesion();
    };

    window.addEventListener("pageshow", revalidarAlRestaurar);
    return () => {
      window.cancelAnimationFrame(frameId);
      window.removeEventListener("pageshow", revalidarAlRestaurar);
    };
  }, [validarSesion]);

  if (estado === "validando") {
    return (
      <main
        role="status"
        className="flex min-h-screen items-center justify-center bg-white text-gray-700"
      >
        Verificando sesión...
      </main>
    );
  }

  if (estado === "denegado") {
    const rolActual = rolRequerido === "CONSULTOR"
      ? "CANDIDATO"
      : "CONSULTOR";
    return (
      <main className="flex min-h-screen items-center justify-center bg-white p-6 text-black">
        <section className="text-center">
          <p role="alert" className="mb-5">
            No tenés permiso para acceder a esta pantalla.
          </p>
          <button
            type="button"
            onClick={() => router.replace(RUTAS_PRINCIPALES[rolActual])}
            className="rounded bg-black px-5 py-2 text-white"
          >
            Volver a mi pantalla principal
          </button>
        </section>
      </main>
    );
  }

  if (estado === "error") {
    return (
      <main className="flex min-h-screen items-center justify-center bg-white p-6 text-black">
        <p role="alert">{mensaje}</p>
      </main>
    );
  }

  return children;
}
