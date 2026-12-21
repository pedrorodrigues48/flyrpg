import { NavLink, Outlet, useParams } from 'react-router'
import { estado as apiDoEstado, personagens } from '../../api/fly'
import type { Estado, FichaCompleta } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { Bandeja } from '../../dados/Bandeja'
import { metros, sinal } from '../../util/formato'
import { useCarregar } from '../../util/usarDados'
import type { DoPersonagem } from './contexto'
import estilo from './Personagem.module.css'

const ABAS = [
  { caminho: '', nome: 'Ficha' },
  { caminho: 'estado', nome: 'PV e condições' },
  { caminho: 'inventario', nome: 'Inventário' },
  { caminho: 'magias', nome: 'Magias' },
  { caminho: 'diario', nome: 'Diário' },
]

export function PaginaDoPersonagem() {
  const id = Number(useParams().id)
  const ficha = useCarregar(() => personagens.ficha(id), `ficha-${id}`)
  const estado = useCarregar(() => apiDoEstado.ver(id), `estado-${id}`)

  if (!ficha.dados) return ficha.erro ? <Erro erro={ficha.erro} /> : <Carregando />

  const contexto: DoPersonagem = {
    id,
    ficha: ficha.dados,
    estado: estado.dados,
    recarregarFicha: ficha.recarregar,
    recarregarEstado: estado.recarregar,
    trocarEstado: estado.trocar,
  }

  return (
    <div className={estilo.pagina}>
      <Cabecalho ficha={ficha.dados} estado={estado.dados} />

      <nav className={estilo.abas} aria-label="Partes da ficha">
        {ABAS.map((aba) => (
          <NavLink
            key={aba.nome}
            to={aba.caminho ? `/personagens/${id}/${aba.caminho}` : `/personagens/${id}`}
            end
            className={({ isActive }) => (isActive ? estilo.abaAtiva : undefined)}
          >
            {aba.nome}
          </NavLink>
        ))}
      </nav>

      <div className={estilo.corpo}>
        <div className={estilo.principal}>
          <Outlet context={contexto} />
        </div>
        <aside className={estilo.lateral}>
          <Bandeja />
        </aside>
      </div>
    </div>
  )
}

function Cabecalho({ ficha: { personagem, ficha }, estado }: { ficha: FichaCompleta; estado: Estado | undefined }) {
  const pv = estado?.pv
  return (
    <header className={estilo.cabecalho}>
      <div className={estilo.identidade}>
        <h1 className={estilo.nome}>{personagem.nome}</h1>
        <p>
          {personagem.raca.nome}, {personagem.classe.nome.toLowerCase()} de nível {personagem.nivel}. Antecedente{' '}
          {personagem.antecedente.nome.toLowerCase()}.
        </p>
      </div>

      <dl className={estilo.caixas}>
        <div className={estilo.caixa}>
          <dt>Classe de Armadura</dt>
          <dd className="numero">{ficha.classeDeArmadura}</dd>
        </div>
        <div className={`${estilo.caixa} ${estilo.caixaDePv}`} data-caido={pv?.caido || pv?.morto || undefined}>
          <dt>Pontos de vida</dt>
          <dd>
            <span className="numero">{pv?.atual ?? personagem.pvAtual}</span>
            <span className={estilo.maximo}> de {ficha.pvMaximo}</span>
            {pv && pv.temporarios > 0 && <span className={estilo.temporarios}> +{pv.temporarios} temporários</span>}
            {pv?.morto && <span className={estilo.situacao}>Morto</span>}
            {pv?.caido && !pv.morto && <span className={estilo.situacao}>{pv.estavel ? 'Caído, estável' : 'Caído'}</span>}
          </dd>
        </div>
        <div className={estilo.caixa}>
          <dt>Iniciativa</dt>
          <dd className="numero">{sinal(ficha.iniciativa)}</dd>
        </div>
        <div className={estilo.caixa}>
          <dt>Deslocamento</dt>
          <dd className="numero">{metros(estado?.deslocamento ?? ficha.deslocamento)}</dd>
        </div>
        <div className={estilo.caixa}>
          <dt>Proficiência</dt>
          <dd className="numero">{sinal(ficha.bonusDeProficiencia)}</dd>
        </div>
        <div className={estilo.caixa}>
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
