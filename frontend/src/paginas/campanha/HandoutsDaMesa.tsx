import { useRef, useState, type FormEvent } from 'react'
import { handouts } from '../../api/fly'
import type { Handout, Sistema } from '../../api/tipos'
import { Carta } from '../../componentes/Carta'
import { Erro } from '../../componentes/Erro'
import { useAoVivo } from '../../mesa/contextoDaMesa'
import { abrirCarta, useCartasAbertas } from '../../util/cartasAbertas'
import { reduzirImagem } from '../../util/imagem'
import { useAcao, useCarregar } from '../../util/usarDados'
import folha from './Campanha.module.css'
import { ConteudoDoHandout } from './ConteudoDoHandout'
import estilo from './HandoutsDaMesa.module.css'

const LADO_MAXIMO = 1024

type Props = { campanhaId: number; sistema: Sistema; souMestre: boolean }

/** Cartas, pistas e imagens: o mestre prepara e revela; a mesa vê na hora o que foi revelado. */
export function HandoutsDaMesa({ campanhaId, sistema, souMestre }: Props) {
  const lista = useCarregar(() => handouts.listar(campanhaId), `handouts-${campanhaId}`)
  const acao = useAcao()
  useAoVivo(['handout', 'reconectou'], lista.recarregar)

  const [titulo, setTitulo] = useState('')
  const [texto, setTexto] = useState('')
  const [arquivo, setArquivo] = useState<File | null>(null)
  const seletor = useRef<HTMLInputElement>(null)

  async function criar(evento: FormEvent) {
    evento.preventDefault()
    const feito = await acao.executar(async () => {
      const novo = await handouts.criar(campanhaId, titulo.trim(), texto)
      if (arquivo) await handouts.trocarImagem(campanhaId, novo.id, await reduzirImagem(arquivo, LADO_MAXIMO))
      return novo
    })
    if (feito) {
      setTitulo('')
      setTexto('')
      setArquivo(null)
      if (seletor.current) seletor.current.value = ''
      lista.recarregar()
    }
  }

  async function mudar(chamada: () => Promise<unknown>) {
    await acao.executar(chamada)
    lista.recarregar()
  }

  const itens = lista.dados ?? []
  if (!souMestre && itens.length === 0 && !lista.erro) return null

  return (
    <section className={`ds-folha ${folha.folha}`} aria-labelledby="handouts">
      <h2 id="handouts" className="ds-titulo">
        Handouts
      </h2>
      <Erro erro={acao.erro ?? lista.erro ?? null} />

      {souMestre && (
        <form className={estilo.formulario} onSubmit={(e) => void criar(e)}>
          <label className="ds-campo">
            <span>Título</span>
            <input value={titulo} onChange={(e) => setTitulo(e.target.value)} required maxLength={120} />
          </label>
          <label className="ds-campo">
            <span>Imagem (opcional)</span>
            <input
              ref={seletor}
              type="file"
              accept="image/png,image/jpeg,image/webp"
              onChange={(e) => setArquivo(e.target.files?.[0] ?? null)}
            />
          </label>
          <label className={`ds-campo ${estilo.texto}`}>
            <span>Texto</span>
            <textarea value={texto} onChange={(e) => setTexto(e.target.value)} rows={3} maxLength={10000} />
          </label>
          <button className="ds-botao" disabled={acao.ocupado || !titulo.trim()}>
            Criar handout
          </button>
        </form>
      )}

      {souMestre && itens.length === 0 && <p>Nenhum handout ainda. Crie uma carta ou pista e revele quando for a hora.</p>}
      {souMestre ? (
      <ul className={estilo.lista}>
        {itens.map((h) => (
          <li key={h.id} className={`${estilo.item} ${h.revelado ? estilo.revelado : ''}`}>
            <div className={estilo.cabecalho}>
              <h3>{h.titulo}</h3>
              <span className={estilo.botoes}>
                  <span className="ds-etiqueta">{h.revelado ? 'Revelado' : 'Escondido'}</span>
                  {h.revelado ? (
                    <button
                      className="ds-botao ds-botao--contorno ds-botao--pequeno"
                      onClick={() => void mudar(() => handouts.esconder(campanhaId, h.id))}
                    >
                      Esconder
                    </button>
                  ) : (
                    <button className="ds-botao ds-botao--pequeno" onClick={() => void mudar(() => handouts.revelar(campanhaId, h.id))}>
                      Revelar
                    </button>
                  )}
                  <button
                    className="ds-botao ds-botao--contorno ds-botao--pequeno"
                    onClick={() => {
                      if (window.confirm(`Apagar o handout "${h.titulo}"?`)) void mudar(() => handouts.apagar(campanhaId, h.id))
                    }}
                  >
                    Apagar
                  </button>
              </span>
            </div>
            <ConteudoDoHandout campanhaId={campanhaId} handout={h} />
          </li>
        ))}
      </ul>
      ) : (
        <CartasDoJogador campanhaId={campanhaId} sistema={sistema} cartas={itens} />
      )}
    </section>
  )
}

/** Cada handout chega lacrado; a pessoa abre quando quiser, e ele fica aberto neste aparelho. */
function CartasDoJogador({ campanhaId, sistema, cartas }: { campanhaId: number; sistema: Sistema; cartas: Handout[] }) {
  const abertas = useCartasAbertas()
  const [aberta, setAberta] = useState<number | null>(null)
  return (
    <ul className={estilo.cartas}>
      {cartas.map((h) => (
        <li key={h.id} className={abertas.includes(h.id) ? estilo.aberta : undefined} data-agora={h.id === aberta || undefined}>
          {abertas.includes(h.id) ? (
            <>
              {/* O botão do lacre some: quem usa teclado segue do título da carta */}
              <h3 tabIndex={-1} ref={h.id === aberta ? (titulo) => titulo?.focus() : undefined}>
                {h.titulo}
              </h3>
              <ConteudoDoHandout campanhaId={campanhaId} handout={h} />
            </>
          ) : (
            <Carta
              sistema={sistema}
              titulo={h.titulo}
              aoAbrir={() => {
                abrirCarta(h.id)
                setAberta(h.id)
              }}
            />
          )}
        </li>
      ))}
    </ul>
  )
}
