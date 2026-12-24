import { useEffect, useEffectEvent } from 'react'
import { useAparencia } from '../tema/aparencia'

const DE_ESCREVER = 'textarea, select, [contenteditable], input:not([type=radio], [type=checkbox], [type=button], [type=submit])'

/**
 * Liga teclas a ações enquanto a tela está aberta. Não vale enquanto a pessoa escreve, com um diálogo aberto,
 * com Ctrl/Alt/Windows nem segurando a tecla (segurar o "-" não pode matar ninguém).
 */
export function useAtalhos(acoes: Record<string, () => void>) {
  const { atalhos } = useAparencia()
  const apertou = useEffectEvent((evento: KeyboardEvent) => {
    if (evento.repeat || evento.ctrlKey || evento.altKey || evento.metaKey || evento.defaultPrevented) return
    if (evento.target instanceof Element && evento.target.closest(DE_ESCREVER)) return
    if (document.querySelector('dialog[open]')) return
    const acao = acoes[evento.key.toLowerCase()]
    if (!acao) return
    evento.preventDefault()
    acao()
  })
  useEffect(() => {
    if (!atalhos) return
    const ouvir = (evento: KeyboardEvent) => apertou(evento)
    window.addEventListener('keydown', ouvir)
    return () => window.removeEventListener('keydown', ouvir)
  }, [atalhos])
}
