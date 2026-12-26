import { useRef, useState, type FormEvent } from 'react'
import type { Rolagem } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { Boiando } from '../../dados/Boiando'
import { BotoesDeDado } from '../../dados/BotoesDeDado'
import { useBandeja } from '../../dados/contexto'
import { CorDoDado } from '../../dados/CorDoDado'
import { Dado } from '../../dados/Dado'
import { UltimasRolagens } from '../../dados/UltimasRolagens'
import { useBoiando } from '../../dados/usarBoiando'
import { nomeDoModo, sinal } from '../../util/formato'
import estilo from './BandejaDoOp.module.css'
import { Passos } from './Passos'

/** Todos os dados que caíram, com o que valeu em destaque, e o total. */
export function ResultadoDoOp({ rolagem: r, parada }: { rolagem: Rolagem; parada?: boolean }) {
  const modo = nomeDoModo(r.modo)
  return (
    <div key={r.id} className={estilo.resultado} data-parado={parada || undefined}>
      <h3 className={estilo.oQue}>{r.descricao ?? 'Dados'}</h3>
      <p className={estilo.expressao}>
        {r.expressao}
        {modo && `, ${modo}`}
      </p>
      <p className={estilo.dados} data-muitos={r.dados.length > 6 || undefined}>
        {r.dados.map((d, i) => (
          <span key={i} className={estilo.dado} data-fora={d.descartado || undefined}>
            {d.sinal < 0 && '−'}
            <Dado faces={d.faces} valor={d.valor} className={estilo.forma} />
            {d.descartado && <span className="so-leitor">não valeu</span>}
          </span>
        ))}
        {r.bonus !== 0 && <span className={estilo.bonus}>{sinal(r.bonus)}</span>}
      </p>
      <p className={`ds-numero ${estilo.total}`}>{r.total}</p>
    </div>
  )
}

/** No OP rola-se um d20 para cada ponto do atributo, e vale um só. O resto dos dados rola como em qualquer jogo. */
export function BandejaDoOp() {
  const bandeja = useBandeja()
  const { ultima } = bandeja
  const resultado = useRef<HTMLOutputElement>(null)
  const { boiando, noComeco } = useBoiando(ultima, resultado)
  const [aberto, setAberto] = useState(!ultima)
  const [quantos, setQuantos] = useState(2)
  const [menor, setMenor] = useState(false)
  const [bonus, setBonus] = useState(0)
  const [expressao, setExpressao] = useState('')

  function rolarTeste(evento: FormEvent) {
    evento.preventDefault()
    void bandeja.rolar(`${quantos}d20${bonus === 0 ? '' : bonus > 0 ? `+${bonus}` : bonus}`, undefined, false, menor ? 'FICA_O_MENOR' : 'FICA_O_MAIOR')
  }

  return (
    <section id="bandeja" className={`ds-folha ${estilo.bandeja}`} aria-labelledby="titulo-dados">
      <h2 id="titulo-dados" className="so-leitor">
        Dados
      </h2>
      <output ref={resultado} className={estilo.saida} aria-live="polite">
        {ultima ? <ResultadoDoOp key={ultima.id} rolagem={ultima} parada={ultima.id === noComeco} /> : <p>Toque numa perícia ou escolha os dados.</p>}
      </output>

      <div className={estilo.botoes}>
        {ultima && (
          <button
            type="button"
            className="ds-botao"
            disabled={bandeja.ocupado}
            onClick={() => void bandeja.rolar(ultima.expressao, ultima.descricao ?? undefined, false, ultima.modo)}
          >
            Rolar de novo
          </button>
        )}
        <button type="button" className="ds-botao ds-botao--contorno" aria-expanded={aberto} onClick={() => setAberto((a) => !a)}>
          Outro dado
        </button>
      </div>
      <Erro erro={bandeja.erro} />

      {aberto && (
        <div className={estilo.outro}>
          <form className={estilo.teste} onSubmit={rolarTeste}>
            <Passos rotulo="Quantos d20" valor={quantos} minimo={1} maximo={10} mudar={setQuantos} />
            <Passos rotulo="Bônus" valor={bonus} minimo={-20} maximo={40} mudar={setBonus} mostrar={sinal(bonus)} />
            <label className="ds-campo">
              <span>Vale</span>
              <select value={menor ? 'menor' : 'maior'} onChange={(e) => setMenor(e.target.value === 'menor')}>
                <option value="maior">o maior</option>
                <option value="menor">o menor</option>
              </select>
            </label>
            <button type="submit" className="ds-botao" disabled={bandeja.ocupado}>
              Rolar {quantos}d20
            </button>
          </form>
          <BotoesDeDado />
          <form
            className={estilo.livre}
            onSubmit={(e) => {
              e.preventDefault()
              void bandeja.rolar(expressao.trim())
            }}
          >
            <label className="ds-campo">
              <span>Outra conta</span>
              <input value={expressao} onChange={(e) => setExpressao(e.target.value)} placeholder="2d6+3" autoComplete="off" spellCheck={false} required />
            </label>
            <button type="submit" className="ds-botao ds-botao--contorno" disabled={bandeja.ocupado}>
              Rolar a conta
            </button>
          </form>
          <CorDoDado />
          <UltimasRolagens historico={bandeja.historico} />
        </div>
      )}
      {boiando && <Boiando rolagem={boiando} />}
    </section>
  )
}
