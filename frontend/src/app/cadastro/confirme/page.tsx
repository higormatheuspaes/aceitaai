import type { Metadata } from "next";
import { AuthSide, MobileTopBar } from "@/components/auth-side";
import { BotaoReenviarVerificacao } from "@/components/botao-reenviar-verificacao";

export const metadata: Metadata = {
  title: "Confirme seu e-mail",
  robots: { index: false, follow: false },
};

export default async function ConfirmeEmailPage({
  searchParams,
}: {
  searchParams: Promise<{ email?: string }>;
}) {
  const { email } = await searchParams;

  return (
    <div className="auth-wrap">
      <AuthSide
        title="Falta pouco. Confirme seu e-mail para começar."
        description="Mandamos um link de confirmação. Ele garante que é você mesmo quem está criando a conta e que sabemos como te avisar quando um cliente responder."
      />
      <div className="auth-form-side">
        <MobileTopBar title="Confirme seu e-mail" />
        <div className="auth-form">
          <h1>Confirme seu e-mail</h1>
          <div className="sub">
            Enviamos um link de confirmação para {email ? <strong>{email}</strong> : "o e-mail que você cadastrou"}.
            Abra sua caixa de entrada e clique no link para começar a usar o Aceita.ai.
          </div>

          <p className="texto-apoio">
            Não chegou em alguns minutos? Confira também a caixa de spam. Se ainda assim não encontrar, você pode
            pedir um novo link.
          </p>

          {email && <BotaoReenviarVerificacao email={email} />}
        </div>
      </div>
    </div>
  );
}
