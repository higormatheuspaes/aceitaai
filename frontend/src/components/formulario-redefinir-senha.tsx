"use client";

import Link from "next/link";
import { useActionState } from "react";
import { redefinirSenha } from "@/app/actions/auth";

export function FormularioRedefinirSenha({ token }: { token: string }) {
  const [state, formAction, pending] = useActionState(redefinirSenha.bind(null, token), undefined);

  return (
    <form className="auth-form" action={formAction}>
      <h1>Escolher nova senha</h1>
      <div className="sub">Defina uma senha nova para a sua conta.</div>

      {state?.erro && <div className="form-error">{state.erro}</div>}

      <div className="field">
        <label htmlFor="novaSenha">Nova senha</label>
        <input id="novaSenha" name="novaSenha" type="password" required minLength={6} />
      </div>
      <div className="field">
        <label htmlFor="confirmarSenha">Confirmar nova senha</label>
        <input id="confirmarSenha" name="confirmarSenha" type="password" required minLength={6} />
      </div>
      <button className="btn btn-primary btn-block" type="submit" disabled={pending}>
        {pending ? "Salvando..." : "Salvar nova senha"}
      </button>
      <div className="auth-alt-link">
        <Link href="/login">Voltar para o login</Link>
      </div>
    </form>
  );
}
