import type { Estado, FichaCompleta, Magias } from '../../api/tipos'
import { metros, sinal } from '../../util/formato'
import estilo from './Hud.module.css'

/** Mais que isso de pedaços fica miúdo demais: a barra passa a contar em proporção. */
const PEDACOS_NO_MAXIMO = 30

type Props = { ficha: FichaCompleta; estado: Estado | undefined; magias: Magias | undefined }

/** O topo da ficha como o HUD de um jogo: tudo que se conta vira medidor. */
export function Hud({ ficha: { personagem, ficha }, estado, magias }: Props) {
  const pv = estado?.pv
  const atual = pv?.atual ?? personagem.pvAtual
  const espacos = magias?.espacos ?? []
  const caido = pv?.caido && !pv.morto

  return (
    <header className={estilo.hud}>
      <div className={estilo.painel}>
        <div className={estilo.identidade}>
          <h1 className={estilo.nome}>{personagem.nome}</h1>
          <p className={estilo.quem}>
            {personagem.raca.nome}, {personagem.classe.nome.toLowerCase()} de nível {personagem.nivel}. Antecedente{' '}
            {personagem.antecedente.nome.toLowerCase()}.
          </p>
        </div>

        <dl className={estilo.medidores}>
          <div className={estilo.medidor} data-assunto="vida" data-caido={pv?.caido || pv?.morto || undefined}>
            <dt>Pontos de vida</dt>
            <dd className={estilo.pedacos}>
              <BarraDePedacos atual={atual} maximo={ficha.pvMaximo} />
            </dd>
            <dd className={`numero ${estilo.valor}`}>
              {atual}/{ficha.pvMaximo}
              {pv && pv.temporarios > 0 && (
                <span className={estilo.temporarios}>
                  {' '}+{pv.temporarios}
                  <span className="so-leitor"> temporários</span>
                </span>
              )}
            </dd>
            {(pv?.morto || caido) && (
              <dd className={estilo.situacao}>{pv?.morto ? 'Morto' : pv?.estavel ? 'Caído, estável' : 'Caído'}</dd>
            )}
          </div>

          {caido && pv && !pv.estavel && (
            <div className={estilo.medidor} data-assunto="morte">
              <dt>Contra a morte</dt>
              <dd className={estilo.pontos}>
                <Pontos total={3} cheios={pv.sucessosContraMorte} rotulo="sucessos" />
                <Pontos total={3} cheios={pv.falhasContraMorte} rotulo="falhas" perigo />
              </dd>
              <dd className={`numero ${estilo.valor}`}>
                {pv.sucessosContraMorte}/{pv.falhasContraMorte}
              </dd>
            </div>
          )}

          {espacos.length > 0 && (
            <div className={estilo.medidor} data-assunto="magia">
              <dt>Espaços de magia{magias?.dePacto ? ' (pacto)' : ''}</dt>
              <dd className={estilo.gemas}>
                {espacos.map((e) => (
                  <span key={e.circulo} className={estilo.circulo}>
                    <span className={estilo.rotuloDoCirculo}>{e.circulo}º</span>
                    {Array.from({ length: e.maximo }, (_, i) => (
                      <span key={i} className={estilo.gema} data-gasta={i >= e.disponiveis || undefined} aria-hidden="true" />
                    ))}
                  </span>
                ))}
              </dd>
              <dd className={`numero ${estilo.valor}`}>
                {espacos.reduce((soma, e) => soma + e.disponiveis, 0)}/{espacos.reduce((soma, e) => soma + e.maximo, 0)}
              </dd>
            </div>
          )}

          {estado && (
            <div className={estilo.medidor} data-assunto="dados-de-vida">
              <dt>Dados de vida</dt>
              <dd className={estilo.pontos}>
                <Pontos total={estado.dadosDeVida.total} cheios={estado.dadosDeVida.disponiveis} rotulo="disponíveis" />
              </dd>
              <dd className={`numero ${estilo.valor}`}>
                {estado.dadosDeVida.disponiveis}d{estado.dadosDeVida.faces}
              </dd>
            </div>
          )}
        </dl>
      </div>

      <dl className={estilo.numeros}>
        <div>
          <dt>Classe de Armadura</dt>
          <dd className="numero">{ficha.classeDeArmadura}</dd>
        </div>
        <div>
          <dt>Iniciativa</dt>
          <dd className="numero">{sinal(ficha.iniciativa)}</dd>
        </div>
        <div>
          <dt>Deslocamento</dt>
          <dd className="numero">{metros(estado?.deslocamento ?? ficha.deslocamento)}</dd>
        </div>
        <div>
          <dt>Proficiência</dt>
          <dd className="numero">{sinal(ficha.bonusDeProficiencia)}</dd>
        </div>
        <div>
          <dt>Percepção passiva</dt>
          <dd className="numero">{ficha.percepcaoPassiva}</dd>
        </div>
      </dl>

      {estado && (estado.condicoes.length > 0 || estado.exaustao > 0) && (
        <p className={estilo.condicoes}>
          {estado.condicoes.map((c) => (
            <span key={c.codigo} className={estilo.etiqueta}>
              {c.nome}
            </span>
          ))}
          {estado.exaustao > 0 && <span className={estilo.etiqueta}>Exaustão {estado.exaustao}</span>}
        </p>
      )}
    </header>
  )
}

/** A barra de PV em pedaços; acima de 30 PV cada pedaço vale mais de um. */
function BarraDePedacos({ atual, maximo }: { atual: number; maximo: number }) {
  const pedacos = Math.max(1, Math.min(maximo, PEDACOS_NO_MAXIMO))
  const acesos = maximo > 0 ? Math.ceil((Math.max(0, atual) / maximo) * pedacos) : 0
  return (
    <span className={estilo.barra} style={{ gridTemplateColumns: `repeat(${pedacos}, 1fr)` }} aria-hidden="true">
      {Array.from({ length: pedacos }, (_, i) => (
        <span key={i} data-aceso={i < acesos || undefined} />
      ))}
    </span>
  )
}

function Pontos(props: { total: number; cheios: number; rotulo: string; perigo?: boolean }) {
  return (
    <span className={estilo.grupoDePontos} data-perigo={props.perigo || undefined}>
      <span className="so-leitor">
        {props.cheios} {props.rotulo} de {props.total}
      </span>
      {Array.from({ length: props.total }, (_, i) => (
        <span key={i} className={estilo.ponto} data-cheio={i < props.cheios || undefined} aria-hidden="true" />
      ))}
    </span>
  )
}
