import { useMemo, useState } from 'react'
import { magias as api } from '../../api/fly'
import type { Conteudo, DadosDeMagia, MagiaConhecida, Magias, PedidoDeConteudo } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { AcoesDoConteudo } from '../../componentes/conteudo/AcoesDoConteudo'
import { DetalheDaMagia } from '../../componentes/conteudo/DetalheDaMagia'
import { FormularioDeConteudo } from '../../componentes/conteudo/FormularioDeConteudo'
import { ImportarEExportar } from '../../componentes/conteudo/ImportarEExportar'
import { ListaDeConteudo } from '../../componentes/conteudo/ListaDeConteudo'
import { camposDaMagia, circuloEscrito, entradaDeMagia, porCirculo, QUEM_CONJURA } from '../../componentes/conteudo/magias'
import { useConteudo } from '../../componentes/conteudo/usarConteudo'
import { Erro } from '../../componentes/Erro'
import { useAcao } from '../../util/usarDados'
import estilo from './Magias.module.css'
import secoes from './Secoes.module.css'

type Magia = Conteudo<DadosDeMagia>

/** A magia que o personagem já sabe mas sumiu do compêndio dele (apagada, ou de uma campanha de que ele saiu). */
function foraDoCompendio(m: MagiaConhecida, classe: string): Magia {
  return {
    id: 0, tipo: 'MAGIA', codigo: m.codigo, nome: m.nome, origem: 'SRD', fonte: 'Só na sua ficha', efeitos: [],
    dados: { ...m, classes: [classe], rolagens: [], projeteis: null },
  }
}

export function EscolherMagias(props: { id: number; atual: Magias; aoTerminar: (novas: Magias | null) => void }) {
  const { atual } = props
  const campos = useMemo(() => camposDaMagia(atual.classe), [atual.classe])
  const magias = useConteudo('MAGIA', campos)
  const acao = useAcao()
  const [busca, setBusca] = useState('')
  const [filtro, setFiltro] = useState('TODAS')
  const [recado, setRecado] = useState<string | null>(null)
  const [truques, setTruques] = useState(() => new Set(atual.truques.map((m) => m.codigo)))
  const [escolhidas, setEscolhidas] = useState(() => new Set(atual.magias.map((m) => m.codigo)))
  const circuloMaisAlto = atual.circuloMaximo

  // As que uma característica já dá não ocupam lugar: não há o que escolher
  const deSempre = new Set(atual.sempre.map((m) => m.codigo))
  const serve = (m: Magia) =>
    (m.dados.classes.includes(atual.classe) || atual.naLista.includes(m.codigo)) &&
    m.dados.circulo <= circuloMaisAlto && !deSempre.has(m.codigo)
  const marcada = (codigo: string) => truques.has(codigo) || escolhidas.has(codigo)
  const cabe = (m: Magia) => (m.dados.circulo === 0 ? truques.size < atual.limiteDeTruques : escolhidas.size < atual.limiteDeMagias)

  function alternar(m: Magia) {
    // Tira dos dois: editar uma magia minha pode ter mudado o círculo dela
    const mudar = (conjunto: Set<string>, por: boolean) => {
      const novo = new Set(conjunto)
      novo.delete(m.codigo)
      if (por) novo.add(m.codigo)
      return novo
    }
    const entra = !marcada(m.codigo)
    setTruques(mudar(truques, entra && m.dados.circulo === 0))
    setEscolhidas(mudar(escolhidas, entra && m.dados.circulo > 0))
  }

  async function salvarMagia(pedido: PedidoDeConteudo) {
    const nova = magias.rascunho?.id === null
    const salva = await magias.salvar(pedido)
    if (!salva) return
    setFiltro('TODAS')
    if (!serve(salva)) {
      setBusca('')
      setRecado(`${salva.nome} está salva no compêndio, mas ${QUEM_CONJURA[atual.classe]} deste nível não pode escolher.`)
      return
    }
    setBusca(salva.nome)
    // Quem cria aqui quer usar: já entra marcada, se couber
    if (nova && cabe(salva)) alternar(salva)
    setRecado(null)
  }

  async function salvar() {
    const novas = await acao.executar(() => api.escolher(props.id, atual.classe, [...truques], [...escolhidas]))
    if (novas) props.aoTerminar(novas)
  }

  if (magias.rascunho) {
    return (
      <section className={`folha ${secoes.secao}`}>
        <FormularioDeConteudo
          key={`${magias.rascunho.id}-${magias.rascunho.valores.nome}`}
          singular="magia"
          campos={campos}
          inicial={magias.rascunho}
          aoSalvar={(pedido) => void salvarMagia(pedido)}
          cancelar={magias.cancelar}
          ocupado={magias.ocupado}
          erro={magias.erro}
        />
      </section>
    )
  }
  if (!magias.lista.dados) return magias.lista.erro ? <Erro erro={magias.lista.erro} /> : <Carregando />

  const doCompendio = new Set(magias.lista.dados.map((m) => m.codigo))
  const sumidas = [...atual.truques, ...atual.magias].filter((m) => !doCompendio.has(m.codigo)).map((m) => foraDoCompendio(m, atual.classe))
  const todas = [...magias.lista.dados.filter((m) => serve(m) || marcada(m.codigo)), ...sumidas].sort(porCirculo)
  const circulos = [...new Set(todas.map((m) => m.dados.circulo))]
  const visiveis = todas.filter((m) =>
    filtro === 'TODAS' ? true : filtro === 'MARCADAS' ? marcada(m.codigo) : m.dados.circulo === Number(filtro),
  )

  return (
    <section className={`folha ${secoes.secao}`} aria-labelledby="titulo-escolher">
      <h2 id="titulo-escolher">Escolher truques e magias</h2>
      <p className={estilo.contas} role="status">
        <span>Truques: {truques.size} de {atual.limiteDeTruques}</span>
        <span>
          Magias {atual.prepara ? 'preparadas' : 'conhecidas'}: {escolhidas.size} de {atual.limiteDeMagias}
        </span>
      </p>
      {recado && <p className="aviso">{recado}</p>}
      <Erro erro={magias.erro ?? acao.erro} />

      <label className={`ds-campo ${estilo.filtro}`}>
        <span>Mostrar</span>
        <select value={filtro} onChange={(e) => setFiltro(e.target.value)}>
          <option value="TODAS">Todos os círculos</option>
          <option value="MARCADAS">Só as escolhidas</option>
          {circulos.map((c) => (
            <option key={c} value={c}>
              {c === 0 ? 'Truques' : circuloEscrito(c)}
            </option>
          ))}
        </select>
      </label>
      <ListaDeConteudo
        singular="magia"
        entradas={visiveis.map(entradaDeMagia)}
        busca={busca}
        aoBuscar={setBusca}
        exemplo="Mísseis, evocação, ritual..."
        aberta={magias.aberta}
        aoAbrir={magias.abrir}
        aoCriar={magias.criar}
        marcacao={{ marcada, podeMarcar: cabe, alternar }}
        detalhe={(magia) => (
          <>
            <DetalheDaMagia magia={magia.dados} />
            {magia.origem !== 'SRD' && magia.fonte && <p className="ds-rotulo">Fonte: {magia.fonte}</p>}
            {doCompendio.has(magia.codigo) && (
              <div className={secoes.acoesDoConteudo}>
                <AcoesDoConteudo
                  item={magia}
                  duplicar={() => magias.duplicar(magia)}
                  editar={() => magias.editar(magia)}
                  apagar={() => void magias.apagar(magia)}
                  ocupado={magias.ocupado}
                />
              </div>
            )}
          </>
        )}
      />
      <ImportarEExportar tipo="MAGIA" singular="magia" aoImportar={magias.lista.recarregar} />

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
