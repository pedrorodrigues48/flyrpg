import { useState } from 'react'
import { compendio, magias as api } from '../../api/fly'
import type { MagiaConhecida, Magias as MagiasDoPersonagem } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { infoDoAtributo, plural, sinal } from '../../util/formato'
import { useAcao, useCarregar } from '../../util/usarDados'
import { useDoPersonagem } from './contexto'
import estilo from './Magias.module.css'
import secoes from './Secoes.module.css'

export function Magias() {
  const { id } = useDoPersonagem()
  const magias = useCarregar(() => api.ver(id), `magias-${id}`)
  const [editando, setEditando] = useState(false)

  if (!magias.dados) {
    if (!magias.erro) return <Carregando />
    // 422: a classe não conjura (guerreiro, ladino, bárbaro, monge)
    return magias.erro.status === 422 ? (
      <p className="folha">{magias.erro.mensagens[0]}. Nada para preparar aqui.</p>
    ) : (
      <Erro erro={magias.erro} />
    )
  }

  return editando ? (
    <EscolherMagias
      id={id}
      atual={magias.dados}
      aoTerminar={(novas) => {
        if (novas) magias.trocar(novas)
        setEditando(false)
      }}
    />
  ) : (
    <Grimorio id={id} magias={magias.dados} trocar={magias.trocar} editar={() => setEditando(true)} />
  )
}

function Grimorio(props: {
  id: number
  magias: MagiasDoPersonagem
  trocar: (m: MagiasDoPersonagem) => void
  editar: () => void
}) {
  const { id, magias, trocar } = props
  const acao = useAcao()
  const [recado, setRecado] = useState<string | null>(null)
  const circuloMaisAlto = Math.max(0, ...magias.espacos.map((e) => e.circulo))
  const lista = magias.prepara ? 'preparadas' : 'conhecidas'

  async function conjurar(magia: MagiaConhecida, circulo: number, ritual: boolean) {
    setRecado(null)
    const resultado = await acao.executar(() => api.conjurar(id, magia.codigo, circulo, ritual))
    if (!resultado) return
    trocar(resultado.magias)
    const partes = [
      resultado.circuloGasto > 0
        ? `Conjurou ${magia.nome} com um espaço de ${resultado.circuloGasto}º círculo.`
        : `Conjurou ${magia.nome} sem gastar espaço.`,
    ]
    const encerrada = resultado.concentracaoEncerrada
    // Conjurar de novo a mesma magia recomeça a concentração: não há o que avisar.
    if (encerrada && encerrada.codigo !== magia.codigo) partes.push(`Parou de se concentrar em ${encerrada.nome}.`)
    setRecado(partes.join(' '))
  }

  async function encerrar() {
    setRecado(null)
    const novas = await acao.executar(() => api.encerrarConcentracao(id))
    if (novas) {
      trocar(novas)
      setRecado('Concentração encerrada.')
    }
  }

  return (
    <div className={secoes.secao}>
      <dl className={estilo.numeros}>
        <div>
          <dt>Atributo</dt>
          <dd>{infoDoAtributo(magias.atributo).nome}</dd>
        </div>
        <div>
          <dt>CD das magias</dt>
          <dd className="numero">{magias.cd}</dd>
        </div>
        <div>
          <dt>Ataque mágico</dt>
          <dd className="numero">{sinal(magias.bonusDeAtaque)}</dd>
        </div>
      </dl>

      <Erro erro={acao.erro} />
      {recado && (
        <p className={secoes.resultado} role="status">
          {recado}
        </p>
      )}

      {magias.concentrandoEm && (
        <p className="aviso">
          Concentrando em <strong>{magias.concentrandoEm.nome}</strong>.{' '}
          <button type="button" className="botao-texto" disabled={acao.ocupado} onClick={() => void encerrar()}>
            Encerrar concentração
          </button>
        </p>
      )}

      {magias.espacos.length > 0 && (
        <section className={`folha ${secoes.secao}`} aria-labelledby="titulo-espacos">
          <h2 id="titulo-espacos">Espaços de magia{magias.dePacto && ' (de pacto)'}</h2>
          <ul className={estilo.espacos}>
            {magias.espacos.map((e) => (
              <li key={e.circulo}>
                <span className={estilo.circulo}>{e.circulo}º</span>
                <span className={estilo.casinhas} aria-hidden="true">
                  {Array.from({ length: e.maximo }, (_, i) => (
                    <span key={i} className={estilo.casinha} data-gasta={i >= e.disponiveis || undefined} />
                  ))}
                </span>
                <span className="discreto">
                  {e.disponiveis} de {e.maximo}
                </span>
              </li>
            ))}
          </ul>
          <p className="discreto">
            {magias.dePacto
              ? 'Os espaços de pacto voltam no descanso curto e no longo.'
              : 'Os espaços voltam no descanso longo.'}
          </p>
        </section>
      )}

      <section className={`folha ${secoes.secao}`} aria-labelledby="titulo-lista">
        <div className={secoes.titulo}>
          <h2 id="titulo-lista">Truques e magias {lista}</h2>
          <button type="button" className="botao botao-contorno botao-pequeno" onClick={props.editar}>
            Mudar a lista
          </button>
        </div>
        {magias.truques.length === 0 && magias.magias.length === 0 ? (
          <p className="discreto">
            Nenhuma magia ainda. Escolha até {plural(magias.limiteDeTruques, 'truque', 'truques')} e{' '}
            {plural(magias.limiteDeMagias, 'magia', 'magias')} em &quot;Mudar a lista&quot;.
          </p>
        ) : (
          <ul className={estilo.lista}>
            {magias.truques.map((m) => (
              <LinhaDeMagia key={m.codigo} magia={m} circuloMaisAlto={0} ocupado={acao.ocupado} conjurar={conjurar} />
            ))}
            {magias.magias.map((m) => (
              <LinhaDeMagia
                key={m.codigo}
                magia={m}
                circuloMaisAlto={circuloMaisAlto}
                ocupado={acao.ocupado}
                conjurar={conjurar}
                disponiveis={magias.espacos}
              />
            ))}
          </ul>
        )}
      </section>
    </div>
  )
}

function LinhaDeMagia(props: {
  magia: MagiaConhecida
  circuloMaisAlto: number
  ocupado: boolean
  conjurar: (magia: MagiaConhecida, circulo: number, ritual: boolean) => Promise<void>
  disponiveis?: MagiasDoPersonagem['espacos']
}) {
  const { magia } = props
  const circulos = (props.disponiveis ?? []).filter((e) => e.circulo >= magia.circulo && e.disponiveis > 0).map((e) => e.circulo)
  const [circulo, setCirculo] = useState<number | ''>('')
  const escolhido = circulo === '' ? circulos[0] : circulo
  const truque = magia.circulo === 0

  return (
    <li className={estilo.magia}>
      <span className={estilo.nomeDaMagia}>
        {magia.nome}
        <span className="discreto">
          {' '}
          {truque ? 'truque' : `${magia.circulo}º círculo`}
          {magia.concentracao && ', concentração'}
          {magia.ritual && ', ritual'}
        </span>
      </span>
      <span className={secoes.acoes}>
        {!truque && circulos.length > 1 && (
          <select
            aria-label={`Círculo para ${magia.nome}`}
            value={escolhido}
            onChange={(e) => setCirculo(Number(e.target.value))}
            className={estilo.seletor}
          >
            {circulos.map((c) => (
              <option key={c} value={c}>
                {c}º
              </option>
            ))}
          </select>
        )}
        <button
          type="button"
          className="botao botao-pequeno"
          disabled={props.ocupado || (!truque && escolhido === undefined)}
          title={!truque && escolhido === undefined ? 'Sem espaço disponível' : undefined}
          onClick={() => void props.conjurar(magia, escolhido ?? magia.circulo, false)}
        >
          Conjurar
        </button>
        {magia.ritual && (
          <button
            type="button"
            className="botao botao-contorno botao-pequeno"
            disabled={props.ocupado}
            onClick={() => void props.conjurar(magia, magia.circulo, true)}
          >
            Como ritual
          </button>
        )}
      </span>
    </li>
  )
}

function EscolherMagias(props: {
  id: number
  atual: MagiasDoPersonagem
  aoTerminar: (novas: MagiasDoPersonagem | null) => void
}) {
  const { atual } = props
  const circuloMaisAlto = Math.max(0, ...atual.espacos.map((e) => e.circulo))
  const disponiveis = useCarregar(
    () => compendio.magias(atual.classe, circuloMaisAlto),
    `magias-da-classe-${atual.classe}-${circuloMaisAlto}`,
  )
  const acao = useAcao()
  const [truques, setTruques] = useState(() => new Set(atual.truques.map((m) => m.codigo)))
  const [escolhidas, setEscolhidas] = useState(() => new Set(atual.magias.map((m) => m.codigo)))

  function alternar(conjunto: Set<string>, codigo: string): Set<string> {
    const novo = new Set(conjunto)
    if (novo.has(codigo)) novo.delete(codigo)
    else novo.add(codigo)
    return novo
  }

  async function salvar() {
    const novas = await acao.executar(() => api.escolher(props.id, [...truques], [...escolhidas]))
    if (novas) props.aoTerminar(novas)
  }

  if (!disponiveis.dados) return disponiveis.erro ? <Erro erro={disponiveis.erro} /> : <Carregando />
  const listaDeTruques = disponiveis.dados.filter((m) => m.circulo === 0)
  const listaDeMagias = disponiveis.dados.filter((m) => m.circulo > 0)
  const verbo = atual.prepara ? 'preparadas' : 'conhecidas'

  return (
    <section className={`folha ${secoes.secao}`} aria-labelledby="titulo-escolher">
      <h2 id="titulo-escolher">Escolher truques e magias</h2>
      <p className="discreto">
        Até o {circuloMaisAlto}º círculo. Só aparecem magias do SRD 5.1 desta classe.
      </p>

      <fieldset className={estilo.escolha}>
        <legend>
          Truques: {truques.size} de {atual.limiteDeTruques}
        </legend>
        {listaDeTruques.map((m) => (
          <label key={m.codigo} className={truques.has(m.codigo) ? 'grifado' : undefined}>
            <input
              type="checkbox"
              checked={truques.has(m.codigo)}
              disabled={!truques.has(m.codigo) && truques.size >= atual.limiteDeTruques}
              onChange={() => setTruques(alternar(truques, m.codigo))}
            />
            {m.nome}
          </label>
        ))}
      </fieldset>

      <fieldset className={estilo.escolha}>
        <legend>
          Magias {verbo}: {escolhidas.size} de {atual.limiteDeMagias}
        </legend>
        {listaDeMagias.map((m) => (
          <label key={m.codigo} className={escolhidas.has(m.codigo) ? 'grifado' : undefined}>
            <input
              type="checkbox"
              checked={escolhidas.has(m.codigo)}
              disabled={!escolhidas.has(m.codigo) && escolhidas.size >= atual.limiteDeMagias}
              onChange={() => setEscolhidas(alternar(escolhidas, m.codigo))}
            />
            {m.nome} <span className="discreto">({m.circulo}º)</span>
          </label>
        ))}
      </fieldset>

      <Erro erro={acao.erro} />
      <div className={secoes.acoes}>
        <button type="button" className="botao botao-contorno" onClick={() => props.aoTerminar(null)}>
          Cancelar
        </button>
        <button type="button" className="botao" disabled={acao.ocupado} onClick={() => void salvar()}>
          Salvar a lista
        </button>
      </div>
    </section>
  )
}
