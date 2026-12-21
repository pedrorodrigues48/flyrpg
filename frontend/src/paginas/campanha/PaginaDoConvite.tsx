import { useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { campanhas } from '../../api/fly'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { temaDoSistema, useTema } from '../../tema/tema'
import { useAcao, useCarregar } from '../../util/usarDados'
import estilo from './Campanha.module.css'
import { EscolhaDePersonagem } from './EscolhaDePersonagem'

/** A tela do link que o mestre mandou. */
export function PaginaDoConvite() {
  const codigo = useParams().codigo ?? ''
  const navegar = useNavigate()
  const convite = useCarregar(() => campanhas.verConvite(codigo), `convite-${codigo}`)
  const acao = useAcao()
  const [personagem, setPersonagem] = useState<number | null>(null)
  useTema(temaDoSistema(convite.dados?.sistema))

  if (!convite.dados) return convite.erro ? <Erro erro={convite.erro} /> : <Carregando />
  const { campanhaId, nome, mestre, jaParticipo } = convite.dados

  async function entrar(evento: FormEvent) {
    evento.preventDefault()
    const campanha = await acao.executar(() => campanhas.aceitarConvite(codigo, personagem))
    if (campanha) navegar(`/campanhas/${campanha.id}`)
  }

  return (
    <div className={estilo.pagina}>
      <section className={`ds-folha ${estilo.folha}`} aria-labelledby="titulo-convite">
        <h1 id="titulo-convite" className="ds-titulo">
          {nome}
        </h1>
        <p>Mestre: {mestre}</p>
        {jaParticipo ? (
          <div className={estilo.acoes}>
            <Link to={`/campanhas/${campanhaId}`} className="ds-botao">
              Você já está nesta mesa: abrir
            </Link>
          </div>
        ) : (
          <form className={estilo.formulario} onSubmit={entrar}>
            <EscolhaDePersonagem escolhido={personagem} escolher={setPersonagem} ocupado={acao.ocupado} />
            <Erro erro={acao.erro} />
            <button className="ds-botao" disabled={acao.ocupado}>
              Entrar na campanha
            </button>
          </form>
        )}
      </section>
    </div>
  )
}
