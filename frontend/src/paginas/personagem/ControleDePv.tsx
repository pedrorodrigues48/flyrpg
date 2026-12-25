import { useState } from 'react'
import { estado as api } from '../../api/fly'
import type { Estado } from '../../api/tipos'
import { useBandeja } from '../../dados/contexto'
import { useAparencia } from '../../tema/aparencia'
import { useAtalhos } from '../../util/usarAtalhos'
import { useSalvamento } from './contextoDoSalvamento'
import estilo from './ControleDePv.module.css'
import { faixaDoPv } from './faixaDoPv'

type Props = {
  id: number
  pv: Estado['pv']
  /** Troca o estado mostrado pelo que a API devolveu. */
  trocarEstado: (novo: Estado) => void
  /** Avisos de regra que o jogador precisa ver (ex.: perdeu a concentração). */
  anunciar: (texto: string) => void
  /** O dano pode encerrar uma magia: aí a lista de magias precisa ser lida de novo. */
  aoPerderConcentracao: () => void
}

/**
 * Os PV na mão do jogador: -5 -1 +1 +5 a um clique, e clicar no número abre a edição.
 * Diminuir é dano (passa pelas regras: temporários primeiro, concentração, testes contra a morte);
 * aumentar é cura. Tudo salva na hora.
 */
export function ControleDePv({ id, pv, trocarEstado, anunciar, aoPerderConcentracao }: Props) {
  const { salvar } = useSalvamento()
  const bandeja = useBandeja()
  const morto = pv.morto

  /** `nota` é um aviso extra para mostrar junto com o da concentração. */
  async function danificar(quanto: number, nota?: string) {
    const resultado = await salvar(() => api.dano(id, quanto, false))
    if (!resultado) return
    trocarEstado(resultado.estado)
    const avisos = nota ? [nota] : []
    if (resultado.salvaguardaDeConcentracao) bandeja.registrar(resultado.salvaguardaDeConcentracao)
    if (resultado.concentracaoEncerrada) {
      avisos.push(`Perdeu a concentração em ${resultado.concentracaoEncerrada.nome}.`)
      aoPerderConcentracao()
    } else if (resultado.salvaguardaDeConcentracao) {
      avisos.push(`Manteve a concentração (tirou ${resultado.salvaguardaDeConcentracao.total}).`)
    }
    if (avisos.length) anunciar(avisos.join(' '))
  }

  async function curar(quanto: number) {
    const novo = await salvar(() => api.cura(id, quanto))
    if (novo) trocarEstado(novo)
  }

  /** Baixar o número é dano: pela regra, os PV temporários absorvem primeiro, e o jogador fica sabendo. */
  async function mudarPvPara(alvo: number) {
    if (alvo > pv.atual) return curar(alvo - pv.atual)
    if (alvo === pv.atual) return
    const absorvido = Math.min(pv.temporarios, pv.atual - alvo)
    await danificar(pv.atual - alvo, absorvido > 0 ? `Os PV temporários absorveram ${absorvido} do dano.` : undefined)
  }

  async function mudarTemporariosPara(alvo: number) {
    const novo =
      alvo > pv.temporarios
        ? await salvar(() => api.pvTemporarios(id, alvo))
        : alvo < pv.temporarios
          ? await salvar(() => api.perderTemporarios(id, pv.temporarios - alvo))
          : undefined
    if (novo) trocarEstado(novo)
  }

  const podeCurar = !morto && pv.atual < pv.maximo
  const { atalhos } = useAparencia()
  const tecla = (qual: string) => (atalhos ? `Tecla ${qual}` : undefined)
  useAtalhos({
    ...(!morto && { '-': () => void danificar(1), '[': () => void danificar(5) }),
    // O "=" é a tecla do "+" sem o Shift
    ...(podeCurar && { '+': () => void curar(1), '=': () => void curar(1), ']': () => void curar(5) }),
  })

  const faixa = morto ? 'critico' : faixaDoPv(pv.atual, pv.maximo)
  const largura = (n: number) => `${pv.maximo > 0 ? Math.min(100, (Math.max(0, n) / pv.maximo) * 100) : 0}%`

  return (
    <div className={estilo.controle} data-faixa={faixa}>
      <div className={estilo.topo}>
        <span className={estilo.rotulo} id={`rotulo-pv-${id}`}>
          <span className={estilo.longo}>Pontos de vida</span>
          <span className={estilo.curto}>PV</span>
        </span>
        <NumeroEditavel
          valor={pv.atual}
          maximo={pv.maximo}
          rotulo="Pontos de vida atuais"
          desligado={morto}
          aoMudar={(n) => void mudarPvPara(n)}
          className={estilo.numero}
        />
        <span className={estilo.maximo}>/ {pv.maximo}</span>
      </div>

      <div className={estilo.barra} aria-hidden="true">
        <span className={estilo.preenchido} style={{ width: largura(pv.atual) }} />
      </div>

      <div className={estilo.botoes} role="group" aria-label="Mudar os pontos de vida">
        {[5, 1].map((n) => (
          <button key={`-${n}`} type="button" className={estilo.menos} disabled={morto} title={tecla(n === 5 ? '[' : '-')} onClick={() => void danificar(n)}>
            <span aria-hidden="true">−{n}</span>
            <span className="so-leitor">Sofrer {n} de dano</span>
          </button>
        ))}
        {[1, 5].map((n) => (
          <button
            key={`+${n}`}
            type="button"
            className={estilo.mais}
            disabled={!podeCurar}
            title={tecla(n === 5 ? ']' : '+')}
            onClick={() => void curar(n)}
          >
            <span aria-hidden="true">+{n}</span>
            <span className="so-leitor">Curar {n}</span>
          </button>
        ))}
      </div>

      <div className={estilo.temporarios} data-tem={pv.temporarios > 0 || undefined}>
        <span className={estilo.rotulo}>
          <span className={estilo.longo}>Temporários</span>
          <span className={estilo.curto}>Temp.</span>
        </span>
        <NumeroEditavel
          valor={pv.temporarios}
          rotulo="PV temporários"
          desligado={morto}
          aoMudar={(n) => void mudarTemporariosPara(n)}
          className={estilo.numeroTemporario}
        />
        <span className={estilo.barraTemporaria} aria-hidden="true">
          <span style={{ width: largura(pv.temporarios) }} />
        </span>
      </div>
    </div>
  )
}

/** Um número que vira campo quando clicado. Enter ou sair do campo confirma; Esc desiste. */
function NumeroEditavel(props: {
  valor: number
  maximo?: number
  rotulo: string
  desligado?: boolean
  aoMudar: (novo: number) => void
  className?: string
}) {
  const [editando, setEditando] = useState(false)
  const [texto, setTexto] = useState('')

  function confirmar() {
    setEditando(false)
    const n = Number(texto)
    if (texto.trim() === '' || !Number.isInteger(n) || n < 0) return
    const alvo = props.maximo === undefined ? n : Math.min(n, props.maximo)
    if (alvo !== props.valor) props.aoMudar(alvo)
  }

  if (editando) {
    return (
      <input
        className={`${props.className ?? ''} ${estilo.campo}`}
        type="number"
        inputMode="numeric"
        min={0}
        max={props.maximo}
        aria-label={props.rotulo}
        autoFocus
        value={texto}
        onChange={(e) => setTexto(e.target.value)}
        onFocus={(e) => e.target.select()}
        onBlur={confirmar}
        onKeyDown={(e) => {
          if (e.key === 'Enter') e.currentTarget.blur()
          if (e.key === 'Escape') setEditando(false)
        }}
      />
    )
  }
  return (
    <button
      type="button"
      className={`${props.className ?? ''} ${estilo.editavel}`}
      disabled={props.desligado}
      aria-label={`${props.valor} ${props.rotulo.toLowerCase()}. Clique para editar`}
      onClick={() => {
        setTexto(String(props.valor))
        setEditando(true)
      }}
    >
      {props.valor}
    </button>
  )
}
