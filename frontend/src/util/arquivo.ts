/** Baixa um JSON com espaços, para dar para ler e mudar à mão. */
export function baixarJson(nome: string, conteudo: unknown) {
  const url = URL.createObjectURL(new Blob([JSON.stringify(conteudo, null, 2)], { type: 'application/json' }))
  const link = document.createElement('a')
  link.href = url
  link.download = `${nomeDeArquivo(nome)}.json`
  link.click()
  // O navegador precisa de um instante para começar a baixar antes de soltar o endereço
  setTimeout(() => URL.revokeObjectURL(url), 1000)
}

/** "Povo do Sal" vira "povo-do-sal". */
export function nomeDeArquivo(nome: string) {
  return nome.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '') || 'conteudo'
}
