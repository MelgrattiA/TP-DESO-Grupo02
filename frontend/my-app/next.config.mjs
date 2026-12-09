/** @type {import('next').NextConfig} */
const nextConfig = {
  // Reenvía el prefijo privado al backend sin exponer llamadas CORS.
  async rewrites() {
    const backendUrl =
      process.env.BACKEND_URL ?? "http://localhost:8080";

    return [
      {
        source: "/_backend/:path*",
        destination: `${backendUrl}/api/:path*`,
      },
    ];
  },
  cacheComponents: true,
  partialPrefetching: true,
  reactCompiler: true,
  turbopack: {
    rules: {
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },
};

export default nextConfig;
