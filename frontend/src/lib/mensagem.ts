export const VARIAVEIS_MENSAGEM = ["{cliente}", "{negocio}", "{link}"] as const;

type DadosMensagem = { cliente: string; negocio: string; link: string };

// Troca as variaveis do modelo pelos dados reais. Usa funcao no replace para que "$" nos dados nao seja interpretado.
export function montarMensagem(modelo: string, dados: DadosMensagem) {
  return modelo
    .replaceAll("{cliente}", () => dados.cliente)
    .replaceAll("{negocio}", () => dados.negocio)
    .replaceAll("{link}", () => dados.link);
}
