import type { NextConfig } from "next";

// Hosts extras que podem abrir o dev server (ex: IP da maquina na rede local, para testar no celular).
const origensDeDesenvolvimento = (process.env.DEV_ALLOWED_ORIGINS ?? "")
  .split(",")
  .map((origem) => origem.trim())
  .filter(Boolean);

const nextConfig: NextConfig = {
  allowedDevOrigins: origensDeDesenvolvimento,
  experimental: {
    // A logo pode ter ate 1 MB (o backend valida); o padrao do Next, 1 MB no total, rejeitaria arquivos perto do limite.
    serverActions: { bodySizeLimit: "2mb" },
  },
};

export default nextConfig;
