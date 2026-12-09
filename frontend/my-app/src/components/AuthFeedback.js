"use client";

import { useEffect, useState } from "react";

/**
 * Muestra un único aviso global cuando el backend informa 403.
 *
 * El helper central dispara este evento y no obliga a modificar todas las
 * pantallas para presentar el mismo mensaje de "sin permiso".
 */
export default function AuthFeedback() {
  const [mensaje, setMensaje] = useState("");

  useEffect(() => {
    const manejarProhibido = (event) => {
      setMensaje(
        event.detail ||
          "No tenés permiso para realizar esta acción.",
      );
    };

    window.addEventListener("backend-forbidden", manejarProhibido);
    return () =>
      window.removeEventListener("backend-forbidden", manejarProhibido);
  }, []);

  if (!mensaje) return null;

  return (
    <div
      role="alert"
      className="fixed right-4 top-4 z-50 max-w-sm rounded bg-rose-500 px-5 py-4 text-center text-black shadow-lg"
      onClick={() => setMensaje("")}
    >
      {mensaje}
    </div>
  );
}
