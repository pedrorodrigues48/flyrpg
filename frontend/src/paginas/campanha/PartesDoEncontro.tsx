// O que montar um encontro tem de igual em todo sistema: as quantidades, o nome e os salvos.
import { useState, type FormEvent, type ReactNode } from 'react'
import type { ErroDaApi } from '../../api/cliente'
import { encontros } from '../../api/fly'
import type { Encontro } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { useAcao } from '../../util/usarDados'
import folha from './Campanha.module.css'
import estilo from './Encontros.module.css'

type LinhaDoEncontro = { chave: string; nome: string; quantidade: number; nota?: string }

export function CriaturasDoEncontro({ linhas, mudar }: { linhas: LinhaDoEncontro[]; mudar: (chave: string, quantidade: number) => void }) {
  return (
    <ul className={estilo.linhas} aria-label="Criaturas do encontro">
      {linhas.map((l) => (
        <li key={l.chave}>
          <span className={estilo.nomeDaLinha}>{l.nome}</span>
          {l.nota && <span className="ds-rotulo">{l.nota}</span>}
          <span className={estilo.quantidade}>
            <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" aria-label={`Menos um ${l.nome}`} onClick={() => mudar(l.chave, l.quantidade - 1)}>
              −
            </button>
            <span className="ds-numero" aria-label={`Quantidade de ${l.nome}`}>
              {l.quantidade}
            </span>
            <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" aria-label={`Mais um ${l.nome}`} onClick={() => mudar(l.chave, l.quantidade + 1)}>
              +
            </button>
          </span>
        </li>
      ))}
    </ul>
  )
}

/** @param salvar devolve se deu certo, para o nome ficar no campo se não deu */
export function SalvarEncontro({ salvar, ocupado, exemplo }: { salvar: (nome: string) => Promise<boolean>; ocupado: boolean; exemplo: string }) {
  const [nome, setNome] = useState('')
  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    if (await salvar(nome)) setNome('')
  }
  return (
    <form className={estilo.salvar} onSubmit={(e) => void enviar(e)}>
      <label className="ds-campo">
        <span>Nome do encontro</span>
        <input value={nome} required maxLength={120} onChange={(e) => setNome(e.target.value)} placeholder={exemplo} />
      </label>
      <button className="ds-botao" disabled={ocupado}>
        Salvar encontro
      </button>
    </form>
  )
}

type Salvos = { dados?: Encontro[]; erro?: ErroDaApi; recarregar: () => void }

export function EncontrosSalvos({ campanhaId, salvos, nota, etiqueta }: {
  campanhaId: number; salvos: Salvos; nota?: (e: Encontro) => string; etiqueta?: (e: Encontro) => ReactNode
}) {
  const acao = useAcao()

  async function apagar(e: Encontro) {
    if (e.id === null || !window.confirm(`Apagar o encontro "${e.nome}"?`)) return
    const id = e.id
    if (await acao.executar(() => encontros.apagar(campanhaId, id).then(() => true))) salvos.recarregar()
  }

  return (
    <section className={`ds-folha ${folha.folha}`} aria-labelledby="salvos">
      <h2 id="salvos" className="ds-titulo">
        Encontros salvos
      </h2>
      <Erro erro={acao.erro} />
      {salvos.dados?.length === 0 ? (
        <p>Nenhum encontro salvo ainda. Monte um acima e salve: ele aparece pronto na hora de começar o combate.</p>
      ) : (
        <ul className={folha.linhas}>
          {salvos.dados?.map((e) => (
            <li key={e.id}>
              <div className={folha.principal}>
                <strong>{e.nome}</strong>
                <span className="ds-rotulo">
                  {e.criaturas.map((c) => `${c.quantidade}× ${c.nome}`).join(', ')}
                  {nota?.(e)}
                </span>
              </div>
              {etiqueta?.(e)}
              <button type="button" className="ds-botao ds-botao--perigo ds-botao--pequeno" onClick={() => void apagar(e)}>
                Apagar
              </button>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
