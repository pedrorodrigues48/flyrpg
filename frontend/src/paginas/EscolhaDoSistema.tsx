import { useEffect, type ReactNode } from 'react'
import { Link } from 'react-router'
import { inicio } from '../api/fly'
import type { Sistema, SistemaNaEscolha } from '../api/tipos'
import { Erro } from '../componentes/Erro'
import { ENDERECO } from '../sistemas/endereco'
import { CreditosDasImagens } from '../sistemas/escolha/CreditosDasImagens'
import cenaOp from '../sistemas/escolha/op-poste-na-neblina.webp'
import cenaOutros from '../sistemas/escolha/outros-via-lactea.webp'
import cenaDnd from '../sistemas/escolha/wesnoth/dnd-torre-no-vale.webp'
import { guardarNomes, LINHA, useNomeDoSistema } from '../sistemas/nomes'
import { SeloDaLicenca } from '../sistemas/op/SeloDaLicenca'
import { EM_CONSTRUCAO } from '../sistemas/sistemas'
import { useCarregar } from '../util/usarDados'
import estilo from './EscolhaDoSistema.module.css'

/** A primeira tela depois de entrar: um cartão para cada mundo. */
export function EscolhaDoSistema() {
  const sistemas = useCarregar(inicio.sistemas, 'sistemas')
  const { dados } = sistemas
  useEffect(() => {
    if (dados) guardarNomes(dados)
  }, [dados])
  const tem = (sistema: Sistema) => dados?.find((s) => s.sistema === sistema)

  return (
    <div className={estilo.pagina} data-tela="escolha">
      <h1>O que vamos jogar?</h1>
      <Erro erro={sistemas.erro} />
      <ul className={estilo.cartoes}>
        <Cartao sistema="DND_5E" cena={cenaDnd} classe={estilo.dnd} tem={tem('DND_5E')} />
        <Cartao sistema="OP" cena={cenaOp} classe={estilo.op} tem={tem('OP')}>
          <SeloDaLicenca fundo="escuro" />
        </Cartao>
        <li className={`${estilo.cartao} ${estilo.outros}`}>
          <Cena imagem={cenaOutros} />
          <div className={estilo.texto}>
            <h2>Outros sistemas</h2>
            <p>Ainda não chegaram</p>
          </div>
          <p className={estilo.pe}>Em construção</p>
        </li>
      </ul>
      <CreditosDasImagens />
    </div>
  )
}

function Cena({ imagem }: { imagem: string }) {
  return <span className={estilo.cena} style={{ backgroundImage: `url("${imagem}")` }} aria-hidden="true" />
}

type PropsDoCartao = { sistema: Sistema; cena: string; classe?: string; tem?: SistemaNaEscolha; children?: ReactNode }

function Cartao({ sistema, cena, classe, tem, children }: PropsDoCartao) {
  const nome = useNomeDoSistema(sistema)
  const aberto = !EM_CONSTRUCAO.includes(sistema)
  return (
    <li className={`${estilo.cartao} ${classe}`}>
      <Cena imagem={cena} />
      <div className={estilo.texto}>
        <h2>{nome}</h2>
        <p>{LINHA[sistema]}</p>
        {children}
      </div>
      <div className={estilo.pe}>
        <span>{aberto ? tem && oQueTem(tem) : 'Em construção'}</span>
        {aberto && (
          <Link to={ENDERECO[sistema]} aria-label={`Entrar em ${nome}`}>
            Entrar
          </Link>
        )}
      </div>
    </li>
  )
}

const PALAVRAS: Record<Sistema, { um: string; varios: string; convite: string }> = {
  DND_5E: { um: 'personagem', varios: 'personagens', convite: 'Crie o seu primeiro personagem' },
  OP: { um: 'agente', varios: 'agentes', convite: 'Crie o seu primeiro agente' },
}

/** "3 personagens, 1 campanha"; sem nada, um convite para começar. */
function oQueTem({ sistema, personagens, campanhas }: SistemaNaEscolha) {
  const { um, varios, convite } = PALAVRAS[sistema]
  const partes = [
    personagens > 0 && `${personagens} ${personagens === 1 ? um : varios}`,
    campanhas > 0 && `${campanhas} ${campanhas === 1 ? 'campanha' : 'campanhas'}`,
  ]
  return partes.filter(Boolean).join(', ') || convite
}
