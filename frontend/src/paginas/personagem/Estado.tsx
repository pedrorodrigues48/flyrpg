import { useState } from 'react'
import { compendio, estado as api } from '../../api/fly'
import type { Condicao, Estado as EstadoDoPersonagem, Modo } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { useBandeja } from '../../dados/contexto'
import { plural } from '../../util/formato'
import { useAcao, useCarregar } from '../../util/usarDados'
import { useDoPersonagem } from './contexto'
import estilo from './Estado.module.css'
import secoes from './Secoes.module.css'

/** Efeitos da exaustão no SRD 5.1; cada nível soma os anteriores. */
const EXAUSTAO = [
  'Sem exaustão',
  'Desvantagem em testes de atributo',
  'Deslocamento reduzido à metade',
  'Desvantagem em ataques e salvaguardas',
  'PV máximo reduzido à metade',
  'Deslocamento reduzido a zero',
  'Morte',
]

const NOME_DO_MODO: Record<Modo, string> = { NORMAL: 'normal', VANTAGEM: 'vantagem', DESVANTAGEM: 'desvantagem' }

export function Estado() {
  const { id, estado, trocarEstado, recarregarFicha } = useDoPersonagem()
  const bandeja = useBandeja()
  const acao = useAcao()
  const condicoes = useCarregar(compendio.condicoes, 'condicoes')
  const [valor, setValor] = useState('')
  const [critico, setCritico] = useState(false)
  const [novaCondicao, setNovaCondicao] = useState<Condicao | ''>('')
  const [dadosNoDescanso, setDadosNoDescanso] = useState(1)
  const [recado, setRecado] = useState<string | null>(null)

  if (!estado) return <Carregando />
  const { pv } = estado
  const numero = Number(valor)
  const valorValido = valor !== '' && Number.isInteger(numero) && numero >= 0

  async function aplicar(fazer: () => Promise<EstadoDoPersonagem>, mensagem?: (novo: EstadoDoPersonagem) => string) {
    setRecado(null)
    const novo = await acao.executar(fazer)
    if (novo) {
      trocarEstado(novo)
      if (mensagem) setRecado(mensagem(novo))
    }
  }

  async function sofrerDano() {
    setRecado(null)
    const resultado = await acao.executar(() => api.dano(id, numero, critico))
    if (!resultado) return
    trocarEstado(resultado.estado)
    const partes = [`Sofreu ${numero} de dano.`]
    if (resultado.salvaguardaDeConcentracao) {
      bandeja.registrar(resultado.salvaguardaDeConcentracao)
      partes.push(`${resultado.salvaguardaDeConcentracao.descricao}: tirou ${resultado.salvaguardaDeConcentracao.total}.`)
    }
    if (resultado.concentracaoEncerrada) partes.push(`Perdeu a concentração em ${resultado.concentracaoEncerrada.nome}.`)
    else if (resultado.salvaguardaDeConcentracao) partes.push('Manteve a concentração.')
    setRecado(partes.join(' '))
    setValor('')
    setCritico(false)
  }

  async function testeContraMorte() {
    setRecado(null)
    const resultado = await acao.executar(() => api.testeContraMorte(id))
    if (!resultado) return
    trocarEstado(resultado.estado)
    bandeja.registrar(resultado.rolagem)
    setRecado(`Teste contra a morte: tirou ${resultado.rolagem.total}.`)
  }

  async function descansoCurto() {
    setRecado(null)
    const resultado = await acao.executar(() => api.descansoCurto(id, dadosNoDescanso))
    if (!resultado) return
    trocarEstado(resultado.estado)
    setRecado(
      resultado.rolagens.length
        ? `Descanso curto: rolou ${resultado.rolagens.join(', ')} e recuperou ${resultado.pvRecuperados} PV.`
        : 'Descanso curto feito, sem gastar dados de vida.',
    )
  }

  const efeitos = [
    estado.modos.ataques !== 'NORMAL' && `Seus ataques: ${NOME_DO_MODO[estado.modos.ataques]}.`,
    estado.modos.testes !== 'NORMAL' && `Seus testes de atributo: ${NOME_DO_MODO[estado.modos.testes]}.`,
    estado.modos.ataquesContraDePerto !== 'NORMAL' &&
      `Ataques contra você de perto: ${NOME_DO_MODO[estado.modos.ataquesContraDePerto]}.`,
    estado.modos.ataquesContraDeLonge !== 'NORMAL' &&
      `Ataques contra você de longe: ${NOME_DO_MODO[estado.modos.ataquesContraDeLonge]}.`,
    estado.modos.acertoDePertoViraCritico && 'Acerto de perto em você vira crítico.',
    estado.incapacitado && 'Incapacitado: não pode agir nem reagir.',
  ].filter(Boolean) as string[]

  const ativas = new Set(estado.condicoes.map((c) => c.codigo))

  return (
    <div className={secoes.secao}>
      <Erro erro={acao.erro} />
      {recado && (
        <p className={secoes.resultado} role="status">
          {recado}
        </p>
      )}

      <div className={secoes.grade2}>
        <section className={`folha ${secoes.secao}`} aria-labelledby="titulo-pv">
          <h2 id="titulo-pv">Pontos de vida</h2>
          <p className={estilo.pv}>
            <span className="numero">{pv.atual}</span>
            <span className="discreto"> de {pv.maximo}</span>
            {pv.temporarios > 0 && <span className={estilo.temporarios}> e {pv.temporarios} temporários</span>}
          </p>
          <BarraDePv atual={pv.atual} maximo={pv.maximo} temporarios={pv.temporarios} />

          {pv.morto ? (
            <p className="alerta">{'Morto. Só magia de ressurreição traz de volta.'}</p>
          ) : (
            <form className={secoes.secao} onSubmit={(e) => e.preventDefault()}>
              <div className={secoes.linhaDeFormulario}>
                <label className={`campo ${secoes.estreito}`}>
                  <span>Quanto</span>
                  <input type="number" min={0} inputMode="numeric" value={valor} onChange={(e) => setValor(e.target.value)} />
                </label>
                {pv.caido && (
                  <label className={estilo.critico}>
                    <input type="checkbox" checked={critico} onChange={(e) => setCritico(e.target.checked)} /> Foi crítico
                  </label>
                )}
              </div>
              <div className={estilo.botoesDePv}>
                <button type="button" className="botao botao-perigo" disabled={!valorValido || acao.ocupado} onClick={() => void sofrerDano()}>
                  Sofrer dano
                </button>
                <button
                  type="button"
                  className="botao"
                  disabled={!valorValido || acao.ocupado}
                  onClick={() => void aplicar(() => api.cura(id, numero), (n) => `Curou. Agora com ${n.pv.atual} PV.`).then(() => setValor(''))}
                >
                  Curar
                </button>
                <button
                  type="button"
                  className="botao botao-contorno"
                  disabled={!valorValido || acao.ocupado}
                  onClick={() => void aplicar(() => api.pvTemporarios(id, numero), (n) => `Agora com ${n.pv.temporarios} PV temporários.`).then(() => setValor(''))}
                >
                  Ganhar temporários
                </button>
              </div>
            </form>
          )}

          {pv.caido && !pv.morto && (
            <div className={estilo.morte}>
              <h3>Testes contra a morte</h3>
              <p>
                <Marcas quantas={pv.sucessosContraMorte} rotulo="Sucessos" /> <Marcas quantas={pv.falhasContraMorte} rotulo="Falhas" falha />
              </p>
              {pv.estavel ? (
                <p>Estável: não precisa mais rolar. Volta a si com 1 PV depois de 1d4 horas, ou com cura.</p>
              ) : (
                <div className={secoes.acoes} style={{ justifyContent: 'flex-start' }}>
                  <button type="button" className="botao" disabled={acao.ocupado} onClick={() => void testeContraMorte()}>
                    Fazer teste contra a morte
                  </button>
                  <button type="button" className="botao botao-contorno" disabled={acao.ocupado} onClick={() => void aplicar(() => api.estabilizar(id), () => 'Estabilizado.')}>
                    Estabilizar
                  </button>
                </div>
              )}
            </div>
          )}
        </section>

        <section className={`folha ${secoes.secao}`} aria-labelledby="titulo-condicoes">
          <h2 id="titulo-condicoes">Condições</h2>
          {estado.condicoes.length === 0 ? (
            <p className="discreto">Nenhuma condição agora.</p>
          ) : (
            <ul className={estilo.condicoes}>
              {estado.condicoes.map((c) => (
                <li key={c.codigo}>
                  <span>{c.nome}</span>
                  <button
                    type="button"
                    className="botao-texto"
                    disabled={acao.ocupado}
                    onClick={() => void aplicar(() => api.removerCondicao(id, c.codigo))}
                  >
                    Tirar
                  </button>
                </li>
              ))}
            </ul>
          )}
          <div className={secoes.linhaDeFormulario}>
            <label className="campo">
              <span>Adicionar condição</span>
              <select value={novaCondicao} onChange={(e) => setNovaCondicao(e.target.value as Condicao)}>
                <option value="">Escolha</option>
                {condicoes.dados
                  ?.filter((c) => !ativas.has(c.codigo as Condicao))
                  .map((c) => (
                    <option key={c.codigo} value={c.codigo}>
                      {c.nome}
                    </option>
                  ))}
              </select>
            </label>
            <button
              type="button"
              className="botao botao-contorno"
              disabled={!novaCondicao || acao.ocupado}
              onClick={() => {
                if (!novaCondicao) return
                void aplicar(() => api.adicionarCondicao(id, novaCondicao)).then(() => setNovaCondicao(''))
              }}
            >
              Adicionar
            </button>
          </div>
          {efeitos.length > 0 && (
            <ul className={estilo.efeitos}>
              {efeitos.map((e) => (
                <li key={e}>{e}</li>
              ))}
            </ul>
          )}

          <label className="campo">
            <span>Exaustão</span>
            <select
              value={estado.exaustao}
              disabled={acao.ocupado}
              onChange={(e) =>
                void aplicar(
                  () => api.exaustao(id, Number(e.target.value)),
                  (n) => (n.exaustao === 0 ? 'Sem exaustão.' : `Exaustão ${n.exaustao}: ${EXAUSTAO[n.exaustao]}.`),
                ).then(recarregarFicha)
              }
            >
              {EXAUSTAO.map((efeito, nivel) => (
                <option key={nivel} value={nivel}>
                  {nivel === 0 ? efeito : `${nivel}: ${efeito}`}
                </option>
              ))}
            </select>
          </label>
        </section>
      </div>

      <section className={`folha ${secoes.secao}`} aria-labelledby="titulo-descanso">
        <h2 id="titulo-descanso">Descanso</h2>
        <div className={secoes.grade2}>
          <div className={secoes.secao}>
            <h3>Curto (1 hora)</h3>
            <p>
              {plural(estado.dadosDeVida.disponiveis, 'dado de vida disponível', 'dados de vida disponíveis')} de{' '}
              {estado.dadosDeVida.total} (d{estado.dadosDeVida.faces}). Cada um cura o que rolar mais a Constituição. Os espaços de pacto do bruxo também voltam.
            </p>
            <div className={secoes.linhaDeFormulario}>
              <label className={`campo ${secoes.estreito}`}>
                <span>Gastar</span>
                <input
                  type="number"
                  min={0}
                  max={estado.dadosDeVida.disponiveis}
                  value={dadosNoDescanso}
                  onChange={(e) => setDadosNoDescanso(Math.max(0, Number(e.target.value)))}
                />
              </label>
              <button type="button" className="botao botao-contorno" disabled={acao.ocupado || pv.morto} onClick={() => void descansoCurto()}>
                Fazer descanso curto
              </button>
            </div>
          </div>
          <div className={secoes.secao}>
            <h3>Longo (8 horas)</h3>
            <p>Recupera todos os PV, metade dos dados de vida, os espaços de magia e um nível de exaustão.</p>
            {pv.atual < 1 && <p className="discreto">Precisa estar com pelo menos 1 PV para aproveitar.</p>}
            <div>
              <button
                type="button"
                className="botao botao-contorno"
                disabled={acao.ocupado || pv.atual < 1}
                onClick={() => void aplicar(() => api.descansoLongo(id), () => 'Descanso longo feito.').then(recarregarFicha)}
              >
                Fazer descanso longo
              </button>
            </div>
          </div>
        </div>
      </section>
    </div>
  )
}

function BarraDePv({ atual, maximo, temporarios }: { atual: number; maximo: number; temporarios: number }) {
  const total = Math.max(maximo, 1)
  return (
    <div className={estilo.barra} aria-hidden="true">
      <span className={estilo.barraAtual} style={{ width: `${Math.min(100, (atual / total) * 100)}%` }} />
      {temporarios > 0 && <span className={estilo.barraTemporaria} style={{ width: `${Math.min(100, (temporarios / total) * 100)}%` }} />}
    </div>
  )
}

function Marcas({ quantas, rotulo, falha }: { quantas: number; rotulo: string; falha?: boolean }) {
  return (
    <span className={estilo.marcas}>
      {rotulo}:{' '}
      {[0, 1, 2].map((i) => (
        <span key={i} className={estilo.bolinha} data-cheia={i < quantas || undefined} data-falha={falha || undefined} />
      ))}
      <span className="so-leitor">
        {quantas} de 3
      </span>
    </span>
  )
}
