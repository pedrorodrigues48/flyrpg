import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { campanhas } from '../../api/fly'
import type { Campanha } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { temaDoSistema, useTema } from '../../tema/tema'
import { useAcao, useCarregar } from '../../util/usarDados'
import estilo from './Campanha.module.css'
import { CartaoNaMesa } from './CartaoNaMesa'
import { useAoVivo } from '../../mesa/contextoDaMesa'
import { NaMesaAgora } from '../../mesa/NaMesaAgora'
import { ProvedorDaMesa } from '../../mesa/ProvedorDaMesa'
import { EscudoDoMestre } from './EscudoDoMestre'
import { EscolhaDePersonagem } from './EscolhaDePersonagem'
import { SessoesDaMesa } from './SessoesDaMesa'
import { RastreadorDeIniciativa } from './RastreadorDeIniciativa'
import { NaUltimaSessao } from './NaUltimaSessao'
import { MapaDaMesa } from './MapaDaMesa'
import { AgendaDaMesa } from './AgendaDaMesa'
import { HandoutsDaMesa } from './HandoutsDaMesa'
import { ChatDaMesa } from './ChatDaMesa'
import { RolagensDaMesa } from './RolagensDaMesa'

export function PaginaDaCampanha() {
  const id = Number(useParams().id)
  const campanha = useCarregar(() => campanhas.ver(id), `campanha-${id}`)
  useTema(temaDoSistema(campanha.dados?.sistema))

  if (!campanha.dados) return campanha.erro ? <Erro erro={campanha.erro} /> : <Carregando />
  return (
    <ProvedorDaMesa campanhaId={campanha.dados.id}>
      <CampanhaAberta campanha={campanha.dados} trocar={campanha.trocar} recarregar={campanha.recarregar} />
    </ProvedorDaMesa>
  )
}

type Aberta = { campanha: Campanha; trocar: (c: Campanha) => void; recarregar: () => void }

function CampanhaAberta({ campanha, trocar, recarregar }: Aberta) {
  const navegar = useNavigate()
  const acao = useAcao()
  const souMestre = campanha.meuPapel === 'MESTRE'
  // O dano do combate muda o PV dos cartões
  useAoVivo(['combate', 'reconectou'], recarregar)

  const eu = campanha.membros.find((m) => m.souEu)
  const mestre = campanha.membros.find((m) => m.papel === 'MESTRE')
  const jogadores = campanha.membros.filter((m) => m.papel === 'JOGADOR')

  async function escolher(personagemId: number | null) {
    const nova = await acao.executar(() => campanhas.escolherPersonagem(campanha.id, personagemId))
    if (nova) trocar(nova)
  }

  async function tirar(membroId: number, pergunta: string, saindo: boolean) {
    if (!window.confirm(pergunta)) return
    const feito = await acao.executar(async () => {
      await campanhas.remover(campanha.id, membroId)
      return true
    })
    if (!feito) return
    if (saindo) navegar('/campanhas')
    else recarregar()
  }

  async function apagar() {
    if (!window.confirm(`Apagar a campanha "${campanha.nome}"? Sessões, wiki e encontros vão junto.`)) return
    const apagou = await acao.executar(async () => {
      await campanhas.apagar(campanha.id)
      return true
    })
    if (apagou) navegar('/campanhas')
  }

  return (
    <div className={estilo.pagina}>
      <div className={estilo.cabecalho}>
        <h1>{campanha.nome}</h1>
        <div className={estilo.acoes}>
          {souMestre && <span className="ds-etiqueta">Você mestra</span>}
          <Link to={`/campanhas/${campanha.id}/wiki`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
            Wiki
          </Link>
          <Link to={`/campanhas/${campanha.id}/calendario`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
            Calendário
          </Link>
          <Link to={`/campanhas/${campanha.id}/tesouros`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
            Tesouros e baú
          </Link>
          <Link to={`/campanhas/${campanha.id}/lojas`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
            Lojas
          </Link>
          {souMestre && (
            <>
              <Link to={`/campanhas/${campanha.id}/bestiario`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
                Bestiário
              </Link>
              <Link to={`/campanhas/${campanha.id}/encontros`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
                Encontros
              </Link>
              <LinkDoConteudo campanhaId={campanha.id} />
            </>
          )}
        </div>
      </div>
      {campanha.descricao && <p className={estilo.texto}>{campanha.descricao}</p>}
      <NaMesaAgora />
      <NaUltimaSessao campanhaId={campanha.id} />
      <Erro erro={acao.erro} />

      {souMestre ? (
        <EscudoDoMestre campanhaId={campanha.id} />
      ) : (
        <RastreadorDeIniciativa campanhaId={campanha.id} souMestre={false} emFolha />
      )}

      <section className={`ds-folha ${estilo.folha}`} aria-labelledby="mesa">
        <h2 id="mesa" className="ds-titulo">
          Quem está na mesa
        </h2>
        <p className="ds-rotulo">
          Mestre: {mestre?.nome}
          {souMestre && ' (você)'}
        </p>
        {jogadores.length === 0 ? (
          <p>Ainda não entrou nenhum jogador.{souMestre && ' Mande o link de convite para o grupo.'}</p>
        ) : (
          <ul className={estilo.cartoes}>
            {jogadores.map((m) => (
              <CartaoNaMesa key={m.id} campanhaId={campanha.id} sistema={campanha.sistema} membro={m}>
                {m.souEu && m.personagem && (
                  <Link to={`/personagens/${m.personagem.id}`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
                    Abrir ficha
                  </Link>
                )}
                {souMestre && (
                  <button
                    type="button"
                    className="ds-botao ds-botao--perigo ds-botao--pequeno"
                    onClick={() => void tirar(m.id, `Tirar ${m.nome} da campanha?`, false)}
                  >
                    Remover
                  </button>
                )}
              </CartaoNaMesa>
            ))}
          </ul>
        )}
      </section>

      <SessoesDaMesa campanhaId={campanha.id} souMestre={souMestre} />

      <RolagensDaMesa campanhaId={campanha.id} souMestre={souMestre} />

      <MapaDaMesa campanhaId={campanha.id} souMestre={souMestre} membros={campanha.membros} sistema={campanha.sistema} />

      <AgendaDaMesa campanhaId={campanha.id} />

      <HandoutsDaMesa campanhaId={campanha.id} souMestre={souMestre} />

      <ChatDaMesa campanhaId={campanha.id} />

      {souMestre && campanha.codigoDeConvite && (
        <Convidar codigo={campanha.codigoDeConvite} campanhaId={campanha.id} trocar={trocar} />
      )}

      {!souMestre && eu && (
        <section className={`ds-folha ${estilo.folha}`} aria-labelledby="meu-personagem">
          <h2 id="meu-personagem" className="ds-titulo">
            Seu personagem nesta mesa
          </h2>
          <EscolhaDePersonagem
            escolhido={eu.personagem?.id ?? null}
            escolher={(novo) => void escolher(novo)}
            ocupado={acao.ocupado}
          />
          <div className={estilo.acoes}>
            <button
              type="button"
              className="ds-botao ds-botao--perigo"
              onClick={() => void tirar(eu.id, `Sair da campanha "${campanha.nome}"?`, true)}
            >
              Sair da campanha
            </button>
          </div>
        </section>
      )}

      {souMestre && (
        <div className={estilo.acoes}>
          <button type="button" className="ds-botao ds-botao--perigo" onClick={() => void apagar()} disabled={acao.ocupado}>
            Apagar campanha
          </button>
        </div>
      )}
    </div>
  )
}

/** Diz quantos pedidos esperam o mestre. Se a conta falhar, o link continua. */
function LinkDoConteudo({ campanhaId }: { campanhaId: number }) {
  const lista = useCarregar(() => campanhas.conteudos(campanhaId), `conteudo-da-campanha-${campanhaId}`)
  useAoVivo(['conteudo', 'reconectou'], lista.recarregar)
  const pedidos = lista.dados?.filter((c) => c.situacao === 'PENDENTE').length ?? 0
  const editados = lista.dados?.filter((c) => c.mudancas.length > 0).length ?? 0
  const avisos = [
    pedidos > 0 && `${pedidos} ${pedidos === 1 ? 'pedido' : 'pedidos'}`,
    editados > 0 && `${editados} ${editados === 1 ? 'editado' : 'editados'}`,
  ].filter(Boolean)
  return (
    <Link to={`/campanhas/${campanhaId}/conteudo`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
      Conteúdo{avisos.length > 0 && ` (${avisos.join(', ')})`}
    </Link>
  )
}

/** O link que o mestre manda no grupo. */
function Convidar({ codigo, campanhaId, trocar }: { codigo: string; campanhaId: number; trocar: (c: Campanha) => void }) {
  const acao = useAcao()
  const [copiado, setCopiado] = useState(false)
  const link = `${window.location.origin}/convite/${codigo}`

  async function copiar() {
    const feito = await acao.executar(async () => {
      await navigator.clipboard.writeText(link)
      return true
    })
    if (feito) setCopiado(true)
  }

  async function gerarOutro() {
    if (!window.confirm('Gerar outro código? O link antigo para de funcionar.')) return
    const nova = await acao.executar(() => campanhas.novoCodigo(campanhaId))
    if (nova) {
      setCopiado(false)
      trocar(nova)
    }
  }

  return (
    <section className={`ds-folha ${estilo.folha}`} aria-labelledby="convidar">
      <h2 id="convidar" className="ds-titulo">
        Convidar jogadores
      </h2>
      <label className="ds-campo">
        <span>Link de convite (código {codigo})</span>
        <input value={link} readOnly onFocus={(e) => e.target.select()} />
      </label>
      <Erro erro={acao.erro} />
      <div className={estilo.acoes}>
        <button type="button" className="ds-botao" onClick={() => void copiar()}>
          {copiado ? 'Link copiado' : 'Copiar link'}
        </button>
        <button type="button" className="ds-botao ds-botao--contorno" onClick={() => void gerarOutro()}>
          Gerar outro código
        </button>
      </div>
    </section>
  )
}
