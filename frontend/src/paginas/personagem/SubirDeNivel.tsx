import { useRef, useState } from 'react'
import { nivel as api } from '../../api/fly'
import type { Atributo, Ficha, MetodoDePv, Nivel, OpcaoDeNivel, Referencia, SubidaDeNivel } from '../../api/tipos'
import { ListaComCriar } from '../../componentes/conteudo/ListaComCriar'
import { CAMPOS_DO_TALENTO, entradaDeTalento } from '../../componentes/conteudo/talentos'
import { efeitosEscritos } from '../../componentes/conteudo/efeitos'
import { Erro } from '../../componentes/Erro'
import { TextoRico } from '../../componentes/TextoRico'
import { ATRIBUTOS, infoDoAtributo, sinal } from '../../util/formato'
import { useAcao } from '../../util/usarDados'
import secoes from './Secoes.module.css'

type Props = {
  id: number
  nivel: Nivel
  atributos: Ficha['atributos']
  /** As opções dependem dos atributos, que podem ter mudado. */
  antesDeAbrir: () => void
  aoSubir: () => void
}

/** Em que classe, como ganhar PV e o que mais o nível pedir: perícia, aumento de atributo ou talento. */
export function SubirDeNivel({ id, nivel, atributos, antesDeAbrir, aoSubir }: Props) {
  const dialogo = useRef<HTMLDialogElement>(null)
  const acao = useAcao()
  const [metodo, setMetodo] = useState<MetodoDePv>('MEDIA')
  const [tipoDeAumento, setTipoDeAumento] = useState<'dois' | 'umEmCada' | 'talento'>('dois')
  const [primeiro, setPrimeiro] = useState<Atributo | ''>('')
  const [segundo, setSegundo] = useState<Atributo | ''>('')
  const [codigoDaClasse, setCodigoDaClasse] = useState(nivel.opcoes[0]!.codigo)
  const [pericias, setPericias] = useState<string[]>([])
  const [talento, setTalento] = useState<Referencia | null>(null)
  const [resultado, setResultado] = useState<SubidaDeNivel | null>(null)

  const classe = nivel.opcoes.find((o) => o.codigo === codigoDaClasse) ?? nivel.opcoes[0]!
  const proximo = nivel.nivel + 1
  const pedeAumento = classe.daAumentoDeAtributo
  const comTalento = pedeAumento && tipoDeAumento === 'talento'
  const aumento: Partial<Record<Atributo, number>> | undefined = !pedeAumento || comTalento
    ? undefined
    : tipoDeAumento === 'dois'
      ? primeiro
        ? { [primeiro]: 2 }
        : undefined
      : primeiro && segundo && primeiro !== segundo
        ? { [primeiro]: 1, [segundo]: 1 }
        : undefined
  const pronto = (comTalento ? talento !== null : !pedeAumento || aumento !== undefined) && pericias.length === classe.periciasAEscolher

  function abrir() {
    setResultado(null)
    acao.limparErro()
    antesDeAbrir()
    dialogo.current?.showModal()
  }

  // Fechar por aqui, pelo Esc ou pelo Cancelar cai no onClose do dialog, que recarrega a ficha se subiu.
  function fechar() {
    dialogo.current?.close()
  }

  async function subir() {
    const subida = await acao.executar(() => 
      api.subir(id, {
        metodoDePv: metodo, classe: classe.codigo, aumento, pericias,
        talento: comTalento ? talento!.codigo : undefined,
      }),
    )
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
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" disabled={!nivel.podeSubir} onClick={abrir}>
          Subir para o nível {proximo}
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
            <h2 id="titulo-subir">Subir para o nível {proximo}</h2>
            <EscolherClasse
              opcoes={nivel.opcoes}
              escolhida={classe}
              escolher={(codigo) => {
                setCodigoDaClasse(codigo)
                setPericias([])
              }}
            />
            {classe.ganhos.length > 0 && <p>A classe dá: {classe.ganhos.join(', ')}.</p>}
            {classe.periciasAEscolher > 0 && (
              <label className="campo">
                <span>Perícia de {classe.nome}</span>
                <select value={pericias[0] ?? ''} onChange={(e) => setPericias(e.target.value ? [e.target.value] : [])}>
                  <option value="">Escolha</option>
                  {classe.opcoesDePericia.map((p) => (
                    <option key={p.codigo} value={p.codigo}>
                      {p.nome}
                    </option>
                  ))}
                </select>
              </label>
            )}

            <fieldset className={secoes.secao}>
              <legend>
                <strong>Pontos de vida</strong>
              </legend>
              <label>
                <input type="radio" name="pv" checked={metodo === 'MEDIA'} onChange={() => setMetodo('MEDIA')} /> Pela
                média do dado de vida (d{classe.dadoDeVida}: {classe.dadoDeVida / 2 + 1})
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
                <label>
                  <input
                    type="radio"
                    name="aumento"
                    checked={tipoDeAumento === 'talento'}
                    onChange={() => setTipoDeAumento('talento')}
                  />{' '}
                  Um talento
                </label>
                {comTalento && <EscolherTalento escolhido={talento} escolher={setTalento} />}
                {!comTalento && <div className={secoes.linhaDeFormulario}>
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
                </div>}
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
                {acao.ocupado ? 'Subindo…' : `Subir para o nível ${proximo}`}
              </button>
            </div>
          </div>
        )}
      </dialog>
    </>
  )
}

function EscolherClasse(props: { opcoes: OpcaoDeNivel[]; escolhida: OpcaoDeNivel; escolher: (codigo: string) => void }) {
  const novas = props.opcoes.filter((o) => o.nova)
  return (
    <label className="campo">
      <span>Classe</span>
      <select value={props.escolhida.codigo} onChange={(e) => props.escolher(e.target.value)}>
        {props.opcoes
          .filter((o) => !o.nova)
          .map((o) => (
            <option key={o.codigo} value={o.codigo}>
              {o.nome}, {o.nivelNaClasse}º nível
            </option>
          ))}
        <optgroup label="Entrar em outra classe">
          {novas.map((o) => (
            <option key={o.codigo} value={o.codigo} disabled={o.motivos.length > 0}>
              {o.nome}
              {o.motivos.length > 0 && ` (${o.motivos.join('; ')})`}
            </option>
          ))}
        </optgroup>
      </select>
    </label>
  )
}

/** Os talentos do SRD, os meus e os das campanhas. Quem cria um já sai com ele escolhido. */
function EscolherTalento({ escolhido, escolher }: { escolhido: Referencia | null; escolher: (t: Referencia) => void }) {
  return (
    <div className={secoes.secao}>
      <p role="status">
        Talento: <strong>{escolhido?.nome ?? 'nenhum ainda'}</strong>
      </p>
      <ListaComCriar
        tipo="TALENTO"
        singular="talento"
        campos={CAMPOS_DO_TALENTO}
        entrada={entradaDeTalento}
        aoSalvar={(t) => escolher(t)}
        detalhe={(t) => (
          <>
            <TextoRico texto={t.dados.descricao} />
            {t.efeitos.length > 0 && <p>Na ficha: {efeitosEscritos(t.efeitos)}.</p>}
          </>
        )}
        acao={(t) => (
          <button type="button" className="ds-botao ds-botao--pequeno" disabled={t.codigo === escolhido?.codigo} onClick={() => escolher(t)}>
            {t.codigo === escolhido?.codigo ? 'Escolhido' : `Escolher ${t.nome}`}
          </button>
        )}
      />
    </div>
  )
}
