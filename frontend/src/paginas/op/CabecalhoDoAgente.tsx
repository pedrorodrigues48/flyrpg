import { agentes, type AcaoNosRecursos, type Beira } from '../../api/op'
import { MarcaDaClasse } from '../../sistemas/op/Cracha'
import { NumeroEditavel } from '../personagem/NumeroEditavel'
import { Retrato } from '../personagem/Retrato'
import { AvisoDeSalvamento } from '../personagem/Salvamento'
import type { DoAgente } from './contexto'
import { NexDoAgente } from './NexDoAgente'
import estilo from './CabecalhoDoAgente.module.css'

/** A primeira folha: a foto com o clipe, quem é, o NEX e o que se gasta. Fica em todas as abas. */
export function CabecalhoDoAgente(props: DoAgente) {
  const { agente, mudar } = props
  const { id, escolhas, ficha } = agente
  const { pv, pvTemporarios, sanidade, pe, morte, loucura } = escolhas.recursos
  const recurso = (acao: AcaoNosRecursos, valor?: number) => void mudar(() => agentes.mudarRecursos(id, acao, valor))

  return (
    <header className={`ds-folha ${estilo.folha}`} data-caido={morte.ativa || morte.perdido || undefined}>
      <div className={estilo.foto}>
        <Clipe />
        <Retrato key={id} id={id} sistema="OP" nome={agente.nome} classe={escolhas.classe} selo={<MarcaDaClasse classe={escolhas.classe} />} />
      </div>

      <div className={estilo.quem}>
        <h1>{agente.nome}</h1>
        <p>
          {[agente.nomeDaClasse, agente.trilha, agente.origem].filter(Boolean).join(', ')}
          {escolhas.conceito && <span className={estilo.conceito}>{escolhas.conceito}</span>}
        </p>
      </div>
      <NexDoAgente {...props} />

      <div className={estilo.recursos}>
        <Recurso
          nome="Vida" chave="vida" atual={pv} maximo={ficha.maximos.pv} extra={pvTemporarios > 0 ? `+${pvTemporarios} temporários` : undefined}
          alerta={ficha.machucado ? 'machucado' : undefined} desligado={morte.perdido}
          tirar={(n) => recurso('DANO', n)} dar={(n) => recurso('CURA', n)} dizer={['Sofrer', 'de dano', 'Curar']}
        />
        <Recurso
          nome="Sanidade" chave="sanidade" atual={sanidade} maximo={ficha.maximos.sanidade} alerta={ficha.perturbado ? 'perturbado' : undefined}
          desligado={loucura.perdido}
          tirar={(n) => recurso('PERDER_SANIDADE', n)} dar={(n) => recurso('RECUPERAR_SANIDADE', n)} dizer={['Perder', 'de Sanidade', 'Recuperar']}
        />
        <Recurso
          nome="Esforço" chave="esforco" atual={pe} maximo={ficha.maximos.pe} naoPassa
          tirar={(n) => recurso('GASTAR_PE', n)} dar={(n) => recurso('RECUPERAR_PE', n)} dizer={['Gastar', 'de Esforço', 'Recuperar']}
        />
      </div>

      <NaBeira
        beira={morte} estado="Morrendo" fim="Morreu" socorro={`Alguém socorreu: Medicina, DT ${agente.dtParaEstabilizar}`}
        comecarTurno={() => recurso('COMECAR_TURNO')} socorrer={() => recurso('ESTABILIZAR')}
      />
      <NaBeira
        beira={loucura} estado="Enlouquecendo" fim="Perdeu a mente" socorro={`Alguém acalmou: Diplomacia, DT ${agente.dtParaAcalmar}`}
        comecarTurno={morte.ativa ? undefined : () => recurso('COMECAR_TURNO')} socorrer={() => recurso('ACALMAR')}
      />
      {pv === 0 && !morte.ativa && !morte.perdido && <p className={estilo.beira}>Inconsciente, mas estável.</p>}
      <AvisoDeSalvamento className={estilo.salvo} />
    </header>
  )
}

function Clipe() {
  return (
    <svg className={estilo.clipe} viewBox="0 0 20 46" fill="none" strokeWidth="2.6" strokeLinecap="round" aria-hidden="true">
      <path d="M5 16V33A5 5 0 0 0 15 33V9A5.5 5.5 0 0 0 4 9V12" />
    </svg>
  )
}

type PropsDoRecurso = {
  nome: string
  chave: 'vida' | 'sanidade' | 'esforco'
  atual: number
  maximo: number
  extra?: string
  alerta?: string
  desligado?: boolean
  /** Só dá para gastar o que tem. */
  naoPassa?: boolean
  tirar: (quanto: number) => void
  dar: (quanto: number) => void
  /** Os verbos, para o leitor de tela: "Sofrer 5 de dano", "Curar 5". */
  dizer: [string, string, string]
}

function Recurso({ nome, chave, atual, maximo, extra, alerta, desligado, naoPassa, tirar, dar, dizer }: PropsDoRecurso) {
  return (
    <div className={estilo.recurso} data-recurso={chave} data-pouco={alerta ? true : undefined}>
      <div className={estilo.linha}>
        <span className={estilo.nome}>{nome}</span>
        <span className={estilo.valores}>
          <NumeroEditavel
            valor={atual} maximo={maximo} rotulo={nome} desligado={desligado} className={estilo.atual}
            aoMudar={(novo) => (novo < atual ? tirar(atual - novo) : dar(novo - atual))}
          />
          <span className={estilo.maximo}>/{maximo}</span>
        </span>
      </div>
      <span className={estilo.barra} aria-hidden="true">
        <span style={{ width: `${maximo > 0 ? Math.min(100, (atual / maximo) * 100) : 0}%` }} />
      </span>
      <div className={estilo.botoes} role="group" aria-label={`Mudar ${nome}`}>
        {[5, 1].map((n) => (
          <button key={`-${n}`} type="button" disabled={desligado || (naoPassa && atual < n)} onClick={() => tirar(n)}>
            <span aria-hidden="true">−{n}</span>
            <span className="so-leitor">
              {dizer[0]} {n} {dizer[1]}
            </span>
          </button>
        ))}
        {[1, 5].map((n) => (
          <button key={`+${n}`} type="button" disabled={desligado || atual >= maximo} onClick={() => dar(n)}>
            <span aria-hidden="true">+{n}</span>
            <span className="so-leitor">
              {dizer[2]} {n}
            </span>
          </button>
        ))}
      </div>
      {(extra || alerta) && <p className={estilo.nota}>{[extra, alerta].filter(Boolean).join(', ')}</p>}
    </div>
  )
}

type PropsDaBeira = { beira: Beira; estado: string; fim: string; socorro: string; comecarTurno?: () => void; socorrer: () => void }

/** Três turnos começados assim, na mesma cena, e não tem volta. */
function NaBeira({ beira, estado, fim, socorro, comecarTurno, socorrer }: PropsDaBeira) {
  if (beira.perdido) return <p className={estilo.beira}>{fim}</p>
  if (!beira.ativa) return null
  return (
    <div className={estilo.beira} role="status">
      <p>
        <strong>{estado}.</strong> Turnos começados assim nesta cena: {beira.turnos} de 3.
      </p>
      <div>
        {comecarTurno && (
          <button type="button" className="ds-botao ds-botao--perigo ds-botao--pequeno" onClick={comecarTurno}>
            Começar o turno assim
          </button>
        )}
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={socorrer}>
          {socorro}
        </button>
      </div>
    </div>
  )
}
