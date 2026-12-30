import { obterToken } from "@/lib/session";

const API_URL = process.env.API_URL ?? "http://localhost:8080";

export type AuthResponse = {
  token: string;
  autonomoId: number;
  nomeNegocio: string;
};

export class ApiError extends Error {
  status: number;
  /** Codigo estavel do erro (ex: "email_nao_verificado"), quando a API manda um; nao depende do texto. */
  codigo?: string;

  constructor(mensagem: string, status: number, codigo?: string) {
    super(mensagem);
    this.status = status;
    this.codigo = codigo;
  }
}

function montarMensagem(
  data: { erro?: string; message?: string; campos?: Record<string, string> } | null
) {
  const base = data?.erro ?? data?.message ?? "Erro ao comunicar com o servidor.";
  if (data?.campos && Object.keys(data.campos).length > 0) {
    const detalhes = Object.entries(data.campos)
      .map(([campo, motivo]) => `${campo}: ${motivo}`)
      .join("; ");
    return `${base} (${detalhes})`;
  }
  return base;
}

async function request<T>(path: string, options: RequestInit = {}, autenticado = false): Promise<T> {
  // Com FormData o fetch define o Content-Type sozinho (com o boundary do multipart).
  const headers: Record<string, string> = {
    ...(options.body instanceof FormData ? {} : { "Content-Type": "application/json" }),
    ...(options.headers as Record<string, string> | undefined),
  };

  if (autenticado) {
    const token = await obterToken();
    if (token) {
      headers.Authorization = `Bearer ${token}`;
    }
  }

  const response = await fetch(`${API_URL}${path}`, { ...options, headers, cache: "no-store" });
  const data = await response.json().catch(() => null);

  if (!response.ok) {
    throw new ApiError(montarMensagem(data), response.status, data?.codigo);
  }

  return data as T;
}

/** Na hospedagem gratuita o backend dorme sem uso. So a tentativa ja faz ele comecar a acordar. */
export async function servidorAcordado(): Promise<boolean> {
  try {
    const resposta = await fetch(`${API_URL}/publico/saude`, {
      cache: "no-store",
      signal: AbortSignal.timeout(10_000),
    });
    return resposta.ok;
  } catch {
    return false;
  }
}

/** Busca um arquivo (ex: PDF) sem interpretar o corpo como JSON; erros da API viram ApiError. */
export async function apiBaixar(path: string, autenticado = false): Promise<Response> {
  const headers: Record<string, string> = {};

  if (autenticado) {
    const token = await obterToken();
    if (token) {
      headers.Authorization = `Bearer ${token}`;
    }
  }

  const response = await fetch(`${API_URL}${path}`, { headers, cache: "no-store" });
  if (!response.ok) {
    const data = await response.json().catch(() => null);
    throw new ApiError(montarMensagem(data), response.status);
  }
  return response;
}

export function apiPost<T>(path: string, body: unknown, headers?: Record<string, string>): Promise<T> {
  return request<T>(path, { method: "POST", body: JSON.stringify(body), headers });
}

export function apiGet<T>(path: string): Promise<T> {
  return request<T>(path, { method: "GET" });
}

export function apiGetAuth<T>(path: string): Promise<T> {
  return request<T>(path, { method: "GET" }, true);
}

export function apiPostAuth<T>(path: string, body: unknown, headers?: Record<string, string>): Promise<T> {
  return request<T>(path, { method: "POST", body: JSON.stringify(body), headers }, true);
}

export function apiPutAuth<T>(path: string, body: unknown): Promise<T> {
  return request<T>(path, { method: "PUT", body: JSON.stringify(body) }, true);
}

export function apiPutFormAuth<T>(path: string, formData: FormData): Promise<T> {
  return request<T>(path, { method: "PUT", body: formData }, true);
}

export function apiDeleteAuth<T>(path: string): Promise<T> {
  return request<T>(path, { method: "DELETE" }, true);
}
