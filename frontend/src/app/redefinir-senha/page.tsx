import type { Metadata } from "next";
import Link from "next/link";
import { AuthSide, MobileTopBar } from "@/components/auth-side";
import { FormularioRedefinirSenha } from "@/components/formulario-redefinir-senha";

export const metadata: Metadata = {
  title: "Redefinir senha",
  robots: { index: false, follow: false },
};

export default async function RedefinirSenhaPage({
  searchParams,
}: {
  searchParams: Promise<{ token?: string }>;
}) {
  const { token } = await searchParams;

  return (
    <div className="auth-wrap">
      <AuthSide
        title="Nova senha, mesmo acesso de sempre."
        description="Escolha uma senha nova para voltar a enviar e acompanhar seus orçamentos."
      />
      <div className="auth-form-side">
        <MobileTopBar title="Redefinir senha" />
        {token ? (
          <FormularioRedefinirSenha token={token} />
        ) : (
          <div className="auth-form">
            <h1>Link incompleto</h1>
            <div className="form-error">Este link de redefinição está incompleto. Peça um novo.</div>
            <Link href="/esqueci-senha" className="btn btn-primary btn-block">
              Pedir novo link
            </Link>
          </div>
        )}
      </div>
    </div>
  );
}
