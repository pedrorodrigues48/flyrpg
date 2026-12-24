import { useState, type FormEvent } from 'react'
import { tabelas as api } from '../api/fly'
import type { Sorteado, TabelaAleatoria } from '../api/tipos'
import { Carregando } from '../componentes/Carregando'
import { Erro } from '../componentes/Erro'
import { useAcao, useCarregar } from '../util/usarDados'
import estilo from './Ferramentas.module.css'

type Rascunho = { id: number | null; nome: string; texto: string }

/** Tabelas aleatórias da pessoa: um resultado por linha, sorteado com um clique. */
export function MinhasTabelas() {
  const lista = useCarregar(api.listar, 'minhas-tabelas')
  const acao = useAcao()
  const [rascunho, setRascunho] = useState<Rascunho | null>(null)
  const [saiu, setSaiu] = useState<Record<number, Sorteado>>({})

  async function salvar(evento: FormEvent) {
    evento.preventDefault()
    if (!rascunho) return
    const { id, nome, texto } = rascunho
    if (await acao.executar(() => (id === null ? api.criar(nome, texto) : api.editar(id, nome, texto)))) {
      setRascunho(null)
      lista.recarregar()
    }
  }

  async function sortear(t: TabelaAleatoria) {
    const sorteado = await acao.executar(() => api.sortear(t.id))
    if (sorteado) setSaiu((antes) => ({ ...antes, [t.id]: sorteado }))
  }

  async function apagar(t: TabelaAleatoria) {
    if (!window.confirm(`Apagar a tabela "${t.nome}"?`)) return
    const feito = await acao.executar(() => api.apagar(t.id).then(() => true))
    if (feito) lista.recarregar()
  }

  return (
    <section className={`ds-folha ${estilo.folha}`} aria-labelledby="minhas-tabelas">
      <h2 id="minhas-tabelas" className="ds-titulo">
        Minhas tabelas aleatórias
      </h2>
      {lista.erro && <Erro erro={lista.erro} />}
      {!lista.dados && !lista.erro && <Carregando />}
      {lista.dados?.length === 0 && !rascunho && (
        <p>Você ainda não tem tabelas. Crie uma para sortear o clima, os encontros da estrada ou o que tem no bolso do goblin.</p>
      )}
      {!rascunho && <Erro erro={acao.erro} />}
      <ul className={estilo.minhas}>
        {lista.dados?.map((t) => (
          <li key={t.id}>
            <div className={estilo.botoes}>
              <strong>{t.nome}</strong>
              <button type="button" className="ds-botao ds-botao--pequeno" aria-label={`Rolar ${t.nome}`} disabled={acao.ocupado} onClick={() => void sortear(t)}>
                Rolar d{t.faces}
              </button>
              <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" aria-label={`Editar ${t.nome}`} onClick={() => setRascunho({ id: t.id, nome: t.nome, texto: t.texto })}>
                Editar
              </button>
              <button type="button" className="ds-botao ds-botao--perigo ds-botao--pequeno" aria-label={`Apagar ${t.nome}`} onClick={() => void apagar(t)}>
                Apagar
              </button>
            </div>
            <div role="status">
              {saiu[t.id] && (
                <p>
                  <strong>{saiu[t.id]!.dado}</strong>: {saiu[t.id]!.texto}
                </p>
              )}
            </div>
          </li>
        ))}
      </ul>

      {rascunho ? (
        <form className={estilo.formulario} onSubmit={(e) => void salvar(e)} aria-label="Tabela aleatória">
          <label className="ds-campo">
            <span>Nome da tabela</span>
            <input value={rascunho.nome} required maxLength={80} placeholder="Encontros na estrada" onChange={(e) => setRascunho({ ...rascunho, nome: e.target.value })} />
          </label>
          <label className="ds-campo">
            <span>Resultados, um por linha</span>
            <textarea
              rows={8}
              value={rascunho.texto}
              required
              maxLength={20000}
              placeholder={'1-3: Nada acontece\n4-5: [2d4] lobos com fome\n6: Uma carroça tombada'}
              onChange={(e) => setRascunho({ ...rascunho, texto: e.target.value })}
            />
          </label>
          <p className="ds-rotulo">
            O número do dado na frente é opcional: sem ele, todos têm a mesma chance. O que estiver entre colchetes é rolado na hora, como [2d4].
          </p>
          <Erro erro={acao.erro} />
          <div className={estilo.botoes}>
            <button className="ds-botao" disabled={acao.ocupado}>
              Salvar tabela
            </button>
            <button type="button" className="ds-botao ds-botao--contorno" onClick={() => setRascunho(null)}>
              Cancelar
            </button>
          </div>
        </form>
      ) : (
        <button type="button" className={`ds-botao ds-botao--contorno ${estilo.nova}`} onClick={() => setRascunho({ id: null, nome: '', texto: '' })}>
          Criar tabela
        </button>
      )}
    </section>
  )
}
