import { servidorAcordado } from "@/lib/api";

export const maxDuration = 20;

/** O navegador pergunta aqui se o backend ja acordou; o endereco dele nunca chega ao cliente. */
export async function GET() {
  return Response.json({ pronto: await servidorAcordado() });
}
