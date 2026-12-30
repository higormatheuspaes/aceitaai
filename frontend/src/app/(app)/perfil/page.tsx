import { apiGetAuth } from "@/lib/api";
import type { Perfil } from "@/lib/types";
import { FormularioPerfil } from "@/components/formulario-perfil";
import { LogoPerfil } from "@/components/logo-perfil";

export default async function PerfilPage() {
  const perfil = await apiGetAuth<Perfil>("/perfil");
  const baseUrl = process.env.APP_URL ?? "http://localhost:3000";

  return (
    <FormularioPerfil
      perfil={perfil}
      linkExemplo={`${baseUrl}/o/exemplo-do-link`}
      logo={<LogoPerfil logoUrl={perfil.logoUrl} nomeNegocio={perfil.nomeNegocio} disponivel={perfil.logoDisponivel} demo={perfil.email.endsWith("@demo.aceita.ai")} />}
    />
  );
}
