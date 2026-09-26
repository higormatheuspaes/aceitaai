"use client";

import Link from "next/link";
import { useActionState } from "react";
import { cadastrar } from "@/app/actions/auth";
import { AuthSide, MobileTopBar } from "@/components/auth-side";
import { CamposEndereco } from "@/components/campos-endereco";

export default function CadastroPage() {
  const [state, formAction, pending] = useActionState(cadastrar, undefined);

  return (
    <div className="auth-wrap">
      <AuthSide
        title="Leva 3 minutos. Só pedimos o que precisamos pra validar seu negócio."
        description="Nome, documento e endereço servem pra deixar seu orçamento com validade real perante o cliente — e pra evitar conta fraudulenta na plataforma."
      />
      <div className="auth-form-side">
        <MobileTopBar title="Criar conta" />
        <form className="auth-form" action={formAction}>
          <h1>Criar conta</h1>
          <div className="sub">Dados do seu negócio</div>

          {state?.erro && <div className="form-error">{state.erro}</div>}

          <div className="field">
            <label htmlFor="nomeDono">Seu nome</label>
            <input id="nomeDono" name="nomeDono" type="text" required />
          </div>
          <div className="field">
            <label htmlFor="nomeNegocio">Nome do negócio</label>
            <input
              id="nomeNegocio"
              name="nomeNegocio"
              type="text"
              required
              placeholder="Como aparece pro seu cliente"
            />
          </div>
          <div className="field-row">
            <div className="field">
              <label htmlFor="documento">CPF ou CNPJ</label>
              <input id="documento" name="documento" type="text" required />
            </div>
            <div className="field">
              <label htmlFor="whatsapp">WhatsApp</label>
              <input id="whatsapp" name="whatsapp" type="text" required placeholder="(47) 99999-0000" />
            </div>
          </div>

          <CamposEndereco />

          <div className="field">
            <label htmlFor="email">E-mail</label>
            <input id="email" name="email" type="email" required />
          </div>
          <div className="field">
            <label htmlFor="senha">Senha</label>
            <input id="senha" name="senha" type="password" required minLength={6} />
          </div>
          <button className="btn btn-primary btn-block" type="submit" disabled={pending}>
            {pending ? "Criando conta..." : "Continuar"}
          </button>
          <div className="auth-alt-link">
            Já tem conta? <Link href="/login">Entrar</Link>
          </div>
        </form>
      </div>
    </div>
  );
}
