"use client";

import { useEffect, useRef, useState, useTransition } from "react";
import { entrarNaDemonstracao } from "@/app/actions/auth";

const LIMITE_MS = 4 * 60 * 1000;
const INTERVALO_MS = 3000;

async function servidorPronto() {
  try {
    const resposta = await fetch("/api/servidor", { cache: "no-store" });
    return ((await resposta.json()) as { pronto: boolean }).pronto;
  } catch {
    return false;
  }
}

export function EntrarDemo() {
  const [esperando, setEsperando] = useState(false);
  const [erro, setErro] = useState<string | null>(null);
  const [entrando, iniciarEntrada] = useTransition();
  const ativo = useRef(true);

  // Comeca a acordar o servidor assim que a tela abre, antes de a pessoa clicar.
  useEffect(() => {
    ativo.current = true;
    void servidorPronto();
    return () => {
      ativo.current = false;
    };
  }, []);

  async function entrar() {
    setErro(null);
    setEsperando(true);

    const limite = Date.now() + LIMITE_MS;
    let pronto = await servidorPronto();
    while (!pronto && ativo.current && Date.now() < limite) {
      await new Promise((resolver) => setTimeout(resolver, INTERVALO_MS));
      pronto = await servidorPronto();
    }
    if (!ativo.current) return;

    setEsperando(false);
    if (!pronto) {
      setErro("O servidor demorou demais para responder. Tente novamente em instantes.");
      return;
    }
    iniciarEntrada(async () => {
      const resultado = await entrarNaDemonstracao();
      if (resultado?.erro) setErro(resultado.erro);
    });
  }

  const ocupado = esperando || entrando;

  return (
    <div className="entrar-demo">
      <button className="btn btn-outline btn-block" type="button" onClick={entrar} disabled={ocupado}>
        {ocupado ? "Preparando a demonstração..." : "Testar sem cadastro"}
      </button>
      <p role="status">
        {ocupado
          ? "O servidor gratuito dorme sem uso e pode levar uns 2 minutos para acordar. Você entra sozinho quando ele estiver pronto."
          : "Conta de teste com exemplos prontos, apagada após 24 horas."}
      </p>
      {erro && <div className="form-error">{erro}</div>}
    </div>
  );
}
