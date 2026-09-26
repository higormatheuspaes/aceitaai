"use client";

import { useState } from "react";

type ViaCepResponse = {
  erro?: boolean;
  logradouro?: string;
  bairro?: string;
  localidade?: string;
  uf?: string;
};

export type Endereco = {
  cep: string;
  logradouro: string;
  numero: string;
  complemento: string;
  bairro: string;
  cidade: string;
  estado: string;
};

export function CamposEndereco({ inicial }: { inicial?: Partial<Endereco> }) {
  const [cep, setCep] = useState(inicial?.cep ?? "");
  const [logradouro, setLogradouro] = useState(inicial?.logradouro ?? "");
  const [numero, setNumero] = useState(inicial?.numero ?? "");
  const [complemento, setComplemento] = useState(inicial?.complemento ?? "");
  const [bairro, setBairro] = useState(inicial?.bairro ?? "");
  const [cidade, setCidade] = useState(inicial?.cidade ?? "");
  const [estado, setEstado] = useState(inicial?.estado ?? "");
  const [buscandoCep, setBuscandoCep] = useState(false);
  const [erroCep, setErroCep] = useState<string | null>(null);

  async function handleCepBlur(event: React.FocusEvent<HTMLInputElement>) {
    const digits = event.target.value.replace(/\D/g, "");
    setErroCep(null);

    if (digits.length !== 8) {
      return;
    }

    setBuscandoCep(true);
    try {
      const response = await fetch(`https://viacep.com.br/ws/${digits}/json/`);
      const data: ViaCepResponse = await response.json();

      if (data.erro) {
        setErroCep("CEP não encontrado.");
        return;
      }

      setLogradouro(data.logradouro ?? "");
      setBairro(data.bairro ?? "");
      setCidade(data.localidade ?? "");
      setEstado(data.uf ?? "");
    } catch {
      setErroCep("Não foi possível buscar o CEP agora. Preencha manualmente.");
    } finally {
      setBuscandoCep(false);
    }
  }

  return (
    <>
      <div className="field">
        <label htmlFor="cep">CEP</label>
        <input
          id="cep"
          name="cep"
          type="text"
          placeholder="89010-000"
          value={cep}
          onChange={(e) => setCep(e.target.value)}
          onBlur={handleCepBlur}
          maxLength={9}
        />
        {buscandoCep && <div className="hint">Buscando endereço...</div>}
        {erroCep && <div className="hint cep-error">{erroCep}</div>}
      </div>

      <div className="field-row">
        <div className="field" style={{ flex: 2 }}>
          <label htmlFor="logradouro">Rua</label>
          <input
            id="logradouro"
            name="logradouro"
            type="text"
            value={logradouro}
            onChange={(e) => setLogradouro(e.target.value)}
          />
        </div>
        <div className="field" style={{ flex: 1 }}>
          <label htmlFor="numero">Número</label>
          <input id="numero" name="numero" type="text" value={numero} onChange={(e) => setNumero(e.target.value)} />
        </div>
      </div>

      <div className="field-row">
        <div className="field" style={{ flex: 1 }}>
          <label htmlFor="complemento">Complemento</label>
          <input
            id="complemento"
            name="complemento"
            type="text"
            placeholder="Opcional"
            value={complemento}
            onChange={(e) => setComplemento(e.target.value)}
          />
        </div>
        <div className="field" style={{ flex: 1 }}>
          <label htmlFor="bairro">Bairro</label>
          <input id="bairro" name="bairro" type="text" value={bairro} onChange={(e) => setBairro(e.target.value)} />
        </div>
      </div>

      <div className="field-row">
        <div className="field" style={{ flex: 2 }}>
          <label htmlFor="cidade">Cidade</label>
          <input id="cidade" name="cidade" type="text" value={cidade} onChange={(e) => setCidade(e.target.value)} />
        </div>
        <div className="field" style={{ flex: 1 }}>
          <label htmlFor="estado">UF</label>
          <input
            id="estado"
            name="estado"
            type="text"
            maxLength={2}
            value={estado}
            onChange={(e) => setEstado(e.target.value.toUpperCase())}
          />
        </div>
      </div>
    </>
  );
}
