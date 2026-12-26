import { useRef, useState, type FormEvent } from 'react'
import { Erro } from '../componentes/Erro'
import { useSistema } from '../sistemas/endereco'
import { BandejaDoOp } from '../sistemas/op/BandejaDoOp'
import { useAparencia } from '../tema/aparencia'
import estilo from './Bandeja.module.css'
import { BotoesDeDado } from './BotoesDeDado'
import { modoPara, useBandeja } from './contexto'
import { ModoDoD20 } from './ModoDoD20'
import { CorDoDado } from './CorDoDado'
import { Resultado } from './Resultado'
import { UltimasRolagens } from './UltimasRolagens'
import { Boiando } from './Boiando'
import { useBoiando } from './usarBoiando'

/** Cada sistema rola do seu jeito: o OP junta vários d20 e fica um. */
export function Bandeja() {
  return useSistema() === 'OP' ? <BandejaDoOp /> : <BandejaDoDnd5e />
}

/** A bandeja de dados: rola qualquer expressão e guarda o histórico. */
function BandejaDoDnd5e() {
  const bandeja = useBandeja()
  const [expressao, setExpressao] = useState('1d20')
  const [descricao, setDescricao] = useState('')
  const resultado = useRef<HTMLOutputElement>(null)
  const { ultima } = bandeja
  const { boiando, noComeco } = useBoiando(ultima, resultado)
  const { atalhos } = useAparencia()

  function enviar(evento: FormEvent) {
    evento.preventDefault()
    void bandeja.rolar(expressao.trim(), descricao.trim() || undefined)
  }

  const modoAplicado = modoPara(expressao, bandeja.modo)

  return (
    <section id="bandeja" className={`ds-folha ${estilo.bandeja}`} aria-labelledby="titulo-dados">
      <h2 id="titulo-dados" className="so-leitor">
        Dados
      </h2>

      <output ref={resultado} className={estilo.resultado} aria-live="polite">
        {ultima ? <Resultado rolagem={ultima} parada={ultima.id === noComeco} /> : <p className="discreto">Role um dado para começar.</p>}
      </output>

      <ModoDoD20 />
      <BotoesDeDado />

      <form className={estilo.formulario} onSubmit={enviar}>
        <label className="campo">
          <span>Expressão</span>
          <input
            value={expressao}
            onChange={(e) => setExpressao(e.target.value)}
            placeholder="2d6+3"
            autoComplete="off"
            spellCheck={false}
            required
          />
        </label>
        <label className="campo">
          <span>Para quê</span>
          <input value={descricao} onChange={(e) => setDescricao(e.target.value)} placeholder="Ataque com o machado" />
        </label>
        <button className="botao" disabled={bandeja.ocupado}>
          {modoAplicado === 'NORMAL' ? 'Rolar' : `Rolar com ${modoAplicado === 'VANTAGEM' ? 'vantagem' : 'desvantagem'}`}
        </button>
      </form>

      <Erro erro={bandeja.erro} />

      {boiando && <Boiando rolagem={boiando} />}

      <CorDoDado />

      {atalhos && (
        <p className={`discreto ${estilo.teclas}`}>
          Teclado: <kbd>1</kbd> a <kbd>7</kbd> rolam do d4 ao d100; <kbd>N</kbd>, <kbd>V</kbd> e <kbd>D</kbd> trocam para
          normal, vantagem e desvantagem.
        </p>
      )}

      <UltimasRolagens historico={bandeja.historico} />
    </section>
  )
}
