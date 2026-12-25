import { useRef, useState } from 'react'
import { nivel as api } from '../../api/fly'
import type { Ficha, Nivel, Personagem, ProximoNivel } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { formatarNumero } from '../../util/formato'
import { useAcao, useCarregar } from '../../util/usarDados'
import estilo from './Hud.module.css'
import secoes from './Secoes.module.css'
import { SubirDeNivel } from './SubirDeNivel'

type Props = {
  personagem: Personagem
  atributos: Ficha['atributos']
  proximoNivel: ProximoNivel | null
  /** Depois de subir ou desfazer: quase tudo na ficha mudou. */
  aoMudar: () => void
}

/** Embaixo do nome: subir de nível, a experiência e desfazer o último nível. */
export function NivelDoPersonagem({ personagem, atributos, proximoNivel, aoMudar }: Props) {
  const nivel = useCarregar(() => api.ver(personagem.id), `nivel-${personagem.id}-${personagem.nivel}`)
  const { dados } = nivel

  return (
    <div className={estilo.nivel}>
      {proximoNivel && dados && dados.opcoes.length > 0 && (
        <SubirDeNivel
          // Outro nível é outra pergunta: nada do que foi marcado antes continua
          key={dados.nivel}
          personagem={personagem}
          nivel={dados}
          atributos={atributos}
          antesDeAbrir={nivel.recarregar}
          aoSubir={aoMudar}
        />
      )}
      {dados && <Experiencia id={personagem.id} nivel={dados} trocar={nivel.trocar} aoDesfazer={aoMudar} />}
      <Erro erro={nivel.erro ?? null} />
      <p className={estilo.ganhos}>
        {!proximoNivel
          ? 'Nível máximo. Não há mais para onde subir.'
          : `No nível ${proximoNivel.nivel}${personagem.classes.length > 1 ? `, em ${personagem.classe.nome}` : ''}: ${
              proximoNivel.ganhos.length ? proximoNivel.ganhos.join(', ') : 'mais pontos de vida'
            }.`}
      </p>
    </div>
  )
}

function Experiencia(props: { id: number; nivel: Nivel; trocar: (n: Nivel) => void; aoDesfazer: () => void }) {
  const { id, nivel, trocar } = props
  const dialogo = useRef<HTMLDialogElement>(null)
  const acao = useAcao()
  const [ganho, setGanho] = useState('')
  const porXp = nivel.avanco === 'XP'
  const quanto = Number(ganho)

  async function mudar(pedido: () => Promise<Nivel>) {
    const novo = await acao.executar(pedido)
    if (novo) trocar(novo)
    return novo
  }

  async function desfazer() {
    if (!window.confirm(
      `Desfazer o nível ${nivel.nivel}? Voltam as classes, os atributos, as perícias, os talentos, as escolhas e as magias de antes dele.`,
    )) return
    if (!(await mudar(() => api.desfazer(id)))) return
    dialogo.current?.close()
    props.aoDesfazer()
  }

  return (
    <>
      <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => dialogo.current?.showModal()}>
        {porXp
          ? `${formatarNumero(nivel.xp)}${nivel.xpDoProximo === null ? '' : ` de ${formatarNumero(nivel.xpDoProximo)}`} XP`
          : 'XP e nível'}
      </button>
      <dialog ref={dialogo} aria-labelledby="titulo-xp">
        <div className={secoes.secao}>
          <h2 id="titulo-xp">Experiência e nível</h2>
          <fieldset className={secoes.secao}>
            <legend>
              <strong>Como este personagem sobe</strong>
            </legend>
            <label>
              <input type="radio" name="avanco" checked={!porXp} disabled={acao.ocupado} onChange={() => void mudar(() => api.mudarAvanco(id, 'MARCOS'))} />{' '}
              Por marcos: quando o mestre disser
            </label>
            <label>
              <input type="radio" name="avanco" checked={porXp} disabled={acao.ocupado} onChange={() => void mudar(() => api.mudarAvanco(id, 'XP'))} />{' '}
              Por experiência (XP)
            </label>
          </fieldset>

          {porXp && (
            <form
              className={secoes.linhaDeFormulario}
              onSubmit={(e) => {
                e.preventDefault()
                void mudar(() => api.ganharXp(id, quanto)).then((novo) => novo && setGanho(''))
              }}
            >
              <label className="campo">
                <span>
                  Tem {formatarNumero(nivel.xp)} XP
                  {nivel.xpDoProximo !== null && ` de ${formatarNumero(nivel.xpDoProximo)}`}. Somar (negativo tira)
                </span>
                <input type="number" step={1} value={ganho} onChange={(e) => setGanho(e.target.value)} />
              </label>
              <button className="botao" disabled={acao.ocupado || !Number.isInteger(quanto) || quanto === 0}>
                Somar XP
              </button>
            </form>
          )}

          {nivel.nivel > 1 && (
            <div className={secoes.secao}>
              <strong>Subiu por engano?</strong>
              {nivel.podeDesfazer ? (
                <div>
                  <button type="button" className="botao botao-contorno" disabled={acao.ocupado} onClick={() => void desfazer()}>
                    Desfazer o nível {nivel.nivel}
                  </button>
                </div>
              ) : (
                <p className="discreto">O nível {nivel.nivel} é de antes de o FlyRPG guardar como o personagem estava: não dá para desfazer.</p>
              )}
            </div>
          )}

          <Erro erro={acao.erro} />
          <div className={secoes.acoes}>
            <button type="button" className="botao botao-contorno" onClick={() => dialogo.current?.close()}>
              Fechar
            </button>
          </div>
        </div>
      </dialog>
    </>
  )
}
