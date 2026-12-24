import { Link, NavLink, Outlet } from 'react-router'
import { useSessao } from '../sessao/contexto'
import { CompendioLateral } from './PainelDoCompendio'
import { SemConexao } from './SemConexao'
import estilo from './Moldura.module.css'

/** O topo com o nome do site, o menu e a conta; o conteúdo da página vem no meio. */
export function Moldura() {
  const { conta, sair } = useSessao()
  const classe = ({ isActive }: { isActive: boolean }) => (isActive ? estilo.ativo : undefined)
  return (
    <div className={estilo.moldura}>
      <header className={estilo.topo}>
        <Link to="/" className={estilo.marca}>
          FlyRPG
        </Link>
        <nav aria-label="Principal" className={estilo.menu}>
          <NavLink to="/" end className={classe}>
            Personagens
          </NavLink>
          <NavLink to="/campanhas" className={classe}>
            Campanhas
          </NavLink>
          <NavLink to="/ferramentas" className={classe}>
            Ferramentas
          </NavLink>
          <NavLink to="/dados" className={classe}>
            Dados
          </NavLink>
        </nav>
        <div className={estilo.conta}>
          <CompendioLateral />
          <NavLink to="/conta" title="Minha conta" className={({ isActive }) => (isActive ? `${estilo.nome} ${estilo.ativo}` : estilo.nome)}>
            {conta?.nome}
          </NavLink>
          <button type="button" className="botao-texto" onClick={sair}>
            Sair
          </button>
        </div>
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
