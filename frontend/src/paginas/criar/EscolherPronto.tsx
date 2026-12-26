import { useState } from 'react'
import { personagens } from '../../api/fly'
import type { PersonagemPronto } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { Link, useNavigate } from '../../sistemas/navegacao'
import { useAcao, useCarregar } from '../../util/usarDados'
import estilo from '../Personagens.module.css'

/** Um de cada classe, com tudo escolhido: dois cliques e a ficha está aberta. */
export function EscolherPronto() {
  const lista = useCarregar(personagens.prontos, 'prontos')
  const criacao = useAcao()
  const navegar = useNavigate()
  const [escolhido, setEscolhido] = useState<PersonagemPronto | null>(null)
  const [nome, setNome] = useState('')

  async function comecar(pronto: PersonagemPronto) {
    const criado = await criacao.executar(() => personagens.criarPronto(pronto.codigo, nome.trim()))
    if (criado) navegar(`/personagens/${criado.id}`)
  }

  return (
    <div className={estilo.pagina}>
      <div className={estilo.cabecalho}>
        <h1>Personagens prontos</h1>
        <Link to="/personagens/novo" className="ds-botao ds-botao--contorno">
          Criar do zero
        </Link>
      </div>
      <p>Todos são de 1º nível, com equipamento, perícias e magias escolhidos. Depois dá para mudar o que quiser na ficha.</p>
      <Erro erro={lista.erro} />
      {!lista.dados && lista.carregando && <Carregando />}
      {lista.dados && (
        <ul className={`ds-folha ${estilo.lista}`}>
          {lista.dados.map((p) => {
            const aberto = escolhido?.codigo === p.codigo
            return (
              <li key={p.codigo}>
                <button
                  type="button"
                  className={estilo.pronto}
                  aria-expanded={aberto}
                  onClick={() => {
                    setEscolhido(aberto ? null : p)
                    setNome(p.nome)
                  }}
                >
                  <span className={estilo.quem}>{p.classe}</span>
                  <span>{p.resumo}</span>
                  <small>
                    {p.nome}, {p.raca}
                  </small>
                </button>
                {aberto && (
                  <form
                    className={estilo.comecar}
                    onSubmit={(e) => {
                      e.preventDefault()
                      void comecar(p)
                    }}
                  >
                    <label className="ds-campo">
                      <span>Nome do personagem</span>
                      <input value={nome} maxLength={60} onChange={(e) => setNome(e.target.value)} autoComplete="off" />
                    </label>
                    <button type="submit" className="ds-botao" disabled={criacao.ocupado}>
                      Começar a jogar
                    </button>
                    <Erro erro={criacao.erro} />
                  </form>
                )}
              </li>
            )
          })}
        </ul>
      )}
    </div>
  )
}
