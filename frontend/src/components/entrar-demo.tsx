"use client";

import { useActionState } from "react";
import { entrarNaDemonstracao } from "@/app/actions/auth";

export function EntrarDemo() {
  const [state, formAction, pending] = useActionState(entrarNaDemonstracao, undefined);

  return (
    <form action={formAction} className="entrar-demo">
      <button className="btn btn-outline btn-block" type="submit" disabled={pending}>
        {pending ? "Preparando a demonstração..." : "Testar sem cadastro"}
      </button>
      <p role="status">
        {pending
          ? "O primeiro acesso pode levar até um minuto."
          : "Conta de teste com exemplos prontos, apagada em 24 horas."}
      </p>
      {state?.erro && <div className="form-error">{state.erro}</div>}
    </form>
  );
}
