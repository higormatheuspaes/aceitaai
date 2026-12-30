# Aceita.ai

Orçamentos para profissionais autônomos, com aceite registrado por link.

O autônomo monta o orçamento e envia um link. O cliente abre sem criar conta e pode aceitar, recusar ou pedir ajuste. No aceite, o sistema gera um comprovante em PDF.

**[Testar a demonstração](https://aceitaai-lac.vercel.app/login)**: clique em "Testar sem cadastro". O servidor gratuito dorme sem uso e pode levar uns 2 minutos para acordar.

![Painel de orçamentos e a página que o cliente recebe](docs/capa.jpg)

## O que faz

- Cadastro do autônomo, com logo e mensagem de WhatsApp personalizada
- Clientes e orçamentos com itens, descontos e validade
- Página pública de resposta, no computador e no celular
- Nova versão do orçamento quando o cliente pede ajuste, no mesmo link e com histórico
- Comprovante em PDF com os dados do aceite e um código de verificação
- Demonstração sem cadastro, em uma conta temporária com exemplos

## Tecnologias

| Parte | Tecnologias |
| --- | --- |
| Back-end | Java 21, Spring Boot, Spring Security (JWT), JPA, OpenPDF |
| Front-end | Next.js, React, TypeScript |
| Banco | PostgreSQL |
| Entrega | Docker, GitHub Actions |

## Decisões do projeto

- **Prova do aceite:** o conteúdo do orçamento vira um hash SHA-256 no momento da resposta. Se algo mudar depois, o hash deixa de bater.
- **IP confiável:** o navegador fala com o Next.js, e não direto com a API. O IP do cliente só é aceito com uma chave interna entre os dois servidores.
- **Duas respostas ao mesmo tempo:** a linha do orçamento fica bloqueada durante a decisão, então só a primeira resposta vale.
- **Sessão:** o token fica em cookie `httpOnly`, fora do alcance do JavaScript da página.

## Rodando na sua máquina

Você precisa de Java 21, Node.js 22 e um PostgreSQL.

1. Crie `backend/src/main/resources/application-local.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/aceitaai
    username: postgres
    password: sua-senha
  jpa:
    hibernate:
      ddl-auto: update
jwt:
  secret: chave-em-base64 # openssl rand -base64 48
  expiration-ms: 86400000
app:
  internal-key: uma-chave-qualquer
```

2. Suba o back-end:

```bash
cd backend
./mvnw spring-boot:run
```

3. Copie `frontend/.env.example` para `frontend/.env.local`, repita a chave interna e suba o front-end:

```bash
cd frontend
npm install
npm run dev
```

Acesse http://localhost:3000.

## Testes

```bash
cd backend
./mvnw test
```

O teste do fluxo completo, com banco de verdade, roda no GitHub Actions.

## Situação

Em desenvolvimento. Faltam a confirmação de e-mail e WhatsApp e a cobrança da assinatura.
