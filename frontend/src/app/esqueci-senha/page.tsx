"use client";

import Link from "next/link";
import { useActionState } from "react";
import { esqueciSenha } from "@/app/actions/auth";
import { AuthSide, MobileTopBar } from "@/components/auth-side";

export default function EsqueciSenhaPage() {
  const [state, formAction, pending] = useActionState(esqueciSenha, undefined);

  return (
    <div className="auth-wrap">
      <AuthSide
        title="Sem acesso não tem orçamento enviado."
        description="Digite o e-mail da sua conta. Se ele existir na plataforma, mandamos um link para você escolher uma senha nova."
      />
      <div className="auth-form-side">
        <MobileTopBar title="Esqueci minha senha" />
        <form className="auth-form" action={formAction}>
          <h1>Esqueci minha senha</h1>
          <div className="sub">Enviamos um link para você criar uma senha nova.</div>

          {state?.erro && <div className="form-error">{state.erro}</div>}
          {state?.mensagem && <div className="form-sucesso">{state.mensagem}</div>}

          {!state?.mensagem && (
            <>
              <div className="field">
                <label htmlFor="email">E-mail</label>
                <input id="email" name="email" type="email" required placeholder="voce@negocio.com.br" />
              </div>
              <button className="btn btn-primary btn-block" type="submit" disabled={pending}>
                {pending ? "Enviando..." : "Enviar link"}
              </button>
            </>
          )}

          <div className="auth-alt-link">
            <Link href="/login">Voltar para o login</Link>
          </div>
        </form>
      </div>
    </div>
  );
}
