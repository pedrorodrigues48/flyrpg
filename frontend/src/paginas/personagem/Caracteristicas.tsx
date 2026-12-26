import { useState } from 'react'
import { caracteristicas as api } from '../../api/fly'
import type { Caracteristica, CaracteristicasDaClasse } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { TextoRico } from '../../componentes/TextoRico'
import { plural } from '../../util/formato'
import { Contador } from './Contador'
import { useDoPersonagem } from './contexto'
import { EscolherOpcoes } from './EscolherOpcoes'
import { EscolherSubclasse } from './EscolherSubclasse'
import estilo from './Caracteristicas.module.css'
import secoes from './Secoes.module.css'
import { useMudarCaracteristicas } from './usarCaracteristicas'

/** O que a classe e a subclasse dão: o texto, os usos e o que há para escolher. */
export function Caracteristicas() {
  const { caracteristicas } = useDoPersonagem()
  const { dados, erro } = caracteristicas
  if (!dados) return erro ? <Erro erro={erro} /> : <Carregando />
  return (
    <div className={secoes.secao}>
      {dados.classes.map((c) => (
        <DaClasse key={c.classe.codigo} de={c} />
      ))}
      <SemClasse titulo="Raça e antecedente" lista={dados.daOrigem} />
      <SemClasse titulo="Talentos" lista={dados.talentos} />
    </div>
  )
}

const DE_ONDE: Record<string, string> = { raca: 'raça', antecedente: 'antecedente', talento: 'talento' }

function SemClasse({ titulo, lista }: { titulo: string; lista: Caracteristica[] }) {
  const { ocupado, erro, agir } = useMudarCaracteristicas()
  if (lista.length === 0) return null
  return (
    <section className={`ds-folha ${estilo.folha}`} aria-label={titulo}>
      <h2 className="ds-titulo">{titulo}</h2>
      <Erro erro={erro} />
      <ul className={estilo.lista}>
        {lista.map((t) => (
          <li key={t.chave}>
            <Uma caracteristica={t} rotulo={DE_ONDE[t.chave.split('/')[0]!]} ocupado={ocupado} agir={agir} />
          </li>
        ))}
      </ul>
    </section>
  )
}

function DaClasse({ de }: { de: CaracteristicasDaClasse }) {
  const { id } = useDoPersonagem()
  const { ocupado, erro, mudar, agir } = useMudarCaracteristicas()
  const [escolhendo, setEscolhendo] = useState(false)
  const titulo = `classe-${de.classe.codigo}`

  return (
    <section className={`ds-folha ${estilo.folha}`} aria-labelledby={titulo}>
      <div className={secoes.titulo}>
        <h2 id={titulo} className="ds-titulo">
          {de.classe.nome} {de.nivel}
        </h2>
      </div>
      <Erro erro={erro} />

      {escolhendo ? (
        <EscolherSubclasse
          de={de}
          ocupado={ocupado}
          escolher={(codigo) => void mudar(() => api.escolherSubclasse(id, codigo)).then((feito) => feito && setEscolhendo(false))}
          fechar={() => setEscolhendo(false)}
        />
      ) : (
        <div className={estilo.subclasse}>
          <div>
            <span className="ds-rotulo">{de.nomeDaSubclasse}</span>
            <p className={estilo.nomeDaSubclasse}>
              {de.subclasse?.nome ?? (de.escolherSubclasse ? 'Ainda não escolheu' : `Escolhe no ${de.subclasseNoNivel}º nível`)}
            </p>
          </div>
          {de.escolherSubclasse && (
            <button
              type="button"
              className={`ds-botao ds-botao--pequeno ${de.subclasse ? 'ds-botao--contorno' : ''}`}
              onClick={() => setEscolhendo(true)}
            >
              {de.subclasse ? 'Trocar' : 'Escolher'}
            </button>
          )}
          {de.subclasse?.descricao && (
            <details className={estilo.sobre}>
              <summary>Sobre {de.subclasse.nome}</summary>
              <TextoRico texto={de.subclasse.descricao} />
            </details>
          )}
        </div>
      )}

      <ul className={estilo.lista}>
        {de.caracteristicas.map((c) => (
          <li key={c.chave}>
            <Uma caracteristica={c} ocupado={ocupado} agir={agir} />
          </li>
        ))}
      </ul>
    </section>
  )
}

type PropsDeUma = { caracteristica: Caracteristica; rotulo?: string; ocupado: boolean; agir: Parameters<typeof Contador>[0]['agir'] }

function Uma({ caracteristica: c, rotulo, ocupado, agir }: PropsDeUma) {
  const [escolhendo, setEscolhendo] = useState(false)
  const { escolha } = c
  return (
    <>
      <details className={estilo.uma}>
        <summary>
          <span className={estilo.nome}>{c.nome}</span>{' '}
          <span className="ds-rotulo">
            {rotulo ?? `${c.nivel}º nível${c.daSubclasse ? ' · subclasse' : ''}`}
          </span>
        </summary>
        <TextoRico texto={c.descricao} />
      </details>
      {escolha && escolha.quantas > 0 && (
        <div className={estilo.escolha}>
          {escolha.escolhidas.map((e) =>
            e.descricao ? (
              <details key={e.codigo} className={estilo.escolhida}>
                <summary>{e.nome}</summary>
                <TextoRico texto={e.descricao} />
              </details>
            ) : (
              <span key={e.codigo} className={estilo.escolhida}>
                {e.nome}
              </span>
            ),
          )}
          {!escolhendo && (
            <button
              type="button"
              className={`ds-botao ds-botao--pequeno ${escolha.faltam > 0 ? '' : 'ds-botao--contorno'}`}
              aria-label={`${escolha.faltam > 0 ? 'Escolher' : 'Mudar'} ${c.nome}`}
              onClick={() => setEscolhendo(true)}
            >
              {escolha.faltam > 0 ? `Escolher (${plural(escolha.faltam, 'falta', 'faltam')})` : 'Mudar'}
            </button>
          )}
        </div>
      )}
      {escolhendo && <EscolherOpcoes chave={c.chave} fechar={() => setEscolhendo(false)} />}
      {c.contadores.map((u) => (
        <Contador key={u.chave} contador={u} ocupado={ocupado} agir={agir} />
      ))}
    </>
  )
}
