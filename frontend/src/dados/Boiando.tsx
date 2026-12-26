import type { Rolagem } from '../api/tipos'
import estilo from './Bandeja.module.css'

/**
 * No celular a bandeja fica no fim da página: quem rola uma perícia lá em cima
 * vê o resultado aqui, no pé da tela. O leitor de tela já ouve pelo resultado da bandeja.
 */
export function Boiando({ rolagem }: { rolagem: Rolagem }) {
  return (
    <div key={rolagem.id} className={`ds-folha ${estilo.boiando}`} aria-hidden="true">
      <span className={`numero ${estilo.totalBoiando} ${rolagem.umNatural ? estilo.falha : ''}`}>{rolagem.total}</span>
      <span>
        <strong>{rolagem.descricao ?? rolagem.expressao}</strong>
        <span className="discreto">
          {' '}
          {rolagem.vinteNatural ? '20 natural, ' : rolagem.umNatural ? '1 natural, ' : ''}
          {rolagem.expressao}
        </span>
      </span>
    </div>
  )
}
