"use server";

import { revalidatePath } from "next/cache";
import { apiDeleteAuth, apiPutAuth, apiPutFormAuth, type AuthResponse } from "@/lib/api";
import { salvarSessao } from "@/lib/session";
import type { Perfil } from "@/lib/types";

export type PerfilFormState = { ok?: boolean; erro?: string } | undefined;

const texto = (formData: FormData, campo: string) => String(formData.get(campo) ?? "");

export async function salvarPerfil(_state: PerfilFormState, formData: FormData): Promise<PerfilFormState> {
  const payload = {
    nomeDono: texto(formData, "nomeDono"),
    nomeNegocio: texto(formData, "nomeNegocio"),
    whatsapp: texto(formData, "whatsapp"),
    cep: texto(formData, "cep"),
    logradouro: texto(formData, "logradouro"),
    numero: texto(formData, "numero"),
    complemento: texto(formData, "complemento"),
    bairro: texto(formData, "bairro"),
    cidade: texto(formData, "cidade"),
    estado: texto(formData, "estado"),
    mensagemWhatsapp: texto(formData, "mensagemWhatsapp"),
  };

  let token: string;
  try {
    const resposta = await apiPutAuth<AuthResponse>("/perfil", payload);
    token = resposta.token;
  } catch (error) {
    return { erro: error instanceof Error ? error.message : "Não foi possível salvar agora." };
  }

  // O nome do negocio vai dentro do token (aparece no menu), entao a sessao precisa do token novo.
  await salvarSessao(token);
  revalidatePath("/", "layout");
  return { ok: true };
}

export type LogoState = { ok?: boolean; erro?: string };

export async function enviarLogo(formData: FormData): Promise<LogoState> {
  const arquivo = formData.get("arquivo");
  if (!(arquivo instanceof File) || arquivo.size === 0) {
    return { erro: "Escolha uma imagem para a logo." };
  }

  const envio = new FormData();
  envio.append("arquivo", arquivo);

  try {
    await apiPutFormAuth<Perfil>("/perfil/logo", envio);
  } catch (error) {
    return { erro: error instanceof Error ? error.message : "Não foi possível enviar a logo agora." };
  }

  revalidatePath("/perfil");
  return { ok: true };
}

export async function removerLogo(): Promise<LogoState> {
  try {
    await apiDeleteAuth<Perfil>("/perfil/logo");
  } catch (error) {
    return { erro: error instanceof Error ? error.message : "Não foi possível remover a logo agora." };
  }

  revalidatePath("/perfil");
  return { ok: true };
}
