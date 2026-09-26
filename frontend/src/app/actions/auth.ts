"use server";

import { redirect } from "next/navigation";
import { ApiError, apiPost, type AuthResponse } from "@/lib/api";
import { encerrarSessao, salvarSessao } from "@/lib/session";

export type AuthFormState = { erro?: string; codigo?: string } | undefined;

export async function cadastrar(
  _state: AuthFormState,
  formData: FormData
): Promise<AuthFormState> {
  const payload = {
    nomeDono: formData.get("nomeDono"),
    nomeNegocio: formData.get("nomeNegocio"),
    documento: formData.get("documento"),
    whatsapp: formData.get("whatsapp"),
    cep: formData.get("cep"),
    logradouro: formData.get("logradouro"),
    numero: formData.get("numero"),
    complemento: formData.get("complemento"),
    bairro: formData.get("bairro"),
    cidade: formData.get("cidade"),
    estado: formData.get("estado"),
    email: formData.get("email"),
    senha: formData.get("senha"),
  };

  let email: string;
  try {
    await apiPost<{ mensagem: string }>("/auth/cadastro", payload);
    email = String(payload.email ?? "");
  } catch (error) {
    return { erro: error instanceof Error ? error.message : "Erro ao criar conta." };
  }

  // Sem login automatico: a conta so fica utilizavel depois de confirmar o e-mail.
  redirect(`/cadastro/confirme?email=${encodeURIComponent(email)}`);
}

export async function login(
  _state: AuthFormState,
  formData: FormData
): Promise<AuthFormState> {
  const payload = {
    email: formData.get("email"),
    senha: formData.get("senha"),
  };

  let token: string;
  try {
    const data = await apiPost<AuthResponse>("/auth/login", payload);
    token = data.token;
  } catch (error) {
    if (error instanceof ApiError) {
      return { erro: error.message, codigo: error.codigo };
    }
    return { erro: "E-mail ou senha invalidos." };
  }

  await salvarSessao(token);
  redirect("/dashboard");
}

export async function sair() {
  await encerrarSessao();
  redirect("/login");
}

export type MensagemState = { mensagem?: string; erro?: string } | undefined;

export async function reenviarVerificacao(email: string): Promise<MensagemState> {
  try {
    const data = await apiPost<{ mensagem: string }>("/auth/reenviar-verificacao", { email });
    return { mensagem: data.mensagem };
  } catch (error) {
    return { erro: error instanceof Error ? error.message : "Não foi possível reenviar agora." };
  }
}

export async function esqueciSenha(
  _state: MensagemState,
  formData: FormData
): Promise<MensagemState> {
  const email = formData.get("email");
  try {
    const data = await apiPost<{ mensagem: string }>("/auth/esqueci-senha", { email });
    return { mensagem: data.mensagem };
  } catch (error) {
    return { erro: error instanceof Error ? error.message : "Não foi possível enviar agora." };
  }
}

export async function redefinirSenha(
  token: string,
  _state: AuthFormState,
  formData: FormData
): Promise<AuthFormState> {
  const novaSenha = formData.get("novaSenha");
  const confirmarSenha = formData.get("confirmarSenha");

  if (novaSenha !== confirmarSenha) {
    return { erro: "As senhas digitadas são diferentes." };
  }

  let sessao: AuthResponse;
  try {
    sessao = await apiPost<AuthResponse>("/auth/redefinir-senha", { token, novaSenha });
  } catch (error) {
    return { erro: error instanceof Error ? error.message : "Não foi possível redefinir a senha." };
  }

  await salvarSessao(sessao.token);
  redirect("/dashboard");
}
