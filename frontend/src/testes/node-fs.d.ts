// Os testes rodam no Node, então podem ler os arquivos do projeto direto do disco.
// Só o pedacinho do node:fs que eles usam (o projeto não instala os tipos do Node).
declare module 'node:fs' {
  export function readFileSync(caminho: string, codificacao: 'utf8'): string
  export function readdirSync(caminho: string, opcoes: { recursive: true }): string[]
}
