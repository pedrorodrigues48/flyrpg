import { useEffect, useRef, useState } from 'react'
import { Link as LinkSimples, Outlet, useLocation } from 'react-router'
import type { Sistema } from '../api/tipos'
import { CompendioDoOp } from '../paginas/op/conteudo/CompendioDoOp'
import { useSessao } from '../sessao/contexto'
import { semSistema } from '../sistemas/endereco'
import { Link, NavLink } from '../sistemas/navegacao'
import { useNomeDoSistema, useNomesEmDia } from '../sistemas/nomes'
import { BotaoDeModo } from './BotaoDeModo'
import { IconeCampanhas, IconeD20, IconeFerramentas, IconePersonagens } from './icones/Icones'
import { CompendioLateral } from './PainelDoCompendio'
import { SemConexao } from './SemConexao'
import estilo from './Moldura.module.css'

/** O topo do que não é de um sistema: a marca, o sol e a lua, e a conta. */
export function MolduraNeutra() {
  return (
    <div className={`${estilo.moldura} ${estilo.neutra}`}>
      <header className={estilo.topo}>
        <Marca />
        <span className={estilo.menu} />
        <BotaoDeModo />
        <MenuDaConta />
      </header>
      <main className={estilo.conteudo}>
        <SemConexao />
        <Outlet />
      </main>
    </div>
  )
}

function Marca() {
  return (
    <LinkSimples to="/" className={estilo.marca}>
      FlyRPG
    </LinkSimples>
  )
}

/** O nome do sistema, do lado da marca: um toque volta para a escolha. */
function SistemaAtual({ sistema }: { sistema: Sistema }) {
  const nome = useNomeDoSistema(sistema)
  return (
    <LinkSimples to="/" className={estilo.sistema} aria-label={`${nome}: trocar de sistema`} title="Trocar de sistema">
      {nome}
    </LinkSimples>
  )
}

const CREDITOS_DO_SRD =
  'Regras, magias, itens e monstros do SRD 5.1 da Wizards of the Coast, sob a licença CC-BY 4.0. Orçamento de XP dos encontros: SRD 5.2, também CC-BY 4.0.'

/** O selo fica na capa (o cartão da escolha) e no PDF; aqui, só o caminho para as licenças. */
function CreditosDoOp() {
  return (
    <>
      Conteúdo não oficial. <Link to="/licencas">Licenças e créditos</Link>
    </>
  )
}

/** Dentro de um sistema: o menu é dele. No celular o menu vai para o pé da tela. */
export function Moldura({ sistema }: { sistema: Sistema }) {
  useNomesEmDia()
  const classe = ({ isActive }: { isActive: boolean }) => (isActive ? estilo.ativo : undefined)
  const naParteDosPersonagens = /^\/($|personagens)/.test(semSistema(useLocation().pathname))
  return (
    <div className={estilo.moldura}>
      <header className={estilo.topo}>
        <Marca />
        <SistemaAtual sistema={sistema} />
        <nav aria-label="Principal" className={estilo.menu}>
          <NavLink to="/" end className={naParteDosPersonagens ? estilo.ativo : undefined}>
            <IconePersonagens className={estilo.icone} />
            {sistema === 'OP' ? 'Agentes' : 'Personagens'}
          </NavLink>
          <NavLink to="/campanhas" className={classe}>
            <IconeCampanhas className={estilo.icone} />
            Campanhas
          </NavLink>
          {sistema === 'OP' ? <CompendioDoOp classeDoIcone={estilo.icone} /> : <CompendioLateral classeDoIcone={estilo.icone} />}
          <NavLink to="/ferramentas" className={classe}>
            <IconeFerramentas className={estilo.icone} />
            Ferramentas
          </NavLink>
          <NavLink to="/dados" className={classe}>
            <IconeD20 className={estilo.icone} />
            Dados
          </NavLink>
        </nav>
        <BotaoDeModo />
        <MenuDaConta />
      </header>
      <main className={estilo.conteudo}>
        <SemConexao />
        <Outlet />
      </main>
      <footer className={estilo.rodape}>{sistema === 'OP' ? <CreditosDoOp /> : CREDITOS_DO_SRD}</footer>
    </div>
  )
}

/** O nome da pessoa abre Minha conta e Sair. */
function MenuDaConta() {
  const { conta, sair } = useSessao()
  const [aberto, setAberto] = useState(false)
  const caixa = useRef<HTMLDivElement>(null)
  const botao = useRef<HTMLButtonElement>(null)

  useEffect(() => {
    if (!aberto) return
    const fora = (evento: PointerEvent) => {
      if (!caixa.current?.contains(evento.target as Node)) setAberto(false)
    }
    document.addEventListener('pointerdown', fora)
    return () => document.removeEventListener('pointerdown', fora)
  }, [aberto])

  return (
    <div
      ref={caixa}
      className={estilo.conta}
      onKeyDown={(e) => {
        if (e.key !== 'Escape' || !aberto) return
        setAberto(false)
        botao.current?.focus()
      }}
      onBlur={(e) => {
        // Saiu do menu com o Tab
        if (e.relatedTarget && !caixa.current?.contains(e.relatedTarget)) setAberto(false)
      }}
    >
      <button ref={botao} type="button" className={estilo.nome} aria-expanded={aberto} aria-controls="menu-da-conta" onClick={() => setAberto((a) => !a)}>
        <span>{conta?.nome}</span>
      </button>
      {aberto && (
        <div id="menu-da-conta" className={`ds-folha ${estilo.opcoes}`}>
          <Link to="/conta" onClick={() => setAberto(false)}>
            Minha conta
          </Link>
          <button type="button" onClick={sair}>
            Sair
          </button>
        </div>
      )}
    </div>
  )
}
