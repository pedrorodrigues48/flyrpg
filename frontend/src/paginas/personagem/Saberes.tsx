import { useState } from 'react'
import { saberes as api } from '../../api/fly'
import type { Atributo, OpcaoDeSaber, Saber, Saberes as Dados } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { useBandeja } from '../../dados/contexto'
import { ATRIBUTOS, sinal } from '../../util/formato'
import { useAcao, useCarregar } from '../../util/usarDados'
import { useDoPersonagem } from './contexto'
import estilo from './Saberes.module.css'

/** Idiomas e ferramentas: o que veio pronto, o que falta escolher e o teste com cada ferramenta. */
export function Saberes() {
  const { id, ficha, caracteristicas } = useDoPersonagem()
  // Os bônus vêm dos atributos, do nível e da especialização: mudou a ficha, busca de novo
  const chave = `${JSON.stringify(ficha.ficha.atributos)}-${ficha.ficha.nivel}-${caracteristicas.dados?.pendencias.length}`
  const saberes = useCarregar(() => api.ver(id), `saberes-${id}-${chave}`)
  const acao = useAcao()
  const { dados } = saberes
  if (!dados) return <Erro erro={saberes.erro ?? null} />

  const meus = (lista: Saber[]) => lista.filter((s) => s.de === null).map((s) => s.codigo)
  async function guardar(idiomas: string[], ferramentas: string[]) {
    const novos = await acao.executar(() => api.escolher(id, idiomas, ferramentas))
    if (novos) saberes.trocar(novos)
  }
  const mudarIdiomas = (novos: string[]) => void guardar(novos, meus(dados.ferramentas))
  const mudarFerramentas = (novas: string[]) => void guardar(meus(dados.idiomas), novas)

  return (
    <section className={estilo.saberes} aria-labelledby="titulo-saberes">
      <h2 id="titulo-saberes" className="ds-titulo">
        Idiomas e ferramentas
      </h2>
      <Erro erro={acao.erro} />
      <div>
        <h3 className="ds-rotulo">Idiomas</h3>
        <ul className={estilo.idiomas}>
          {dados.idiomas.map((i) => (
            <li key={i.codigo} title={i.de ?? undefined}>
              {i.nome}
              {i.de === null && (
                <Tirar nome={i.nome} ocupado={acao.ocupado} tirar={() => mudarIdiomas(meus(dados.idiomas).filter((c) => c !== i.codigo))} />
              )}
            </li>
          ))}
        </ul>
        <Somar
          oQue="idioma" faltam={dados.idiomasFaltando} opcoes={dados.opcoesDeIdioma} jaTem={dados.idiomas}
          ocupado={acao.ocupado} somar={(novo) => mudarIdiomas([...meus(dados.idiomas), novo])}
        />
      </div>
      <div>
        <h3 className="ds-rotulo">Ferramentas</h3>
        {dados.ferramentas.length === 0 && dados.ferramentasFaltando === 0 && <p className="ds-rotulo">Nenhuma ainda.</p>}
        <ul className={estilo.ferramentas}>
          {dados.ferramentas.map((f) => (
            <Ferramenta
              key={f.codigo}
              de={f}
              ocupado={acao.ocupado}
              tirar={f.de === null ? () => mudarFerramentas(meus(dados.ferramentas).filter((c) => c !== f.codigo)) : undefined}
            />
          ))}
        </ul>
        <Somar
          oQue="ferramenta" faltam={dados.ferramentasFaltando} opcoes={dados.opcoesDeFerramenta} jaTem={dados.ferramentas}
          ocupado={acao.ocupado} somar={(nova) => mudarFerramentas([...meus(dados.ferramentas), nova])}
        />
      </div>
    </section>
  )
}

function Tirar({ nome, ocupado, tirar }: { nome: string; ocupado: boolean; tirar: () => void }) {
  return (
    <button type="button" className={estilo.tirar} aria-label={`Tirar ${nome}`} disabled={ocupado} onClick={tirar}>
      ×
    </button>
  )
}

function Ferramenta({ de: f, ocupado, tirar }: { de: Dados['ferramentas'][number]; ocupado: boolean; tirar?: () => void }) {
  const bandeja = useBandeja()
  const [atributo, setAtributo] = useState<Atributo>('DESTREZA')
  const bonus = f.testes[atributo]
  return (
    <li>
      <span>
        {f.nome}
        {f.especialista && <span className="ds-rotulo"> especialista</span>}
        {tirar && <Tirar nome={f.nome} ocupado={ocupado} tirar={tirar} />}
      </span>
      <select aria-label={`Atributo para ${f.nome}`} value={atributo} onChange={(e) => setAtributo(e.target.value as Atributo)}>
        {ATRIBUTOS.map((a) => (
          <option key={a.codigo} value={a.codigo}>
            {a.sigla} {sinal(f.testes[a.codigo])}
          </option>
        ))}
      </select>
      <button
        type="button"
        className="ds-botao ds-botao--contorno ds-botao--pequeno"
        aria-label={`Rolar ${f.nome}`}
        onClick={() => void bandeja.rolar(`1d20${bonus < 0 ? '-' : '+'}${Math.abs(bonus)}`, f.nome)}
      >
        Rolar
      </button>
    </li>
  )
}

const OUTRO = '__outro'

function Somar(props: {
  oQue: 'idioma' | 'ferramenta'; faltam: number; opcoes: OpcaoDeSaber[]; jaTem: Saber[]; ocupado: boolean; somar: (novo: string) => void
}) {
  const { oQue, faltam } = props
  const [aberto, setAberto] = useState(false)
  const [escolha, setEscolha] = useState('')
  const [escrito, setEscrito] = useState('')
  const novo = escolha === OUTRO ? escrito.trim() : escolha
  const tem = new Set(props.jaTem.map((s) => s.codigo))
  // Enquanto falta escolher o que a raça ou a classe manda, só aparecem as que valem para isso
  const soSugeridas = faltam > 0 && props.opcoes.some((o) => o.sugerida)
  const livres = props.opcoes.filter((o) => !tem.has(o.codigo) && (!soSugeridas || o.sugerida))
  const grupos = [...new Set(livres.map((o) => o.grupo))]

  if (!aberto && faltam === 0) {
    return (
      <button type="button" className={`botao-texto ${estilo.aprender}`} onClick={() => setAberto(true)}>
        Aprender {oQue}
      </button>
    )
  }
  const item = (o: OpcaoDeSaber) => (
    <option key={o.codigo} value={o.codigo}>
      {o.nome}
    </option>
  )
  return (
    <form
      className={estilo.somar}
      onSubmit={(e) => {
        e.preventDefault()
        if (!novo) return
        props.somar(novo)
        setEscolha('')
        setEscrito('')
        setAberto(false)
      }}
    >
      <label className="ds-campo">
        <span>{faltam > 0 ? `Falta escolher ${faltam}` : `Aprender ${oQue}`}</span>
        <select value={escolha} onChange={(e) => setEscolha(e.target.value)}>
          <option value="">Escolha</option>
          {grupos.map((g) =>
            g === null ? (
              livres.filter((o) => o.grupo === g).map(item)
            ) : (
              <optgroup key={g} label={g}>
                {livres.filter((o) => o.grupo === g).map(item)}
              </optgroup>
            ),
          )}
          <option value={OUTRO}>{oQue === 'idioma' ? 'Outro' : 'Outra'}...</option>
        </select>
      </label>
      {escolha === OUTRO && (
        <label className="ds-campo">
          <span>Nome</span>
          <input value={escrito} maxLength={40} autoComplete="off" onChange={(e) => setEscrito(e.target.value)} />
        </label>
      )}
      <button className="ds-botao ds-botao--pequeno" disabled={!novo || props.ocupado}>
        Somar
      </button>
    </form>
  )
}
