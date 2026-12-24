// Os testes rodam no Node, então podem ler os arquivos do projeto direto do disco.
// Só o pedacinho do Node que eles e o vite.config usam (o projeto não instala os tipos do Node).
declare module 'node:fs' {
  export function readFileSync(caminho: string, codificacao: 'utf8'): string
  export function readdirSync(caminho: string): string[]
  export function readdirSync(caminho: string, opcoes: { recursive: true }): string[]
}
declare module 'node:crypto' {
  export function createHash(tipo: 'sha256'): { update(texto: string): { digest(formato: 'hex'): string } }
}
declare module 'node:process' {
  export const env: Record<string, string | undefined>
}
