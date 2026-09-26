import type { Metadata } from "next";
import Link from "next/link";
import { AuthSide, MobileTopBar } from "@/components/auth-side";

export const metadata: Metadata = {
  title: "Confirmar e-mail",
  robots: { index: false, follow: false },
};

export default async function ErroVerificarEmailPage({
  searchParams,
}: {
  searchParams: Promise<{ mensagem?: string }>;
}) {
  const { mensagem } = await searchParams;

  return (
    <div className="auth-wrap">
      <AuthSide
        title="Esse link não é mais válido."
        description="Pode ter expirado ou já ter sido usado. É só pedir um novo na tela de login."
      />
      <div className="auth-form-side">
        <MobileTopBar title="Confirmar e-mail" />
        <div className="auth-form">
          <h1>Não foi possível confirmar</h1>
          <div className="form-error">{mensagem ?? "Não foi possível confirmar seu e-mail."}</div>
          <Link href="/login" className="btn btn-primary btn-block">
            Ir para o login
          </Link>
        </div>
      </div>
    </div>
  );
}
