"use client";

import Link from "next/link";
import { useActionState, useState, useTransition } from "react";
import { login, reenviarVerificacao } from "@/app/actions/auth";
import { AuthSide, MobileTopBar } from "@/components/auth-side";

export default function LoginPage() {
  const [state, formAction, pending] = useActionState(login, undefined);
  const [email, setEmail] = useState("");
  const [reenviando, iniciarReenvio] = useTransition();
  const [avisoReenvio, setAvisoReenvio] = useState<string | null>(null);

  function reenviar() {
    setAvisoReenvio(null);
    iniciarReenvio(async () => {
      const resultado = await reenviarVerificacao(email);
      setAvisoReenvio(resultado?.mensagem ?? resultado?.erro ?? null);
    });
  }

  return (
    <div className="auth-wrap">
      <AuthSide
        title="Orçamento profissional, aceite registrado, sem complicação."
        description="Envie um link, o cliente confirma, você tem o comprovante. Feito para quem trabalha sozinho e não tem tempo pra burocracia."
      />
      <div className="auth-form-side">
        <MobileTopBar title="Entrar" />
        <form className="auth-form" action={formAction}>
          <h1>Entrar</h1>
          <div className="sub">Acesse sua conta pra gerenciar seus orçamentos.</div>

          {state?.erro && (
            <div className="form-error">
              {state.erro}
              {state.codigo === "email_nao_verificado" && (
                <div style={{ marginTop: 8 }}>
                  <button
                    type="button"
                    className="link-acao"
                    style={{ background: "none", border: 0, padding: 0, cursor: "pointer" }}
                    onClick={reenviar}
                    disabled={reenviando || !email}
                  >
                    {reenviando ? "Reenviando..." : "Reenviar e-mail de confirmação"}
                  </button>
                </div>
              )}
            </div>
          )}
          {avisoReenvio && <div className="form-sucesso">{avisoReenvio}</div>}

          <div className="field">
            <label htmlFor="email">E-mail</label>
            <input
              id="email"
              name="email"
              type="email"
              required
              placeholder="voce@negocio.com.br"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
            />
          </div>
          <div className="field">
            <label htmlFor="senha">Senha</label>
            <input id="senha" name="senha" type="password" required />
          </div>
          <div className="hint-linha" style={{ marginTop: -8, marginBottom: 16, textAlign: "right" }}>
            <Link href="/esqueci-senha">Esqueci minha senha</Link>
          </div>
          <button className="btn btn-primary btn-block" type="submit" disabled={pending}>
            {pending ? "Entrando..." : "Entrar"}
          </button>
          <div className="auth-alt-link">
            Não tem conta? <Link href="/cadastro">Criar conta</Link>
          </div>
        </form>
      </div>
    </div>
  );
}
