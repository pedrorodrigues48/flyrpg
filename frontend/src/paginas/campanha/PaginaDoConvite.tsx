import { useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { campanhas } from '../../api/fly'
import { Erro } from '../../componentes/Erro'
import { TelaDoMapa } from '../../componentes/mapa/TelaDoMapa'
import { AbrindoOPortal, TelaSimples } from '../../componentes/TelaSimples'
import { ENDERECO } from '../../sistemas/endereco'
import { temaDoSistema, useTema } from '../../tema/tema'
import { useAcao, useCarregar } from '../../util/usarDados'
import estilo from '../acesso/Acesso.module.css'
import { EscolhaDePersonagem } from './EscolhaDePersonagem'

/** A tela do link que o mestre mandou. */
export function PaginaDoConvite() {
  const codigo = useParams().codigo ?? ''
  const navegar = useNavigate()
  const convite = useCarregar(() => campanhas.verConvite(codigo), `convite-${codigo}`)
  const acao = useAcao()
  const [personagem, setPersonagem] = useState<number | null>(null)

  async function entrar(evento: FormEvent) {
    evento.preventDefault()
    const campanha = await acao.executar(() => campanhas.aceitarConvite(codigo, personagem))
    if (campanha) navegar(`${ENDERECO[campanha.sistema]}/campanhas/${campanha.id}`)
  }

  const dados = convite.dados
  useTema(temaDoSistema(dados?.sistema))
  if (!dados && !convite.erro) return <AbrindoOPortal />
  const Tela = dados ? TelaDoMapa : TelaSimples
  const base = dados ? ENDERECO[dados.sistema] : ''
  return (
    <Tela>
      <section className={`ds-folha ${estilo.cartao}`} aria-labelledby="titulo-convite">
        <h1 id="titulo-convite" className="ds-titulo">
          {dados?.nome ?? 'Convite'}
        </h1>
        {!dados && convite.erro && <Erro erro={convite.erro} />}
        {dados && (
          <p>
            {dados.mestre} chamou você para esta campanha.
          </p>
        )}
        {dados?.jaParticipo && (
          <Link to={`${base}/campanhas/${dados.campanhaId}`} className="ds-botao">
            Você já está nesta mesa: abrir
          </Link>
        )}
        {dados && !dados.jaParticipo && (
          <form className={estilo.formulario} onSubmit={entrar}>
            <EscolhaDePersonagem sistema={dados.sistema} escolhido={personagem} escolher={setPersonagem} ocupado={acao.ocupado} />
            <Erro erro={acao.erro} />
            <button className="ds-botao" disabled={acao.ocupado}>
              Entrar na campanha
            </button>
          </form>
        )}
        <p className={estilo.troca}>
          {dados ? <Link to={`${base}/campanhas`}>Ir para as minhas campanhas</Link> : <Link to="/">Ir para o começo</Link>}
        </p>
      </section>
    </Tela>
  )
}
