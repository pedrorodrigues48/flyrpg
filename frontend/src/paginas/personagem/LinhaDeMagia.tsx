import { useState } from 'react'
import type { MagiaConhecida, MagiaRolada, Magias } from '../../api/tipos'
import { DetalheDaMagia } from '../../componentes/conteudo/DetalheDaMagia'
import { circuloEscrito, O_QUE_ROLA, rolagemEscrita, salvaguardaEscrita } from '../../componentes/conteudo/magias'
import { infoDoAtributo, sinal, TIPOS_DE_DANO } from '../../util/formato'
import estilo from './Magias.module.css'

type Props = {
  magia: MagiaConhecida
  daFicha: Magias
  ocupado: boolean
  conjurar: (magia: MagiaConhecida, circulo: number, ritual: boolean, dePacto?: boolean) => Promise<void>
  rolar: (magia: MagiaConhecida, circulo: number) => Promise<void>
  /** O último resultado, se foi desta magia. */
  rolada: MagiaRolada | null
}

/** Uma magia da ficha: o que rola em cada círculo, conjurar, rolar de novo e o texto inteiro ao abrir. */
export function LinhaDeMagia({ magia, daFicha, ocupado, conjurar, rolar, rolada }: Props) {
  const [aberta, setAberta] = useState(false)
  const [escolhido, setEscolhido] = useState<string | null>(null)
  const truque = magia.circulo === 0
  const deSempre = daFicha.sempre.some((m) => m.codigo === magia.codigo)
  const deGraca = !truque && daFicha.semEspaco.includes(magia.codigo)
  // Só vem da característica (Arcano Místico): não dá para gastar espaço nela
  const soDeGraca = deGraca && deSempre
  // Quem é bruxo e tem outra classe que conjura escolhe entre os dois tipos de espaço
  const todos = [
    ...daFicha.espacos.map((e) => ({ ...e, dePacto: false })),
    ...(daFicha.pacto ? [{ ...daFicha.pacto, dePacto: true }] : []),
  ].map((e) => ({ ...e, chave: `${e.circulo}${e.dePacto ? 'p' : ''}` }))
  const espacos = truque || soDeGraca ? [] : todos.filter((e) => e.circulo >= magia.circulo)
  // Sem escolha, o menor espaço que ainda tem. Depois de conjurar fica no círculo usado, para rolar de novo nele.
  const espaco = espacos.find((e) => e.chave === escolhido) ?? espacos.find((e) => e.disponiveis > 0) ?? espacos[0]
  const circulo = espaco?.circulo ?? magia.circulo
  const semEspaco = !truque && !espaco?.disponiveis
  const forma = magia.formas.find((f) => f.circulo === circulo) ?? magia.formas[0]
  const dura = magia.rolaDepois || (magia.duracao !== null && magia.duracao !== 'Instantânea')

  const contas = [
    magia.ataque && `Ataque ${sinal(daFicha.bonusDeAtaque)}`,
    magia.salvaguarda && `CD ${daFicha.cd} de ${salvaguardaEscrita(magia.salvaguarda)}`,
    forma && forma.rolagens.length > 0 && forma.rolagens.map(rolagemEscrita).join(' + ') + (forma.vezes > 1 ? `, ${forma.vezes} vezes` : ''),
  ].filter(Boolean)

  return (
    <li className={estilo.magia}>
      <button type="button" className={estilo.abrir} aria-expanded={aberta} onClick={() => setAberta(!aberta)}>
        <span className={estilo.nome}>{magia.nome}</span>
        <span className="ds-rotulo">
          {[circuloEscrito(magia.circulo), magia.concentracao && 'concentração', magia.ritual && 'ritual', deSempre && 'da classe'].filter(Boolean).join(', ')}
        </span>
        {contas.length > 0 && <span className={estilo.dados}>{contas.join(' · ')}</span>}
      </button>
      <span className={estilo.acoes}>
        {espacos.length > 1 && (
          <select aria-label={`Círculo para ${magia.nome}`} value={espaco?.chave} onChange={(e) => setEscolhido(e.target.value)}>
            {espacos.map((e) => (
              <option key={e.chave} value={e.chave}>
                {e.circulo}º{e.dePacto ? ' de pacto' : ''}{e.disponiveis === 0 ? ' (sem espaço)' : ''}
              </option>
            ))}
          </select>
        )}
        {deGraca && (
          <button
            type="button"
            className="ds-botao ds-botao--pequeno"
            aria-label={`Conjurar ${magia.nome} sem gastar espaço`}
            disabled={ocupado}
            onClick={() => void conjurar(magia, 0, false)}
          >
            Sem espaço
          </button>
        )}
        {!soDeGraca && (
          <button
            type="button"
            className="ds-botao ds-botao--pequeno"
            aria-label={`Conjurar ${magia.nome}`}
            disabled={ocupado || semEspaco}
            title={semEspaco ? 'Sem espaço disponível' : undefined}
            onClick={() => {
              if (espaco) setEscolhido(espaco.chave)
              void conjurar(magia, circulo, false, espaco?.dePacto)
            }}
          >
            Conjurar
          </button>
        )}
        {magia.ritual && (
          <button
            type="button"
            className="ds-botao ds-botao--contorno ds-botao--pequeno"
            aria-label={`Conjurar ${magia.nome} como ritual`}
            disabled={ocupado}
            onClick={() => void conjurar(magia, magia.circulo, true)}
          >
            Ritual
          </button>
        )}
        {forma && dura && (
          <button
            type="button"
            className="ds-botao ds-botao--contorno ds-botao--pequeno"
            aria-label={`Rolar ${magia.nome} de novo, sem gastar espaço`}
            disabled={ocupado}
            onClick={() => void rolar(magia, circulo)}
          >
            Só rolar
          </button>
        )}
      </span>
      <div role="status" className={estilo.inteira}>
        {rolada && <Resultado de={rolada} />}
      </div>
      {aberta && (
        <div className={estilo.inteira}>
          <DetalheDaMagia magia={magia} />
        </div>
      )}
    </li>
  )
}

function Resultado({ de: r }: { de: MagiaRolada }) {
  return (
    <div className={estilo.resultado}>
      {r.salvaguarda && (
        <p>
          O alvo rola {infoDoAtributo(r.salvaguarda.atributo).nome} contra CD <b>{r.cd}</b>
        </p>
      )}
      {r.golpes.map((golpe, i) => (
        <p key={i}>
          {r.golpes.length > 1 && `${i + 1}. `}
          {golpe.critico && <strong>Crítico! </strong>}
          {golpe.ataque && (
            <>
              Ataque <b>{golpe.ataque.total}</b>
              {golpe.ataque.umNatural && ' · 1 natural, errou'}
            </>
          )}
          {golpe.valores.map((v, j) => (
            <span key={j}>
              {(golpe.ataque || j > 0) && ' · '}
              {O_QUE_ROLA[v.oQue]} <b>{v.total}</b>
              {v.tipo && ` ${TIPOS_DE_DANO[v.tipo].toLowerCase()}`}
              {v.metade !== null && ` (${v.metade} se passar)`}
            </span>
          ))}
        </p>
      ))}
    </div>
  )
}
