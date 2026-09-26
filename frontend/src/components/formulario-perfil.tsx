"use client";

import { useActionState, useRef, useState } from "react";
import { salvarPerfil } from "@/app/actions/perfil";
import { CamposEndereco } from "@/components/campos-endereco";
import { montarMensagem, VARIAVEIS_MENSAGEM } from "@/lib/mensagem";
import type { Perfil } from "@/lib/types";

export function FormularioPerfil({
  perfil,
  linkExemplo,
  logo,
}: {
  perfil: Perfil;
  linkExemplo: string;
  logo: React.ReactNode;
}) {
  const [estado, formAction, salvando] = useActionState(salvarPerfil, undefined);

  const [nomeDono, setNomeDono] = useState(perfil.nomeDono);
  const [nomeNegocio, setNomeNegocio] = useState(perfil.nomeNegocio);
  const [whatsapp, setWhatsapp] = useState(perfil.whatsapp);
  const [mensagem, setMensagem] = useState(perfil.mensagemWhatsapp);
  const areaRef = useRef<HTMLTextAreaElement>(null);

  const semLink = mensagem.trim() !== "" && !mensagem.includes("{link}");

  function inserirVariavel(variavel: string) {
    const area = areaRef.current;
    const inicio = area?.selectionStart ?? mensagem.length;
    const fim = area?.selectionEnd ?? mensagem.length;
    setMensagem(mensagem.slice(0, inicio) + variavel + mensagem.slice(fim));

    requestAnimationFrame(() => {
      area?.focus();
      area?.setSelectionRange(inicio + variavel.length, inicio + variavel.length);
    });
  }

  const previa = montarMensagem(mensagem.trim() === "" ? perfil.mensagemPadrao : mensagem, {
    cliente: "Marina Souza",
    negocio: nomeNegocio.trim() || "Seu negócio",
    link: linkExemplo,
  });

  return (
    <>
      <div className="topbar">
        <h1>Meu perfil</h1>
      </div>

      <div className="content">
        <div className="builder-grid">
          <form className="builder-main" action={formAction}>
            {estado?.erro && <div className="form-error">{estado.erro}</div>}
            {estado?.ok && <div className="form-sucesso">Alterações salvas.</div>}

            <div className="card">
              <h3>Dados do negócio</h3>
              <div className="field">
                <label htmlFor="nomeNegocio">Nome do negócio</label>
                <input
                  id="nomeNegocio"
                  name="nomeNegocio"
                  type="text"
                  required
                  maxLength={120}
                  value={nomeNegocio}
                  onChange={(e) => setNomeNegocio(e.target.value)}
                />
                <div className="hint">É o nome que seu cliente vê no orçamento e no comprovante.</div>
              </div>
              <div className="field-row">
                <div className="field">
                  <label htmlFor="nomeDono">Seu nome</label>
                  <input
                    id="nomeDono"
                    name="nomeDono"
                    type="text"
                    required
                    maxLength={120}
                    value={nomeDono}
                    onChange={(e) => setNomeDono(e.target.value)}
                  />
                </div>
                <div className="field">
                  <label htmlFor="whatsapp">WhatsApp</label>
                  <input
                    id="whatsapp"
                    name="whatsapp"
                    type="text"
                    required
                    maxLength={30}
                    placeholder="(47) 99999-0000"
                    value={whatsapp}
                    onChange={(e) => setWhatsapp(e.target.value)}
                  />
                </div>
              </div>
              <div className="field-row">
                <div className="field">
                  <label htmlFor="documento">CPF ou CNPJ</label>
                  <input id="documento" type="text" value={perfil.documento} disabled readOnly />
                </div>
                <div className="field">
                  <label htmlFor="email">E-mail de acesso</label>
                  <input id="email" type="text" value={perfil.email} disabled readOnly />
                </div>
              </div>
              <div className="hint-linha" style={{ marginTop: 0 }}>
                O documento aparece nos comprovantes já emitidos e o e-mail é o seu login, por isso não são editáveis
                aqui.
              </div>
            </div>

            <div className="card">
              <h3>Endereço</h3>
              <CamposEndereco
                inicial={{
                  cep: perfil.cep ?? "",
                  logradouro: perfil.logradouro ?? "",
                  numero: perfil.numero ?? "",
                  complemento: perfil.complemento ?? "",
                  bairro: perfil.bairro ?? "",
                  cidade: perfil.cidade ?? "",
                  estado: perfil.estado ?? "",
                }}
              />
            </div>

            <div className="card">
              <h3>Mensagem do WhatsApp</h3>
              <p className="texto-apoio">
                É o texto que vai junto com o link quando você envia o orçamento. Toque nas variáveis para inserir: elas
                são trocadas pelos dados de cada orçamento.
              </p>

              <div className="variaveis">
                {VARIAVEIS_MENSAGEM.map((variavel) => (
                  <button key={variavel} type="button" className="chip" onClick={() => inserirVariavel(variavel)}>
                    {variavel}
                  </button>
                ))}
              </div>

              <div className="field" style={{ marginBottom: 10 }}>
                <textarea
                  id="mensagemWhatsapp"
                  name="mensagemWhatsapp"
                  aria-label="Mensagem do WhatsApp"
                  ref={areaRef}
                  rows={4}
                  maxLength={1000}
                  value={mensagem}
                  onChange={(e) => setMensagem(e.target.value)}
                />
                {semLink && (
                  <div className="hint cep-error">A mensagem precisa ter {"{link}"}, senão o cliente não recebe o orçamento.</div>
                )}
              </div>

              <div className="preview-titulo">COMO O CLIENTE VÊ</div>
              <div className="zap-bolha">{previa}</div>

              <button
                type="button"
                className="btn btn-text"
                style={{ paddingLeft: 0 }}
                onClick={() => setMensagem(perfil.mensagemPadrao)}
              >
                Restaurar texto padrão
              </button>
            </div>

            <div style={{ marginTop: 18 }}>
              <button className="btn btn-primary" type="submit" disabled={salvando || semLink}>
                {salvando ? "Salvando..." : "Salvar alterações"}
              </button>
            </div>
          </form>

          <div className="builder-preview">{logo}</div>
        </div>
      </div>
    </>
  );
}
