import { useRef, useState } from 'react'
import { useNavigate } from 'react-router'
import { personagens } from '../../api/fly'
import type { Bonus } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { useBandeja } from '../../dados/contexto'
import { ATRIBUTOS, PERICIAS, periciasDo, sinal } from '../../util/formato'
import { useAcao } from '../../util/usarDados'
import { useDoPersonagem } from './contexto'
import estilo from './Ficha.module.css'
import secoes from './Secoes.module.css'
import { SubirDeNivel } from './SubirDeNivel'

export function Ficha() {
  const { id, ficha: completa, recarregarFicha, recarregarEstado, recarregarMagias } = useDoPersonagem()
  const { ficha, personagem, proximoNivel } = completa
  const bandeja = useBandeja()

  function rolar(bonus: number, descricao: string) {
    void bandeja.rolar(`1d20${bonus < 0 ? '-' : '+'}${Math.abs(bonus)}`, descricao)
  }

  return (
    <div className={secoes.secao}>
      <p className="discreto">Clique num atributo, salvaguarda ou perícia para rolar o d20 com o bônus.</p>

      <div className={estilo.atributos}>
        {ATRIBUTOS.map((a) => {
          const valor = ficha.atributos[a.codigo]
          const salvaguarda = ficha.salvaguardas[a.codigo]
          return (
            <section key={a.codigo} className={estilo.atributo} aria-label={a.nome}>
              <button
                type="button"
                className={estilo.cabecaDoAtributo}
                onClick={() => rolar(valor.modificador, `Teste de ${a.nome}`)}
              >
                <span className={estilo.nomeDoAtributo}>{a.nome}</span>
                <span className={`numero ${estilo.modificador}`}>{sinal(valor.modificador)}</span>
                <span className={estilo.valor} title="Valor do atributo">
                  {valor.valor}
                </span>
              </button>
              <ul className={estilo.bonus}>
                <Linha nome="Salvaguarda" bonus={salvaguarda} aoRolar={() => rolar(salvaguarda.valor, `Salvaguarda de ${a.nome}`)} />
                {periciasDo(a.codigo).map((p) => (
                  <Linha
                    key={p}
                    nome={PERICIAS[p].nome}
                    bonus={ficha.pericias[p]}
                    aoRolar={() => rolar(ficha.pericias[p].valor, PERICIAS[p].nome)}
                  />
                ))}
              </ul>
            </section>
          )
        })}
      </div>

      {ficha.desvantagemEmFurtividade && (
        <p className="aviso">A armadura vestida dá desvantagem em Furtividade.</p>
      )}

      <div className={secoes.grade2}>
        <section className={`folha ${secoes.secao}`} aria-labelledby="titulo-nivel">
          <h2 id="titulo-nivel">Nível {personagem.nivel}</h2>
          {proximoNivel ? (
            <>
              <p>
                No nível {proximoNivel.nivel}:{' '}
                {proximoNivel.ganhos.length ? proximoNivel.ganhos.join(', ') : 'mais pontos de vida'}.
              </p>
              <SubirDeNivel
                id={id}
                proximoNivel={proximoNivel}
                atributos={ficha.atributos}
                aoSubir={() => {
                  recarregarFicha()
                  recarregarEstado()
                  recarregarMagias()
                }}
              />
            </>
          ) : (
            <p>Nível máximo. Não há mais para onde subir.</p>
          )}
        </section>
        <ApagarPersonagem id={id} nome={personagem.nome} />
      </div>
    </div>
  )
}

function Linha({ nome, bonus, aoRolar }: { nome: string; bonus: Bonus; aoRolar: () => void }) {
  return (
    <li>
      <button type="button" className={estilo.linha} onClick={aoRolar}>
        <span className={estilo.marca} aria-hidden="true" data-proficiente={bonus.proficiente || undefined} />
        <span className={`${estilo.nomeDaLinha} ${bonus.proficiente ? 'grifado' : ''}`}>
          {nome}
          {bonus.proficiente && <span className="so-leitor"> (proficiente)</span>}
          {bonus.especialista && <span className="discreto"> (especialista)</span>}
        </span>
        <span className={estilo.valorDoBonus}>{sinal(bonus.valor)}</span>
      </button>
    </li>
  )
}

function ApagarPersonagem({ id, nome }: { id: number; nome: string }) {
  const dialogo = useRef<HTMLDialogElement>(null)
  const navegar = useNavigate()
  const acao = useAcao()
  const [confirmacao, setConfirmacao] = useState('')

  async function apagar() {
    const ok = await acao.executar(async () => {
      await personagens.apagar(id)
      return true
    })
    if (ok) navegar('/', { replace: true })
  }

  return (
    <section className={`folha ${secoes.secao}`} aria-labelledby="titulo-apagar">
      <h2 id="titulo-apagar">Apagar</h2>
      <p className="discreto">Apaga a ficha, o inventário, as magias e o diário deste personagem. Não dá para desfazer.</p>
      <div>
        <button type="button" className="botao botao-perigo" onClick={() => dialogo.current?.showModal()}>
          Apagar {nome}
        </button>
      </div>
      <dialog ref={dialogo} aria-labelledby="titulo-confirmar-apagar">
        <form method="dialog" className={secoes.secao} onSubmit={(e) => e.preventDefault()}>
          <h2 id="titulo-confirmar-apagar">Apagar {nome}?</h2>
          <label className="campo">
            <span>Escreva o nome do personagem para confirmar</span>
            <input value={confirmacao} onChange={(e) => setConfirmacao(e.target.value)} autoComplete="off" />
          </label>
          <Erro erro={acao.erro} />
          <div className={secoes.acoes}>
            <button type="button" className="botao botao-contorno" onClick={() => dialogo.current?.close()}>
              Cancelar
            </button>
            <button
              type="button"
              className="botao botao-perigo"
              disabled={confirmacao.trim() !== nome || acao.ocupado}
              onClick={() => void apagar()}
            >
              Apagar para sempre
            </button>
          </div>
        </form>
      </dialog>
    </section>
  )
}
