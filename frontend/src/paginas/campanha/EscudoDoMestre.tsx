import { Link } from 'react-router'
import { campanhas } from '../../api/fly'
import type { LinhaDoEscudo } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { NOME_DO_TIPO } from '../../componentes/conteudo/tipos'
import { Erro } from '../../componentes/Erro'
import { useCarregar } from '../../util/usarDados'
import folha from './Campanha.module.css'
import estilo from './EscudoDoMestre.module.css'
import { RastreadorDeIniciativa } from './RastreadorDeIniciativa'
import { useEffect, useRef } from 'react'

/** O PV muda sozinho durante a sessão: o escudo busca de novo de tempos em tempos. */
const SEGUNDOS_ENTRE_BUSCAS = 5

/** O painel do mestre: o que importa de cada personagem numa tabela só. */
export function EscudoDoMestre({ campanhaId }: { campanhaId: number }) {
  const escudo = useCarregar(() => campanhas.escudo(campanhaId), `escudo-${campanhaId}`)

  const recarregar = useRef(escudo.recarregar)
  useEffect(() => {
    const relogio = setInterval(() => recarregar.current(), SEGUNDOS_ENTRE_BUSCAS * 1000)
    return () => clearInterval(relogio)
  }, [])

  return (
    <section className={`ds-folha ${folha.folha}`} aria-labelledby="escudo">
      <h2 id="escudo" className="ds-titulo">
        Escudo do Mestre
      </h2>
      <Erro erro={escudo.erro ?? null} />
      {!escudo.dados && !escudo.erro && <Carregando />}
      {escudo.dados?.grupo.length === 0 && (
        <p>Nenhum jogador escolheu personagem ainda. Quando escolherem, o grupo aparece aqui.</p>
      )}
      {escudo.dados && escudo.dados.grupo.length > 0 && (
        <div className={estilo.rolagem}>
          <table className={estilo.tabela}>
            <caption className="so-leitor">Grupo: PV, CA, iniciativa, percepção passiva, CD de magia e condições</caption>
            <thead>
              <tr>
                <th scope="col">Personagem</th>
                <th scope="col">PV</th>
                <th scope="col">CA</th>
                <th scope="col">Inic.</th>
                <th scope="col" title="Percepção passiva">
                  Perc. pass.
                </th>
                <th scope="col">CD magia</th>
                <th scope="col">Condições</th>
              </tr>
            </thead>
            <tbody>
              {escudo.dados.grupo.map((l) => (
                <Linha key={l.membroId} campanhaId={campanhaId} linha={l} />
              ))}
            </tbody>
          </table>
        </div>
      )}

      <RastreadorDeIniciativa campanhaId={campanhaId} souMestre />
    </section>
  )
}

function Linha({ campanhaId, linha: l }: { campanhaId: number; linha: LinhaDoEscudo }) {
  return (
    <tr>
      <th scope="row">
        <Link to={`/campanhas/${campanhaId}/membros/${l.membroId}`} className={estilo.nome}>
          {l.nome}
        </Link>
        <span className="ds-rotulo">
          {l.classe}, nível {l.nivel} · {l.jogador}
        </span>
        {l.semAprovacao.length > 0 && (
          <span className={estilo.semAprovacao}>
            Não aprovado:{' '}
            {l.semAprovacao.map((c) => `${c.nome} (${NOME_DO_TIPO[c.tipo].toLowerCase()}${c.pendente ? ', pediu' : ''})`).join(', ')}
          </span>
        )}
      </th>
      <td data-faixa={l.faixa} className={estilo.pv}>
        <span className="ds-numero">{l.pvAtual}</span> / {l.pvMaximo}
        {l.pvTemporarios > 0 && <span className={estilo.temporarios}> +{l.pvTemporarios}</span>}
      </td>
      <td className="ds-numero">{l.classeDeArmadura}</td>
      <td className="ds-numero">{l.iniciativa >= 0 ? `+${l.iniciativa}` : `−${Math.abs(l.iniciativa)}`}</td>
      <td className="ds-numero">{l.percepcaoPassiva}</td>
      <td className="ds-numero">{l.cdDeMagia ?? '—'}</td>
      <td>
        {l.condicoes.length === 0 ? (
          <span className="ds-rotulo">Nenhuma</span>
        ) : (
          <ul className={estilo.condicoes}>
            {l.condicoes.map((c) => (
              <li key={c} className="ds-etiqueta">
                {c}
              </li>
            ))}
          </ul>
        )}
      </td>
    </tr>
  )
}
