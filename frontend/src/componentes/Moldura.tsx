import { useEffect, useRef, useState } from 'react'
import { Link, NavLink, Outlet, useLocation } from 'react-router'
import { useSessao } from '../sessao/contexto'
import { IconeCampanhas, IconeD20, IconeFerramentas, IconePersonagens } from './icones/Icones'
import { CompendioLateral } from './PainelDoCompendio'
import { SemConexao } from './SemConexao'
import estilo from './Moldura.module.css'

/** O topo com o nome do site, o menu e a conta; o conteúdo da página vem no meio. No celular o menu vai para o pé da tela. */
export function Moldura() {
  const classe = ({ isActive }: { isActive: boolean }) => (isActive ? estilo.ativo : undefined)
  const naParteDosPersonagens = /^\/($|personagens)/.test(useLocation().pathname)
  return (
    <div className={estilo.moldura}>
      <header className={estilo.topo}>
        <Link to="/" className={estilo.marca}>
          FlyRPG
        </Link>
        <nav aria-label="Principal" className={estilo.menu}>
          <NavLink to="/" end className={naParteDosPersonagens ? estilo.ativo : undefined}>
            <IconePersonagens className={estilo.icone} />
            Personagens
          </NavLink>
          <NavLink to="/campanhas" className={classe}>
            <IconeCampanhas className={estilo.icone} />
            Campanhas
          </NavLink>
          <CompendioLateral classeDoIcone={estilo.icone} />
          <NavLink to="/ferramentas" className={classe}>
            <IconeFerramentas className={estilo.icone} />
            Ferramentas
          </NavLink>
          <NavLink to="/dados" className={classe}>
            <IconeD20 className={estilo.icone} />
            Dados
          </NavLink>
        </nav>
        <MenuDaConta />
      </header>
      <main className={estilo.conteudo}>
        <SemConexao />
        <Outlet />
      </main>
      <footer className={estilo.rodape}>
        Regras, magias, itens e monstros do SRD 5.1 da Wizards of the Coast, sob a licença CC-BY 4.0. Orçamento de XP dos encontros: SRD 5.2, também CC-BY 4.0.
      </footer>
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
