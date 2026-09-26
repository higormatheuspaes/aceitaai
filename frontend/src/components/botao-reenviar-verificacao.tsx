"use client";

import { useState, useTransition } from "react";
import { reenviarVerificacao } from "@/app/actions/auth";

export function BotaoReenviarVerificacao({ email }: { email: string }) {
  const [pendente, iniciar] = useTransition();
  const [aviso, setAviso] = useState<string | null>(null);

  function reenviar() {
    setAviso(null);
    iniciar(async () => {
      const resultado = await reenviarVerificacao(email);
      setAviso(resultado?.mensagem ?? resultado?.erro ?? null);
    });
  }

  return (
    <>
      {aviso && <div className="form-sucesso">{aviso}</div>}
      <button type="button" className="btn btn-outline" onClick={reenviar} disabled={pendente}>
        {pendente ? "Enviando..." : "Reenviar e-mail de confirmação"}
      </button>
    </>
  );
}
