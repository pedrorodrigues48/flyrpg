import { useLayoutEffect, useState, type ReactNode } from 'react'
import { useParams } from 'react-router'
import {
  ataques as apiDosAtaques, caracteristicas as apiDasCaracteristicas, estado as apiDoEstado, inventario as apiDoInventario,
  magias as apiDeMagias, personagens, saberes as apiDosSaberes,
} from '../../api/fly'
import type { Bonus, Magias, Pericia } from '../../api/tipos'
import { resistenciasEscritas } from '../../componentes/conteudo/efeitos'
import { TextoRico } from '../../componentes/TextoRico'
import { BotaoDeModo } from '../../componentes/BotaoDeModo'
import { Carregando } from '../../componentes/Carregando'
import { OuDeOutroSistema } from '../../sistemas/OuDeOutroSistema'
import { Link } from '../../sistemas/navegacao'
import { ATRIBUTOS, classesENivel, danoEscrito, infoDoAtributo, metros, MOEDAS, PERICIAS, sinal } from '../../util/formato'
import { useCarregar } from '../../util/usarDados'
import estilo from './FichaDeImpressao.module.css'

const PERICIAS_EM_ORDEM = (Object.keys(PERICIAS) as Pericia[]).sort((a, b) => PERICIAS[a].nome.localeCompare(PERICIAS[b].nome, 'pt'))

/** Cada classe que conjura tem a própria lista; quem não conjura responde com erro, e a parte não aparece. */
async function todasAsMagias(id: number): Promise<Magias[]> {
  const primeira = await apiDeMagias.ver(id).catch(() => null)
  if (!primeira) return []
  const outras = primeira.classes.filter((c) => c.codigo !== primeira.classe)
  return [primeira, ...(await Promise.all(outras.map((c) => apiDeMagias.ver(id, c.codigo))))]
}

async function carregar(id: number) {
  const [ficha, estado, ataques, inventario, caracteristicas, saberes, magias] = await Promise.all([
    personagens.ficha(id), apiDoEstado.ver(id), apiDosAtaques.ver(id), apiDoInventario.ver(id, 'KG', false),
    apiDasCaracteristicas.ver(id), apiDosSaberes.ver(id), todasAsMagias(id),
  ])
  return { ...ficha, estado, ataques, inventario, caracteristicas, saberes, magias }
}

/** A ficha em folhas A4. Quem faz o PDF é o próprio navegador, na janela de imprimir. */
export function FichaDeImpressao() {
  const id = Number(useParams().id)
  const dados = useCarregar(() => carregar(id), `impressao-${id}`)
  const [comTextos, setComTextos] = useState(false)
  const nome = dados.dados?.personagem.nome

  // O navegador usa o título da página como nome do arquivo
  useLayoutEffect(() => {
    if (!nome) return
    const antes = document.title
    document.title = `${nome} - ficha`
    return () => {
      document.title = antes
    }
  }, [nome])

  if (!dados.dados) return dados.erro ? <OuDeOutroSistema id={id} erro={dados.erro} /> : <Carregando />
  const { personagem, ficha, estado, ataques, inventario, caracteristicas, saberes, magias } = dados.dados
  const todas = [...caracteristicas.classes.flatMap((c) => c.caracteristicas), ...caracteristicas.talentos, ...caracteristicas.daOrigem]
  const subclasses = caracteristicas.classes.flatMap((c) => (c.subclasse ? [c.subclasse.nome] : []))
  const moedas = MOEDAS.filter((m) => inventario.bolsa[m.chave] > 0)

  return (
    <div className={estilo.tela}>
      <div className={estilo.barra}>
        <Link to={`/personagens/${id}`}>Voltar à ficha</Link>
        <BotaoDeModo />
        <label className={estilo.opcao}>
          <input type="checkbox" checked={comTextos} onChange={(e) => setComTextos(e.target.checked)} />
          Com os textos das características e das magias
        </label>
        <button type="button" className="ds-botao" onClick={() => window.print()}>
          Salvar em PDF ou imprimir
        </button>
        <p>Na janela que abrir, escolha “Salvar como PDF” no lugar da impressora.</p>
      </div>

      <article className={`ds-folha ${estilo.folha}`}>
        <header className={estilo.cabecalho}>
          <h1>{personagem.nome}</h1>
          <p>
            {personagem.raca.nome}, {classesENivel(personagem)}
            {subclasses.length > 0 && ` (${subclasses.join(', ')})`}, antecedente {personagem.antecedente.nome.toLowerCase()}
          </p>
        </header>

        <dl className={estilo.vitais}>
          <Numero nome="Classe de Armadura" valor={ficha.classeDeArmadura} />
          <Numero nome="PV máximo" valor={estado.pv.maximo} />
          {/* Em branco para escrever a lápis durante o jogo */}
          <Numero nome="PV atual" valor="" />
          <Numero nome="Iniciativa" valor={sinal(ficha.iniciativa)} />
          <Numero nome="Deslocamento" valor={metros(ficha.deslocamento)} />
          <Numero nome="Proficiência" valor={sinal(ficha.bonusDeProficiencia)} />
          <Numero nome="Percepção passiva" valor={ficha.percepcaoPassiva} />
          <Numero nome="Dados de vida" valor={estado.dadosDeVida.map((d) => `${d.total}d${d.faces}`).join(' + ')} />
        </dl>

        <dl className={estilo.atributos}>
          {ATRIBUTOS.map((a) => (
            <Numero key={a.codigo} nome={a.nome} valor={sinal(ficha.atributos[a.codigo].modificador)} nota={ficha.atributos[a.codigo].valor} />
          ))}
        </dl>

        <div className={estilo.colunas}>
          <div>
            <Parte titulo="Salvaguardas">
              <ul className={estilo.bonus}>
                {ATRIBUTOS.map((a) => (
                  <LinhaDeBonus key={a.codigo} nome={a.nome} bonus={ficha.salvaguardas[a.codigo]} />
                ))}
              </ul>
            </Parte>
            <Parte titulo="Perícias">
              <ul className={estilo.bonus}>
                {PERICIAS_EM_ORDEM.map((p) => (
                  <LinhaDeBonus key={p} nome={PERICIAS[p].nome} sigla={infoDoAtributo(PERICIAS[p].atributo).sigla} bonus={ficha.pericias[p]} />
                ))}
              </ul>
              <p className={estilo.nota}>● proficiente, ◆ especialista</p>
            </Parte>
          </div>

          <div>
            <Parte titulo={ataques.porAcao > 1 ? `Ataques (${ataques.porAcao} por ação)` : 'Ataques'}>
              <table className={estilo.tabela}>
                <thead>
                  <tr>
                    <th>Arma</th>
                    <th>Acerto</th>
                    <th>Dano</th>
                  </tr>
                </thead>
                <tbody>
                  {ataques.ataques.flatMap((a) =>
                    a.formas.map((f) => (
                      <tr key={a.codigo + f.jeito}>
                        <td>
                          {a.nome}
                          {f.jeito === 'ARREMESSO' && ' (arremesso)'}
                          {f.jeito === 'DUAS_MAOS' && a.formas.length > 1 && ' (duas mãos)'}
                        </td>
                        <td>{sinal(f.bonus)}</td>
                        <td>{f.dano ? danoEscrito(f.dano, f.tipoDeDano) : '-'}</td>
                      </tr>
                    )),
                  )}
                </tbody>
              </table>
            </Parte>

            <Parte titulo="Características">
              <ul className={estilo.corrida}>
                {todas.map((c) => (
                  <li key={c.chave}>
                    {c.nome}
                    {c.contadores.map((u) => (
                      <Usos key={u.chave} total={u.total} />
                    ))}
                    {c.escolha && c.escolha.escolhidas.length > 0 && `: ${c.escolha.escolhidas.map((e) => e.nome).join(', ')}`}
                  </li>
                ))}
              </ul>
            </Parte>

            <Parte titulo="Idiomas e ferramentas">
              <p>
                {[...saberes.idiomas, ...saberes.ferramentas].map((s) => s.nome).join(', ') || 'Nenhum'}.
                {ficha.resistencias.length > 0 && ` Resistência a ${resistenciasEscritas(ficha.resistencias)}.`}
              </p>
            </Parte>

            <Parte titulo={`Inventário (${inventario.peso.texto})`}>
              <p>
                {inventario.itens.map((i) => `${i.nome}${i.quantidade > 1 ? ` ×${i.quantidade}` : ''}${i.sintonizado ? ' (sintonizado)' : ''}`).join(', ') ||
                  'Vazio'}
                .
              </p>
              <p>Moedas: {moedas.map((m) => `${inventario.bolsa[m.chave]} ${m.chave.toUpperCase()}`).join(', ') || 'nenhuma'}.</p>
            </Parte>
          </div>
        </div>

        {magias.map((m) => (
          <MagiasDaClasse key={m.classe} magias={m} comNome={magias.length > 1} comTextos={comTextos} />
        ))}

        {comTextos && (
          <Parte titulo="As características por extenso">
            <div className={estilo.textos}>
              {todas.map((c) => (
                <section key={c.chave}>
                  <h3>{c.nome}</h3>
                  <TextoRico texto={c.descricao} />
                  {c.escolha?.escolhidas.filter((e) => e.descricao).map((e) => (
                    <div key={e.codigo}>
                      <h4>{e.nome}</h4>
                      <TextoRico texto={e.descricao} />
                    </div>
                  ))}
                </section>
              ))}
            </div>
          </Parte>
        )}

        <footer className={estilo.rodape}>
          Regras do SRD 5.1 da Wizards of the Coast, sob a licença CC-BY 4.0. Feito no FlyRPG.
        </footer>
      </article>
    </div>
  )
}

function MagiasDaClasse({ magias, comNome, comTextos }: { magias: Magias; comNome: boolean; comTextos: boolean }) {
  const classe = magias.classes.find((c) => c.codigo === magias.classe)?.nome
  const espacos = [...magias.espacos, ...(magias.pacto ? [magias.pacto] : [])]
  const lista = [...magias.truques, ...magias.sempre, ...magias.magias].sort((a, b) => a.circulo - b.circulo || a.nome.localeCompare(b.nome, 'pt'))
  return (
    <Parte titulo={comNome ? `Magias de ${classe}` : 'Magias'}>
      <p>
        CD {magias.cd}, ataque {sinal(magias.bonusDeAtaque)}, {infoDoAtributo(magias.atributo).nome}. Espaços:{' '}
        {espacos.length === 0 && 'nenhum ainda'}
        {espacos.map((e, i) => (
          <span key={i}>
            {e.circulo}º <Caixas quantas={e.maximo} />{' '}
          </span>
        ))}
      </p>
      <table className={estilo.tabela}>
        <thead>
          <tr>
            <th>Magia</th>
            <th>Círculo</th>
            <th>Tempo</th>
            <th>Alcance</th>
            <th>Duração</th>
            <th>Comp.</th>
          </tr>
        </thead>
        <tbody>
          {lista.map((m) => (
            <tr key={m.codigo}>
              <td>
                {m.nome}
                {m.ritual && ' (ritual)'}
              </td>
              <td>{m.circulo === 0 ? 'Truque' : `${m.circulo}º`}</td>
              <td>{m.tempo}</td>
              <td>{m.alcance}</td>
              <td>{m.duracao}</td>
              <td>{m.componentes}</td>
            </tr>
          ))}
        </tbody>
      </table>
      {comTextos && (
        <div className={estilo.textos}>
          {lista.map((m) => (
            <section key={m.codigo}>
              <h3>{m.nome}</h3>
              <TextoRico texto={m.descricao ?? ''} />
            </section>
          ))}
        </div>
      )}
    </Parte>
  )
}

/** Quadradinhos para marcar a lápis; muitos pontos ficam em número. */
function Usos({ total }: { total: number | null }) {
  if (total === null) return null
  return total > 6 ? <> ({total} pontos)</> : <Caixas quantas={total} />
}

function Caixas({ quantas }: { quantas: number }) {
  return (
    <span className={estilo.caixas} role="img" aria-label={`${quantas} para marcar`}>
      {Array.from({ length: quantas }, (_, i) => (
        <span key={i} />
      ))}
    </span>
  )
}

function Parte({ titulo, children }: { titulo: string; children: ReactNode }) {
  return (
    <section className={estilo.parte} aria-label={titulo}>
      <h2>{titulo}</h2>
      {children}
    </section>
  )
}

function Numero({ nome, valor, nota }: { nome: string; valor: string | number; nota?: number }) {
  return (
    <div>
      <dt>{nome}</dt>
      <dd>
        {valor}
        {nota !== undefined && <span>{nota}</span>}
      </dd>
    </div>
  )
}

function LinhaDeBonus({ nome, sigla, bonus }: { nome: string; sigla?: string; bonus: Bonus }) {
  return (
    <li>
      <span aria-hidden="true">{bonus.especialista ? '◆' : bonus.proficiente ? '●' : '○'}</span>
      <span>
        {nome}
        {sigla && <small> {sigla}</small>}
      </span>
      <strong>{sinal(bonus.valor)}</strong>
    </li>
  )
}
