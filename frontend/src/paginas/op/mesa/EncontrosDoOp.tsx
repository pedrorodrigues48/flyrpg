import { useState } from 'react'
import { useParams } from 'react-router'
import { encontros } from '../../../api/fly'
import { mesaDoOp } from '../../../api/mesaDoOp'
import { conteudoDoOp } from '../../../api/op'
import type { PedidoDeConteudo } from '../../../api/tipos'
import { Carregando } from '../../../componentes/Carregando'
import { rascunhoNovo, type Rascunho } from '../../../componentes/conteudo/campos'
import { FormularioDeConteudo } from '../../../componentes/conteudo/FormularioDeConteudo'
import { Erro } from '../../../componentes/Erro'
import { normalizar } from '../../../util/monstros'
import { useAcao, useCarregar } from '../../../util/usarDados'
import folha from '../../campanha/Campanha.module.css'
import estilo from '../../campanha/Encontros.module.css'
import { CriaturasDoEncontro, EncontrosSalvos, SalvarEncontro } from '../../campanha/PartesDoEncontro'
import { camposDoOp } from '../conteudo/camposDoOp'
import { catalogoMudou, useCatalogoDoOp } from '../usarCatalogo'

type Linha = { id: number; nome: string; quantidade: number }

/** As ameaças de cada cena, prontas para o combate. O OP não tem conta de dificuldade: quem mede é o mestre. */
export function EncontrosDoOp() {
  const campanhaId = Number(useParams().id)
  const catalogo = useCatalogoDoOp()
  const ameacas = useCarregar(() => mesaDoOp.ameacas(campanhaId), `ameacas-${campanhaId}`)
  const salvos = useCarregar(() => encontros.listar(campanhaId), `encontros-${campanhaId}`)
  const acao = useAcao()
  const [busca, setBusca] = useState('')
  const [linhas, setLinhas] = useState<Linha[]>([])
  const [nova, setNova] = useState<Rascunho | null>(null)

  const erro = catalogo.erro ?? ameacas.erro ?? salvos.erro
  if (erro) return <Erro erro={erro} />
  if (!catalogo.dados || !ameacas.dados || !salvos.dados) return <Carregando />

  const campos = camposDoOp('AMEACA', catalogo.dados)
  const digitado = busca.trim()
  const termo = normalizar(digitado)
  // Sem nada digitado, todas: são só as que a pessoa criou
  const candidatas = ameacas.dados.filter((a) => normalizar(a.nome).includes(termo)).sort((a, b) => a.dados.vd - b.dados.vd)

  function adicionar({ id, nome }: { id: number; nome: string }) {
    setLinhas((atual) =>
      atual.some((l) => l.id === id)
        ? atual.map((l) => (l.id === id ? { ...l, quantidade: Math.min(50, l.quantidade + 1) } : l))
        : [...atual, { id, nome, quantidade: 1 }],
    )
    setBusca('')
  }

  function mudar(chave: string, quantidade: number) {
    setLinhas((atual) =>
      atual.filter((l) => String(l.id) !== chave || quantidade > 0).map((l) => (String(l.id) === chave ? { ...l, quantidade: Math.min(50, quantidade) } : l)),
    )
  }

  /** A ameaça nova já entra no encontro que estava sendo montado. */
  async function criar(pedido: PedidoDeConteudo) {
    const criada = await acao.executar(() => conteudoDoOp.criar('AMEACA', pedido))
    if (!criada) return
    setNova(null)
    adicionar(criada)
    ameacas.recarregar()
    catalogoMudou()
  }

  async function salvar(nome: string) {
    const salvo = await acao.executar(() => encontros.criar(campanhaId, nome, linhas.map((l) => ({ codigo: null, monstroId: l.id, quantidade: l.quantidade }))))
    if (!salvo) return false
    setLinhas([])
    salvos.recarregar()
    return true
  }

  const naoAchou = termo !== '' && candidatas.length === 0
  return (
    <div className={folha.pagina}>
      <div className={folha.cabecalho}>
        <h2>Encontros</h2>
      </div>
      <div className={folha.colunas}>
        <section className={`ds-folha ${folha.folha}`} aria-labelledby="montar">
          <h2 id="montar" className="ds-titulo">
            Montar um encontro
          </h2>
          {nova ? (
            <FormularioDeConteudo
              singular="ameaça" campos={campos} inicial={nova} aoSalvar={(pedido) => void criar(pedido)} cancelar={() => setNova(null)}
              ocupado={acao.ocupado} erro={acao.erro}
            />
          ) : (
            <>
              <div className={estilo.busca}>
                <label className="ds-campo">
                  <span>Adicionar ameaça</span>
                  <input value={busca} onChange={(e) => setBusca(e.target.value)} placeholder="Digite o nome" autoComplete="off" />
                </label>
                <button
                  type="button" className="ds-botao ds-botao--contorno"
                  onClick={() => {
                    acao.limparErro()
                    setNova(rascunhoNovo(campos, naoAchou ? digitado : ''))
                  }}
                >
                  {naoAchou ? `Criar "${digitado}"` : 'Criar ameaça'}
                </button>
              </div>
              {naoAchou && <p className="ds-rotulo">Nenhuma ameaça com esse nome.</p>}
              {ameacas.dados.length === 0 && !termo && <p>Você ainda não criou nenhuma ameaça. Crie a primeira aqui: ela já entra no encontro.</p>}
              {candidatas.length > 0 && (
                <ul className={estilo.candidatos} aria-label="Resultados">
                  {candidatas.slice(0, 8).map((a) => (
                    <li key={a.id}>
                      <button type="button" className={estilo.candidato} onClick={() => adicionar(a)}>
                        <span>{a.nome}</span>
                        <span className="ds-rotulo">VD {a.dados.vd}</span>
                      </button>
                    </li>
                  ))}
                </ul>
              )}
              <Erro erro={acao.erro} />
            </>
          )}
          {linhas.length > 0 && (
            <>
              <CriaturasDoEncontro linhas={linhas.map((l) => ({ ...l, chave: String(l.id) }))} mudar={mudar} />
              <SalvarEncontro salvar={salvar} ocupado={acao.ocupado} exemplo="O porão do hospital" />
            </>
          )}
        </section>
        <EncontrosSalvos campanhaId={campanhaId} salvos={salvos} />
      </div>
    </div>
  )
}
