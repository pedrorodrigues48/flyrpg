// Como cada sistema se chama na tela. O nome certo vem da API (GET /inicio/sistemas): o do OP pode ser trocado lá,
// e a versão das regras já vem junto.
import { useEffect, useSyncExternalStore } from 'react'
import { inicio } from '../api/fly'
import type { Sistema, SistemaNaEscolha } from '../api/tipos'

const CHAVE = 'flyrpg.sistemas'
/** Só até a API responder pela primeira vez neste aparelho. */
const PADRAO: Record<Sistema, string> = { DND_5E: 'D&D 5e', OP: 'OP' }

/** A linha de baixo do nome. */
export const LINHA: Record<Sistema, string> = {
  DND_5E: 'Fantasia, masmorras e magia',
  OP: 'RPG de investigação paranormal',
}

function guardados(): Record<Sistema, string> {
  try {
    return { ...PADRAO, ...(JSON.parse(localStorage.getItem(CHAVE) ?? '{}') as Partial<Record<Sistema, string>>) }
  } catch {
    return PADRAO
  }
}

let nomes = guardados()
const ouvintes = new Set<() => void>()

/** Chegou a lista da API. Fica no aparelho para a próxima vez, com ou sem internet. */
export function guardarNomes(sistemas: SistemaNaEscolha[]) {
  const novos = { ...PADRAO, ...Object.fromEntries(sistemas.map((s) => [s.sistema, s.nome])) }
  if (novos.OP === nomes.OP && novos.DND_5E === nomes.DND_5E) return
  nomes = novos
  localStorage.setItem(CHAVE, JSON.stringify(nomes))
  ouvintes.forEach((avisar) => avisar())
}

/** Para quem abre uma tela de dentro sem passar pela escolha: o nome guardado pode ser antigo. */
export function useNomesEmDia() {
  useEffect(() => {
    // Sem internet, continua o que está guardado
    inicio.sistemas().then(guardarNomes, () => undefined)
  }, [])
}

export function useNomeDoSistema(sistema: Sistema) {
  return useSyncExternalStore(
    (avisar) => {
      ouvintes.add(avisar)
      return () => ouvintes.delete(avisar)
    },
    () => nomes[sistema],
  )
}
