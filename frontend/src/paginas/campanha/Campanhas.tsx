import { useState, type FormEvent } from 'react'
import { campanhas } from '../../api/fly'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { useSistema } from '../../sistemas/endereco'
import { Link, useNavigate } from '../../sistemas/navegacao'
import { useAcao, useCarregar } from '../../util/usarDados'
import estilo from './Campanha.module.css'

/** As campanhas de quem está logado, no sistema em que a pessoa está, e o formulário para começar uma. */
export function Campanhas() {
  const sistema = useSistema()
  const lista = useCarregar(campanhas.listar, 'campanhas')
  const minhas = lista.dados?.filter((c) => c.sistema === sistema)

  return (
    <div className={estilo.pagina}>
      <h1>Campanhas</h1>
      <Erro erro={lista.erro} />

      <div className={estilo.colunas}>
        <section className={`ds-folha ${estilo.folha}`} aria-labelledby="minhas">
          <h2 id="minhas" className="ds-titulo">
            Suas mesas
          </h2>
          {!lista.dados && lista.carregando && <Carregando />}
          {minhas?.length === 0 && (
            <p>Você ainda não está em nenhuma campanha. Crie uma para mestrar ou peça o link de convite ao seu mestre.</p>
          )}
          {minhas && minhas.length > 0 && (
            <ul className={estilo.linhas}>
              {minhas.map((c) => (
                <li key={c.id}>
                  <Link to={`/campanhas/${c.id}`} className={estilo.principal}>
                    <strong>{c.nome}</strong>
                    <span className="ds-rotulo">
                      Mestre: {c.mestre} · {c.jogadores} {c.jogadores === 1 ? 'jogador' : 'jogadores'}
                    </span>
                  </Link>
                  {c.meuPapel === 'MESTRE' && <span className="ds-etiqueta">Você mestra</span>}
                </li>
              ))}
            </ul>
          )}
        </section>

        <div className={estilo.pilha}>
          <NovaCampanha />
          <EntrarComCodigo />
        </div>
      </div>
    </div>
  )
}

function NovaCampanha() {
  const sistema = useSistema()
  const navegar = useNavigate()
  const acao = useAcao()
  const [nome, setNome] = useState('')
  const [descricao, setDescricao] = useState('')

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    const nova = await acao.executar(() => campanhas.criar(nome, descricao, sistema))
    if (nova) navegar(`/campanhas/${nova.id}`)
  }

  return (
    <section className={`ds-folha ${estilo.folha}`} aria-labelledby="nova">
      <h2 id="nova" className="ds-titulo">
        Nova campanha
      </h2>
      <form className={estilo.formulario} onSubmit={enviar}>
        <label className="ds-campo">
          <span>Nome da campanha</span>
          <input value={nome} onChange={(e) => setNome(e.target.value)} maxLength={80} required />
        </label>
        <label className="ds-campo">
          <span>Descrição</span>
          <textarea value={descricao} onChange={(e) => setDescricao(e.target.value)} maxLength={2000} rows={3} />
        </label>
        <Erro erro={acao.erro} />
        <button className="ds-botao" disabled={acao.ocupado}>
          Criar e ser o mestre
        </button>
      </form>
    </section>
  )
}

/** Para quem recebeu só o código, sem o link. */
function EntrarComCodigo() {
  const navegar = useNavigate()
  const [codigo, setCodigo] = useState('')

  function enviar(evento: FormEvent) {
    evento.preventDefault()
    if (codigo.trim()) navegar(`/convite/${encodeURIComponent(codigo.trim())}`)
  }

  return (
    <section className={`ds-folha ${estilo.folha}`} aria-labelledby="entrar-com-codigo">
      <h2 id="entrar-com-codigo" className="ds-titulo">
        Entrar numa mesa
      </h2>
      <form className={estilo.formulario} onSubmit={enviar}>
        <label className="ds-campo">
          <span>Código de convite</span>
          <input value={codigo} onChange={(e) => setCodigo(e.target.value)} maxLength={20} required />
        </label>
        <button className="ds-botao ds-botao--contorno">Ver convite</button>
      </form>
    </section>
  )
}
