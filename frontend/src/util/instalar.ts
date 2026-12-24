import { useSyncExternalStore } from 'react'

/** O Chrome e o Edge avisam quando dá para instalar; o aviso fica guardado até a pessoa pedir. */
type ConviteParaInstalar = Event & { prompt: () => Promise<unknown> }

let convite: ConviteParaInstalar | null = null
const ouvintes = new Set<() => void>()

function trocar(novo: ConviteParaInstalar | null) {
  convite = novo
  ouvintes.forEach((avisar) => avisar())
}

/** Chamado uma vez, ao abrir: o aviso chega antes de qualquer tela pedir. */
export function esperarConviteParaInstalar() {
  window.addEventListener('beforeinstallprompt', (evento) => {
    evento.preventDefault()
    trocar(evento as ConviteParaInstalar)
  })
  window.addEventListener('appinstalled', () => trocar(null))
}

function ouvir(avisar: () => void) {
  ouvintes.add(avisar)
  return () => ouvintes.delete(avisar)
}

/** A função que abre a janela de instalar do navegador, ou null se ele não oferece (ou já está instalado). */
export function useInstalar(): (() => void) | null {
  const atual = useSyncExternalStore(ouvir, () => convite)
  if (!atual) return null
  return () => {
    // Cada aviso só serve uma vez
    trocar(null)
    void atual.prompt()
  }
}
