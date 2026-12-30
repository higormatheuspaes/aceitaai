import type { Metadata } from "next";
import { Inter, Manrope } from "next/font/google";
import "./globals.css";

const inter = Inter({
  variable: "--font-body",
  subsets: ["latin"],
});

const manrope = Manrope({
  variable: "--font-display",
  subsets: ["latin"],
});

// Na hospedagem gratuita o backend dorme sem uso e demora a acordar no primeiro acesso.
export const maxDuration = 60;

export const metadata: Metadata = {
  title: "Aceita.ai",
  description: "Orçamento profissional, aceite registrado, sem complicação.",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html lang="pt-BR" className={`${inter.variable} ${manrope.variable}`}>
      <body suppressHydrationWarning>{children}</body>
    </html>
  );
}
