import { useState, type FormEvent } from 'react'
import { bau as api } from '../../api/fly'
import type { Bau, Bolsa, LinhaDoBau, PedidoDoBau } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { useAoVivo } from '../../mesa/contextoDaMesa'
import { bolsaEscrita, SEM_MOEDAS, temMoedas } from '../../util/tesouro'
import { useAcao, useCarregar } from '../../util/usarDados'
import { CamposDeMoedas } from './CamposDeMoedas'
import folha from './Campanha.module.css'
import estilo from './Tesouros.module.css'

type Props = { campanhaId: number; souMestre: boolean; aoMudar: () => void }

/** O que é de todos: cada um guarda e pega com o próprio personagem, e tudo vai para o registro. */
export function BauDoGrupo({ campanhaId, souMestre, aoMudar }: Props) {
  const bau = useCarregar(() => api.ver(campanhaId), `bau-${campanhaId}`)
  const acao = useAcao()
  useAoVivo(['tesouro', 'reconectou'], bau.recarregar)

  const atual = bau.dados
  if (!atual) return bau.erro ? <Erro erro={bau.erro} /> : <Carregando />

  async function mudar(chamada: () => Promise<Bau>) {
    const novo = await acao.executar(chamada)
    if (!novo) return false
    bau.trocar(novo)
    aoMudar()
    return true
  }
  const sair = souMestre ? 'tirar' : 'pegar'
  const nomeDeSair = souMestre ? 'Tirar' : 'Pegar'
  const podeTirar = souMestre || !!atual.comigo

  return (
    <section className={`ds-folha ${folha.folha}`} aria-labelledby="bau">
      <h2 id="bau" className="ds-titulo">
        Baú do grupo
      </h2>
      <p>
        <strong>{temMoedas(atual.moedas) ? bolsaEscrita(atual.moedas) : 'Nenhuma moeda'}</strong>
      </p>
      {atual.itens.length === 0 ? (
        <p>Nenhum item no baú. O que for guardado aqui fica à mão do grupo todo.</p>
      ) : (
        <ul className={estilo.itens} aria-label="Itens do baú">
          {atual.itens.map((i) => (
            <LinhaComQuantidade
              key={`${i.codigo}-${i.quantidade}`}
              linha={i}
              acao={podeTirar ? nomeDeSair : null}
              ocupado={acao.ocupado}
              aoAgir={(quantidade) => void mudar(() => api.mudar(campanhaId, sair, { itens: [{ codigo: i.codigo, quantidade }] }))}
            />
          ))}
        </ul>
      )}
      <Erro erro={acao.erro} />
      {souMestre && temMoedas(atual.moedas) && (
        <button type="button" className="ds-botao ds-botao--contorno" disabled={acao.ocupado} onClick={() => void mudar(() => api.dividir(campanhaId))}>
          Dividir as moedas entre os personagens
        </button>
      )}
      {podeTirar && temMoedas(atual.moedas) && (
        <MexerNasMoedas titulo={`${nomeDeSair} moedas`} botao={nomeDeSair} ocupado={acao.ocupado} mandar={(m) => mudar(() => api.mudar(campanhaId, sair, m))} />
      )}
      {!souMestre && !atual.comigo && <p>Para guardar e pegar, escolha seu personagem na página da campanha.</p>}
      {atual.comigo && (
        <Guardar comigo={atual.comigo} ocupado={acao.ocupado} mandar={(pedido) => mudar(() => api.mudar(campanhaId, 'guardar', pedido))} />
      )}
    </section>
  )
}

type Linha = { linha: LinhaDoBau; acao: string | null; ocupado: boolean; aoAgir: (quantidade: number) => void }

function LinhaComQuantidade({ linha, acao, ocupado, aoAgir }: Linha) {
  const [quantidade, setQuantidade] = useState(linha.quantidade)
  return (
    <li>
      <span>
        {linha.quantidade}× {linha.nome}
      </span>
      {acao && (
        <span className={estilo.quantos}>
          {linha.quantidade > 1 && (
            <span className="ds-campo">
              <input
                type="number"
                min={1}
                max={linha.quantidade}
                value={quantidade}
                aria-label={`Quantos de ${linha.nome}`}
                onChange={(e) => setQuantidade(Number(e.target.value))}
              />
            </span>
          )}
          <button
            type="button"
            className="ds-botao ds-botao--contorno ds-botao--pequeno"
            aria-label={`${acao} ${linha.nome}`}
            disabled={ocupado || quantidade < 1 || quantidade > linha.quantidade}
            onClick={() => aoAgir(quantidade)}
          >
            {acao}
          </button>
        </span>
      )}
    </li>
  )
}

type Moedas = { titulo: string; botao: string; ocupado: boolean; mandar: (moedas: Bolsa) => Promise<boolean> }

function MexerNasMoedas({ titulo, botao, ocupado, mandar }: Moedas) {
  const [aberto, setAberto] = useState(false)
  const [moedas, setMoedas] = useState<Bolsa>(SEM_MOEDAS)
  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    if (await mandar(moedas)) setMoedas(SEM_MOEDAS)
  }
  return (
    <details onToggle={(e) => setAberto(e.currentTarget.open)}>
      <summary className={estilo.abrir}>{titulo}</summary>
      {/* Fechado, não existe: a página já tem outros campos "Ouro" e "Prata" */}
      {aberto && (
        <form className={folha.formulario} onSubmit={(e) => void enviar(e)}>
          <CamposDeMoedas valor={moedas} aoMudar={setMoedas} />
          <button className="ds-botao ds-botao--contorno" disabled={ocupado || !temMoedas(moedas)}>
            {botao}
          </button>
        </form>
      )}
    </details>
  )
}

type Meu = { comigo: NonNullable<Bau['comigo']>; ocupado: boolean; mandar: (pedido: PedidoDoBau) => Promise<boolean> }

function Guardar({ comigo, ocupado, mandar }: Meu) {
  return (
    <>
      {comigo.itens.length > 0 && (
        <details>
          <summary className={estilo.abrir}>Guardar itens de {comigo.nome}</summary>
          <ul className={estilo.itens} aria-label={`Itens de ${comigo.nome}`}>
            {comigo.itens.map((i) => (
              <LinhaComQuantidade
                key={`${i.codigo}-${i.quantidade}`}
                linha={i}
                acao="Guardar"
                ocupado={ocupado}
                aoAgir={(quantidade) => void mandar({ itens: [{ codigo: i.codigo, quantidade }] })}
              />
            ))}
          </ul>
        </details>
      )}
      {temMoedas(comigo.bolsa) && (
        <MexerNasMoedas titulo={`Guardar moedas (${comigo.nome} tem ${bolsaEscrita(comigo.bolsa)})`} botao="Guardar" ocupado={ocupado} mandar={mandar} />
      )}
    </>
  )
}
