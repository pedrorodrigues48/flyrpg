import { mesaDoOp, type AgenteNoEscudo } from '../../../api/mesaDoOp'
import { Carregando } from '../../../componentes/Carregando'
import { NOME_DO_TIPO } from '../../../componentes/conteudo/tipos'
import { Erro } from '../../../componentes/Erro'
import { Link } from '../../../sistemas/navegacao'
import { useCarregar, useRepetir } from '../../../util/usarDados'
import estilo from '../../campanha/EscudoDoMestre.module.css'
import { testeEscrito } from '../nomes'
import proprio from './EscudoDoOp.module.css'

/** A ficha muda sozinha durante a sessão: o escudo busca de novo de tempos em tempos. */
const SEGUNDOS_ENTRE_BUSCAS = 5

/** O que importa de cada agente, tudo à vista. Só busca enquanto está aberto. */
export function EscudoDoOp({ campanhaId }: { campanhaId: number }) {
  const escudo = useCarregar(() => mesaDoOp.escudo(campanhaId), `escudo-do-op-${campanhaId}`)
  useRepetir(escudo.recarregar, SEGUNDOS_ENTRE_BUSCAS)
  const grupo = escudo.dados

  return (
    <section className={`ds-folha ${estilo.escudo}`} aria-labelledby="escudo">
      <h2 id="escudo" className="ds-titulo">
        Escudo do Mestre
      </h2>
      <Erro erro={escudo.erro ?? null} />
      {!grupo && !escudo.erro && <Carregando />}
      {grupo?.length === 0 && <p>Nenhum jogador escolheu agente ainda. Quando escolherem, o grupo aparece aqui.</p>}
      {grupo && grupo.length > 0 && (
        <ul className={proprio.grupo}>
          {grupo.map((l) => (
            <Linha key={l.membroId} campanhaId={campanhaId} linha={l} />
          ))}
        </ul>
      )}
    </section>
  )
}

function Linha({ campanhaId, linha: l }: { campanhaId: number; linha: AgenteNoEscudo }) {
  const testes = [['Iniciativa', l.iniciativa], ['Percepção', l.percepcao], ['Vontade', l.vontade]] as const
  return (
    <li>
      <div>
        <Link to={`/campanhas/${campanhaId}/membros/${l.membroId}`} className={estilo.nome}>
          {l.nome}
        </Link>
        <span className="ds-rotulo">
          {l.classe}, NEX {l.nex}%, {l.patente.toLowerCase()}, {l.jogador}
        </span>
      </div>
      <dl className={proprio.numeros}>
        <Numero nome="PV" faixa={l.faixa} valor={l.pv} maximo={l.pvMaximo} nota={l.pvTemporarios > 0 && `+${l.pvTemporarios} temporários`} />
        <Numero nome="Sanidade" valor={l.sanidade} maximo={l.sanidadeMaxima} />
        <Numero nome="Esforço" valor={l.pe} maximo={l.peMaximo} nota={`até ${l.limiteDePe} por turno`} />
        <Numero nome="Defesa" valor={l.defesa} nota={[l.esquiva !== null && `esquiva ${l.esquiva}`, l.bloqueio !== null && `bloqueio ${l.bloqueio}`].filter(Boolean).join(', ')} />
        {testes.map(([nome, teste]) => (
          <Numero key={nome} nome={nome} valor={testeEscrito(teste)} nota={teste.ficaOMenor && 'fica o menor'} />
        ))}
      </dl>
      {l.condicoes.length > 0 && (
        <ul className={estilo.condicoes} aria-label={`Condições de ${l.nome}`}>
          {l.condicoes.map((c) => (
            <li key={c} className="ds-etiqueta">
              {c}
            </li>
          ))}
        </ul>
      )}
      {l.nexLiberadoAte && <p className={proprio.aviso}>Pode subir até {l.nexLiberadoAte}% na ficha</p>}
      {l.semAprovacao.length > 0 && (
        <p className={proprio.aviso}>
          Não aprovado: {l.semAprovacao.map((c) => `${c.nome} (${NOME_DO_TIPO[c.tipo].toLowerCase()}${c.pendente ? ', pediu' : ''})`).join(', ')}
        </p>
      )}
    </li>
  )
}

type PropsDoNumero = { nome: string; valor: number | string; maximo?: number; nota?: string | false; faixa?: AgenteNoEscudo['faixa'] }

function Numero({ nome, valor, maximo, nota, faixa }: PropsDoNumero) {
  return (
    <div>
      <dt>{nome}</dt>
      <dd data-faixa={faixa} className={estilo.pv}>
        <span className="ds-numero">{valor}</span>
        {maximo !== undefined && ` / ${maximo}`}
      </dd>
      {nota && <dd>{nota}</dd>}
    </div>
  )
}
