import { useNavigate, useParams } from 'react-router'
import { campanhas } from '../../api/fly'
import type { Campanha } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { temaDoSistema, useTema } from '../../tema/tema'
import { useAcao, useCarregar } from '../../util/usarDados'
import estilo from './Campanha.module.css'

export function PaginaDaCampanha() {
  const id = Number(useParams().id)
  const campanha = useCarregar(() => campanhas.ver(id), `campanha-${id}`)
  useTema(temaDoSistema(campanha.dados?.sistema))

  if (!campanha.dados) return campanha.erro ? <Erro erro={campanha.erro} /> : <Carregando />
  return <CampanhaAberta campanha={campanha.dados} />
}

function CampanhaAberta({ campanha }: { campanha: Campanha }) {
  const navegar = useNavigate()
  const acao = useAcao()
  const souMestre = campanha.meuPapel === 'MESTRE'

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
        {souMestre && <span className="ds-etiqueta">Você mestra</span>}
      </div>
      {campanha.descricao && <p className={estilo.texto}>{campanha.descricao}</p>}
      <Erro erro={acao.erro} />

      <section className={`ds-folha ${estilo.folha}`} aria-labelledby="mesa">
        <h2 id="mesa" className="ds-titulo">
          Quem está na mesa
        </h2>
        <ul className={estilo.linhas}>
          {campanha.membros.map((m) => (
            <li key={m.id}>
              <span className={estilo.principal}>
                <strong>{m.nome}</strong>
                <span className="ds-rotulo">
                  {m.papel === 'MESTRE' ? 'Mestre' : 'Jogador'}
                  {m.souEu && ' · você'}
                </span>
              </span>
            </li>
          ))}
        </ul>
      </section>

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
