import { useRef, useState } from 'react'
import { personagens } from '../../api/fly'
import type { Atributo, Ficha, MetodoDePv, ProximoNivel, SubidaDeNivel } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { ATRIBUTOS, infoDoAtributo, sinal } from '../../util/formato'
import { useAcao } from '../../util/usarDados'
import secoes from './Secoes.module.css'

type Props = {
  id: number
  proximoNivel: ProximoNivel
  atributos: Ficha['atributos']
  aoSubir: () => void
}

/** Pergunta como ganhar PV (e o aumento de atributo, se o nível der) e sobe o personagem. */
export function SubirDeNivel({ id, proximoNivel, atributos, aoSubir }: Props) {
  const dialogo = useRef<HTMLDialogElement>(null)
  const acao = useAcao()
  const [metodo, setMetodo] = useState<MetodoDePv>('MEDIA')
  const [tipoDeAumento, setTipoDeAumento] = useState<'dois' | 'umEmCada'>('dois')
  const [primeiro, setPrimeiro] = useState<Atributo | ''>('')
  const [segundo, setSegundo] = useState<Atributo | ''>('')
  const [resultado, setResultado] = useState<SubidaDeNivel | null>(null)

  const pedeAumento = proximoNivel.daAumentoDeAtributo
  const aumento: Partial<Record<Atributo, number>> | undefined = !pedeAumento
    ? undefined
    : tipoDeAumento === 'dois'
      ? primeiro
        ? { [primeiro]: 2 }
        : undefined
      : primeiro && segundo && primeiro !== segundo
        ? { [primeiro]: 1, [segundo]: 1 }
        : undefined
  const pronto = !pedeAumento || aumento !== undefined

  function abrir() {
    setResultado(null)
    acao.limparErro()
    dialogo.current?.showModal()
  }

  // Fechar por aqui, pelo Esc ou pelo Cancelar cai no onClose do dialog, que recarrega a ficha se subiu.
  function fechar() {
    dialogo.current?.close()
  }

  async function subir() {
    const subida = await acao.executar(() => personagens.subirDeNivel(id, metodo, aumento))
    if (subida) setResultado(subida)
  }

  const opcoes = ATRIBUTOS.map((a) => (
    <option key={a.codigo} value={a.codigo}>
      {a.nome} ({atributos[a.codigo].valor})
    </option>
  ))

  return (
    <>
      <div>
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={abrir}>
          Subir para o nível {proximoNivel.nivel}
        </button>
      </div>

      <dialog ref={dialogo} aria-labelledby="titulo-subir" onClose={() => resultado && aoSubir()}>
        {resultado ? (
          <div className={secoes.secao}>
            <h2 id="titulo-subir">Nível {resultado.nivel}</h2>
            <ul>
              <li>
                Ganhou <strong>{resultado.pvGanhos} PV</strong> ({resultado.pvDoDado} do dado de vida). O máximo foi de{' '}
                {resultado.pvMaximoAntes} para {resultado.pvMaximoDepois}.
              </li>
              {resultado.proficienciaSubiu && (
                <li>O bônus de proficiência subiu para {sinal(resultado.bonusDeProficiencia)}.</li>
              )}
              {resultado.ganhos.map((g) => (
                <li key={g}>{g}</li>
              ))}
            </ul>
            <div className={secoes.acoes}>
              <button type="button" className="botao" onClick={fechar}>
                Voltar para a ficha
              </button>
            </div>
          </div>
        ) : (
          <div className={secoes.secao}>
            <h2 id="titulo-subir">Subir para o nível {proximoNivel.nivel}</h2>
            {proximoNivel.ganhos.length > 0 && <p>A classe dá: {proximoNivel.ganhos.join(', ')}.</p>}

            <fieldset className={secoes.secao}>
              <legend>
                <strong>Pontos de vida</strong>
              </legend>
              <label>
                <input type="radio" name="pv" checked={metodo === 'MEDIA'} onChange={() => setMetodo('MEDIA')} /> Pela
                média do dado de vida (valor fixo)
              </label>
              <label>
                <input type="radio" name="pv" checked={metodo === 'ROLAGEM'} onChange={() => setMetodo('ROLAGEM')} /> Rolar
                o dado de vida
              </label>
            </fieldset>

            {pedeAumento && (
              <fieldset className={secoes.secao}>
                <legend>
                  <strong>Aumento de Valor de Atributo</strong>
                </legend>
                <label>
                  <input
                    type="radio"
                    name="aumento"
                    checked={tipoDeAumento === 'dois'}
                    onChange={() => setTipoDeAumento('dois')}
                  />{' '}
                  +2 em um atributo
                </label>
                <label>
                  <input
                    type="radio"
                    name="aumento"
                    checked={tipoDeAumento === 'umEmCada'}
                    onChange={() => setTipoDeAumento('umEmCada')}
                  />{' '}
                  +1 em dois atributos
                </label>
                <div className={secoes.linhaDeFormulario}>
                  <label className="campo">
                    <span>{tipoDeAumento === 'dois' ? 'Atributo' : 'Primeiro'}</span>
                    <select value={primeiro} onChange={(e) => setPrimeiro(e.target.value as Atributo)}>
                      <option value="">Escolha</option>
                      {opcoes}
                    </select>
                  </label>
                  {tipoDeAumento === 'umEmCada' && (
                    <label className="campo">
                      <span>Segundo</span>
                      <select value={segundo} onChange={(e) => setSegundo(e.target.value as Atributo)}>
                        <option value="">Escolha</option>
                        {opcoes}
                      </select>
                    </label>
                  )}
                </div>
                {tipoDeAumento === 'umEmCada' && primeiro && primeiro === segundo && (
                  <p className="discreto">
                    Para dar +2 em {infoDoAtributo(primeiro).nome}, escolha &quot;+2 em um atributo&quot;.
                  </p>
                )}
              </fieldset>
            )}

            <Erro erro={acao.erro} />
            <div className={secoes.acoes}>
              <button type="button" className="botao botao-contorno" onClick={() => dialogo.current?.close()}>
                Cancelar
              </button>
              <button type="button" className="botao" disabled={!pronto || acao.ocupado} onClick={() => void subir()}>
                {acao.ocupado ? 'Subindo…' : `Subir para o nível ${proximoNivel.nivel}`}
              </button>
            </div>
          </div>
        )}
      </dialog>
    </>
  )
}
