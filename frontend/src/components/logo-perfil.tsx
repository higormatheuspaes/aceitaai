"use client";

import { useEffect, useRef, useState, useTransition } from "react";
import { enviarLogo, removerLogo } from "@/app/actions/perfil";
import { iniciais } from "@/lib/formato";

const LIMITE_BYTES = 1024 * 1024;

export function LogoPerfil({
  logoUrl,
  nomeNegocio,
  disponivel,
  demo,
}: {
  logoUrl: string | null;
  nomeNegocio: string;
  disponivel: boolean;
  demo: boolean;
}) {
  const [arquivo, setArquivo] = useState<File | null>(null);
  const [previa, setPrevia] = useState<string | null>(null);
  const [erro, setErro] = useState<string | null>(null);
  const [processando, iniciar] = useTransition();
  const campoRef = useRef<HTMLInputElement>(null);

  // Libera a URL temporaria da previa quando ela muda ou o componente sai da tela.
  useEffect(() => {
    return () => {
      if (previa) URL.revokeObjectURL(previa);
    };
  }, [previa]);

  function escolher(evento: React.ChangeEvent<HTMLInputElement>) {
    const escolhido = evento.target.files?.[0] ?? null;
    setErro(null);
    setArquivo(null);
    setPrevia(null);
    if (!escolhido) return;

    if (escolhido.type !== "image/png" && escolhido.type !== "image/jpeg") {
      setErro("Use uma imagem PNG ou JPG.");
      return;
    }
    if (escolhido.size > LIMITE_BYTES) {
      setErro("A imagem deve ter no máximo 1 MB.");
      return;
    }
    setArquivo(escolhido);
    setPrevia(URL.createObjectURL(escolhido));
  }

  function limparSelecao() {
    setArquivo(null);
    setPrevia(null);
    if (campoRef.current) campoRef.current.value = "";
  }

  function enviar() {
    if (!arquivo) return;
    const dados = new FormData();
    dados.append("arquivo", arquivo);

    setErro(null);
    iniciar(async () => {
      const resultado = await enviarLogo(dados);
      if (resultado.erro) {
        setErro(resultado.erro);
        return;
      }
      limparSelecao();
    });
  }

  function remover() {
    setErro(null);
    iniciar(async () => {
      const resultado = await removerLogo();
      if (resultado.erro) setErro(resultado.erro);
    });
  }

  const exibida = previa ?? logoUrl;

  if (demo) {
    return (
      <div className="card">
        <h3>Logo</h3>
        <p className="texto-apoio">
          Aparece na página do orçamento que o cliente abre e no comprovante em PDF. Esta é uma logo de exemplo: na
          demonstração, o envio de imagens fica desligado por segurança.
        </p>
        <div className="logo-atual">
          {logoUrl ? (
            // eslint-disable-next-line @next/next/no-img-element -- imagem pequena, ja no tamanho certo
            <img src={logoUrl} alt={`Logo de ${nomeNegocio}`} />
          ) : (
            <div className="logo-vazia">{iniciais(nomeNegocio) || "?"}</div>
          )}
        </div>
      </div>
    );
  }

  return (
    <div className="card">
      <h3>Logo</h3>
      <p className="texto-apoio">
        Aparece na página do orçamento que o cliente abre e no comprovante em PDF. Use PNG ou JPG de até 1 MB; ela é
        reduzida automaticamente.
      </p>

      <div className="logo-atual">
        {exibida ? (
          // eslint-disable-next-line @next/next/no-img-element -- imagem externa (Supabase) ja reduzida a 400 px
          <img src={exibida} alt={`Logo de ${nomeNegocio}`} />
        ) : (
          <div className="logo-vazia">{iniciais(nomeNegocio) || "?"}</div>
        )}
      </div>

      {!disponivel && (
        <div className="hint-linha" style={{ marginTop: 0, marginBottom: 10 }}>
          O envio de logo está indisponível no momento.
        </div>
      )}
      {erro && <div className="form-error">{erro}</div>}

      {/* O seletor nativo nao aceita estilo e estoura o card; ele fica escondido e o botao abaixo o aciona. */}
      <input
        ref={campoRef}
        type="file"
        hidden
        accept="image/png,image/jpeg"
        onChange={escolher}
        disabled={!disponivel || processando}
        aria-label="Escolher arquivo da logo"
      />
      <div className="escolher-arquivo">
        <button
          type="button"
          className="btn btn-outline"
          onClick={() => campoRef.current?.click()}
          disabled={!disponivel || processando}
        >
          Escolher imagem
        </button>
        <span className="nome-arquivo">{arquivo ? arquivo.name : "Nenhuma imagem escolhida"}</span>
      </div>

      <div style={{ display: "flex", gap: 8, flexWrap: "wrap", marginTop: 12 }}>
        <button type="button" className="btn btn-primary" onClick={enviar} disabled={!arquivo || processando}>
          {processando ? "Enviando..." : "Salvar logo"}
        </button>
        {logoUrl && !arquivo && (
          <button type="button" className="btn btn-outline" onClick={remover} disabled={processando}>
            Remover logo
          </button>
        )}
      </div>
    </div>
  );
}
