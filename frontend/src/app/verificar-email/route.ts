import { NextRequest, NextResponse } from "next/server";
import { ApiError, apiGet, type AuthResponse } from "@/lib/api";
import { salvarSessao } from "@/lib/session";

/**
 * Rota (nao pagina) de proposito: o clique no link do e-mail precisa gravar o cookie de sessao, e o Next
 * so deixa gravar cookie em uma Server Action de verdade (disparada por um form/botao) ou aqui, num Route
 * Handler. Uma pagina (Server Component) so pode ler cookie, nunca escrever, mesmo chamando uma "use server".
 */
export async function GET(request: NextRequest) {
  const token = request.nextUrl.searchParams.get("token");

  if (!token) {
    return NextResponse.redirect(
      new URL(`/verificar-email/erro?mensagem=${encodeURIComponent("Link de confirmação incompleto.")}`, request.url)
    );
  }

  try {
    const sessao = await apiGet<AuthResponse>(`/auth/verificar-email?token=${encodeURIComponent(token)}`);
    await salvarSessao(sessao.token);
    return NextResponse.redirect(new URL("/dashboard", request.url));
  } catch (error) {
    const mensagem = error instanceof ApiError ? error.message : "Não foi possível confirmar seu e-mail.";
    return NextResponse.redirect(new URL(`/verificar-email/erro?mensagem=${encodeURIComponent(mensagem)}`, request.url));
  }
}
