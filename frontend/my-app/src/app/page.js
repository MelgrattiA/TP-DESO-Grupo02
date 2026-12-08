"use client";

import { useCallback, useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { backendFetch } from "../lib/backendApi";

const ACCESO_SELECCION = "seleccion";
const ACCESO_CONSULTOR = "consultor";
const ACCESO_CANDIDATO = "candidato";
// El backend persiste tipoDocumento como texto y busca el valor normalizado
// en mayúsculas; se envían estos códigos exactamente como están almacenados.
const TIPOS_DOCUMENTO = ["DNI", "LE", "LC", "PP"];

export default function AccesoPage() {
  const router = useRouter();
  const [acceso, setAcceso] = useState(ACCESO_SELECCION);
  const [mensajeError, setMensajeError] = useState("");

  const [usuario, setUsuario] = useState("");
  const [password, setPassword] = useState("");

  const [tipoDocumento, setTipoDocumento] = useState("DNI");
  const [nroDocumento, setNroDocumento] = useState("");
  const [clave, setClave] = useState("");
  const [mensajeSalir, setMensajeSalir] = useState("");

  const limpiarFormulario = useCallback(() => {
    setUsuario("");
    setPassword("");
    setTipoDocumento("DNI");
    setNroDocumento("");
    setClave("");
  }, []);

  // El estado inicial ya está vacío; aquí se comprueba si hay una sesión activa.
  useEffect(() => {
    backendFetch("/auth/me", { login: true })
      .then((sesion) => {
        if (sesion?.rol === "CONSULTOR") {
          router.replace("/menu");
        } else if (sesion?.rol === "CANDIDATO") {
          router.replace("/api/cuestionario/instrucciones");
        }
      })
      .catch((error) => {
        // Un 401 significa que se conserva el selector; otros errores se informan.
        if (error?.status !== 401) {
          setMensajeError(error?.message || "No se pudo verificar la sesión.");
        }
      });

    const limpiarAlRestaurarPagina = (event) => {
      if (!event.persisted) return;
      limpiarFormulario();
      setAcceso(ACCESO_SELECCION);
      setMensajeError("");
      setMensajeSalir("");
      // Se consulta /me de nuevo para que una sesión cerrada no recupere el login anterior.
      backendFetch("/auth/me", { login: true })
        .then((sesion) => {
          if (sesion?.rol === "CONSULTOR") router.replace("/menu");
          if (sesion?.rol === "CANDIDATO") {
            router.replace("/api/cuestionario/instrucciones");
          }
        })
        .catch((error) => {
          if (error?.status !== 401) {
            setMensajeError(
              error?.message || "No se pudo verificar la sesión.",
            );
          }
        });
    };

    window.addEventListener("pageshow", limpiarAlRestaurarPagina);
    return () =>
      window.removeEventListener("pageshow", limpiarAlRestaurarPagina);
  }, [limpiarFormulario, router]);

  const volverASeleccion = () => {
    setAcceso(ACCESO_SELECCION);
    setMensajeError("");
  };

  const manejarErrorLogin = (error) => {
    setMensajeError(error?.message || "No se pudo iniciar sesión.");
    limpiarFormulario();
  };

  const ingresarConsultor = async (event) => {
    event.preventDefault();
    setMensajeError("");

    if (!usuario.trim() || !password) {
      setMensajeError("El usuario o la contraseña no son válidos");
      limpiarFormulario();
      return;
    }

    try {
      await backendFetch("/auth/login/consultor", {
        login: true,
        method: "POST",
        body: JSON.stringify({
          usuario: usuario.trim().toUpperCase(),
          password,
        }),
      });
      setMensajeError("");
      limpiarFormulario();
      router.push("/menu");
    } catch (error) {
      manejarErrorLogin(error);
    }
  };

  const ingresarCandidato = async (event) => {
    event.preventDefault();
    setMensajeError("");

    if (!/^\d+$/.test(nroDocumento)) {
      setMensajeError(
        "Los datos ingresados no son válidos o no existe un cuestionario para el Candidato",
      );
      limpiarFormulario();
      return;
    }

    try {
      await backendFetch("/auth/login/candidato", {
        login: true,
        method: "POST",
        body: JSON.stringify({
          tipoDocumento,
          nroDocumento: Number(nroDocumento),
          clave,
        }),
      });
      setMensajeError("");
      limpiarFormulario();
      // TODO PASO CU-026: reemplazar este query por el principal del candidato
      // obtenido desde la sesión y quitar la clave de la URL.
      router.push(
        `/api/cuestionario/instrucciones?clave=${encodeURIComponent(clave)}`,
      );
    } catch (error) {
      manejarErrorLogin(error);
    }
  };

  const salir = () => {
    limpiarFormulario();
    volverASeleccion();
    // Los navegadores normalmente no permiten que un sitio cierre una pestaña
    // que el usuario abrió manualmente; se informa cómo salir en ese caso.
    window.close();
    setMensajeSalir("Para salir del sistema, cerrá esta pestaña del navegador.");
  };

  return (
    <main className="flex min-h-screen items-center justify-center bg-white px-5 text-black">
      <section className="w-full max-w-xl rounded border border-gray-400 p-8 shadow-sm">
        <h1 className="mb-8 text-center text-3xl font-semibold">
          Acceso al sistema
        </h1>

        {acceso === ACCESO_SELECCION && (
          <div className="flex flex-col gap-4">
            <button
              type="button"
              onClick={() => setAcceso(ACCESO_CONSULTOR)}
              className="rounded bg-black px-5 py-3 text-lg text-white"
            >
              Ingresar como usuario consultor
            </button>
            <button
              type="button"
              onClick={() => setAcceso(ACCESO_CANDIDATO)}
              className="rounded bg-black px-5 py-3 text-lg text-white"
            >
              Realizar cuestionario
            </button>
          </div>
        )}
        {acceso === ACCESO_SELECCION && mensajeError && (
          <p role="alert" className="mt-4 rounded bg-rose-500 px-4 py-3">
            {mensajeError}
          </p>
        )}

        {acceso === ACCESO_CONSULTOR && (
          <form onSubmit={ingresarConsultor} className="space-y-5">
            <label className="block">
              Usuario
              <input
                type="text"
                value={usuario}
                maxLength={15}
                onChange={(event) =>
                  setUsuario(event.target.value.toUpperCase())
                }
                className="mt-1 w-full border-b border-gray-500 px-2 py-2 outline-none"
                autoComplete="off"
              />
            </label>
            <label className="block">
              Contraseña
              <input
                type="password"
                value={password}
                maxLength={20}
                onChange={(event) => setPassword(event.target.value)}
                className="mt-1 w-full border-b border-gray-500 px-2 py-2 outline-none"
                autoComplete="new-password"
              />
            </label>
            {mensajeError && (
              <p role="alert" className="rounded bg-rose-500 px-4 py-3">
                {mensajeError}
              </p>
            )}
            <div className="flex justify-between gap-3">
              <button type="button" onClick={volverASeleccion}>
                Volver
              </button>
              <button
                type="submit"
                className="rounded bg-black px-5 py-2 text-white"
              >
                Ingresar
              </button>
            </div>
          </form>
        )}

        {acceso === ACCESO_CANDIDATO && (
          <form onSubmit={ingresarCandidato} className="space-y-5">
            <label className="block">
              Tipo de documento
              <select
                value={tipoDocumento}
                onChange={(event) => setTipoDocumento(event.target.value)}
                className="mt-1 w-full border-b border-gray-500 px-2 py-2"
              >
                {TIPOS_DOCUMENTO.map((tipo) => (
                  <option key={tipo} value={tipo}>
                    {tipo}
                  </option>
                ))}
              </select>
            </label>
            <label className="block">
              Número de documento
              <input
                type="text"
                inputMode="numeric"
                pattern="[0-9]*"
                maxLength={10}
                value={nroDocumento}
                onChange={(event) =>
                  setNroDocumento(
                    event.target.value.replace(/\D/g, ""),
                  )
                }
                className="mt-1 w-full border-b border-gray-500 px-2 py-2 outline-none"
                autoComplete="off"
              />
            </label>
            <label className="block">
              Clave
              <input
                type="password"
                value={clave}
                maxLength={8}
                onChange={(event) => setClave(event.target.value)}
                className="mt-1 w-full border-b border-gray-500 px-2 py-2 outline-none"
                autoComplete="off"
              />
            </label>
            {mensajeError && (
              <p role="alert" className="rounded bg-rose-500 px-4 py-3">
                {mensajeError}
              </p>
            )}
            <div className="flex justify-between gap-3">
              <button type="button" onClick={volverASeleccion}>
                Volver
              </button>
              <button
                type="submit"
                className="rounded bg-black px-5 py-2 text-white"
              >
                Ingresar
              </button>
            </div>
          </form>
        )}

        {acceso === ACCESO_SELECCION && (
          <button
            type="button"
            onClick={salir}
            className="mt-6 text-sm underline"
          >
            Salir
          </button>
        )}
        {acceso === ACCESO_SELECCION && mensajeSalir && (
          <p role="status" className="mt-3 text-center text-sm text-gray-700">
            {mensajeSalir}
          </p>
        )}
      </section>
    </main>
  );
}
