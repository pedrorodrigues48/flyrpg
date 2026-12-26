import { useId, useState, type FormEvent } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router'
import type { ErroDaApi } from '../../api/cliente'
import { Erro } from '../../componentes/Erro'
import { TelaDoMapa } from '../../componentes/mapa/TelaDoMapa'
import { useSessao } from '../../sessao/contexto'
import { comoErro } from '../../util/usarDados'
import estilo from './Acesso.module.css'

type Modo = 'entrar' | 'cadastrar'

/** Entrar e criar conta: a mesma página, trocando o formulário. */
export function Acesso({ modo }: { modo: Modo }) {
  const sessao = useSessao()
  const navegar = useNavigate()
  const local = useLocation()
  const [nome, setNome] = useState('')
  const [email, setEmail] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState<ErroDaApi | null>(null)
  const [enviando, setEnviando] = useState(false)

  const voltarPara = (local.state as { voltarPara?: string } | null)?.voltarPara ?? '/'
  if (sessao.conta) return <Navigate to={voltarPara} replace />

  const cadastrando = modo === 'cadastrar'

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    setEnviando(true)
    setErro(null)
    try {
      if (cadastrando) await sessao.cadastrar(nome, email, senha)
      else await sessao.entrar(email, senha)
      navegar(voltarPara, { replace: true })
    } catch (e) {
      setErro(comoErro(e))
    } finally {
      setEnviando(false)
    }
  }

  const erroDo = (campo: string) => erro?.campos[campo]
  const temErroGeral = erro && Object.keys(erro.campos).length === 0

  return (
    <TelaDoMapa logoEhTitulo>
      <section className={`ds-folha ${estilo.cartao}`} aria-labelledby="titulo-acesso">
        <h2 id="titulo-acesso" className="ds-titulo">{cadastrando ? 'Criar conta' : 'Entrar'}</h2>
        {sessao.aviso && !cadastrando && <p className="aviso">{sessao.aviso}</p>}

        <form className={estilo.formulario} onSubmit={enviar} noValidate>
          {cadastrando && (
            <label className="ds-campo">
              <span>Nome</span>
              <input
                value={nome}
                onChange={(e) => setNome(e.target.value)}
                autoComplete="name"
                aria-invalid={erroDo('nome') ? true : undefined}
              />
              {erroDo('nome') && <small className="erro-do-campo">{erroDo('nome')}</small>}
            </label>
          )}
          <label className="ds-campo">
            <span>E-mail</span>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              autoComplete="email"
              aria-invalid={erroDo('email') ? true : undefined}
            />
            {erroDo('email') && <small className="erro-do-campo">{erroDo('email')}</small>}
          </label>
          <CampoDeSenha senha={senha} mudar={setSenha} nova={cadastrando} erro={erroDo('senha')} />

          {temErroGeral && <Erro erro={erro} />}

          <button className="ds-botao" disabled={enviando}>
            {enviando ? 'Um momento…' : cadastrando ? 'Criar conta' : 'Entrar'}
          </button>
        </form>

        <p className={estilo.troca}>
          {cadastrando ? (
            <>
              Já tem conta? <Link to="/entrar" state={local.state}>Entrar</Link>
            </>
          ) : (
            <>
              Ainda não tem conta? <Link to="/cadastrar" state={local.state}>Criar conta</Link>
            </>
          )}
        </p>
      </section>
    </TelaDoMapa>
  )
}

type PropsDaSenha = { senha: string; mudar: (senha: string) => void; nova: boolean; erro?: string }

/** O botão fica fora do rótulo, senão o leitor de tela leria "Senha Mostrar" como nome do campo. */
function CampoDeSenha({ senha, mudar, nova, erro }: PropsDaSenha) {
  const id = useId()
  const [visivel, setVisivel] = useState(false)
  const ajuda = erro ?? (nova ? 'De 8 a 72 caracteres.' : undefined)
  return (
    <div className="ds-campo">
      <label htmlFor={id}>Senha</label>
      <div className={estilo.senha}>
        <input
          id={id}
          type={visivel ? 'text' : 'password'}
          value={senha}
          onChange={(e) => mudar(e.target.value)}
          autoComplete={nova ? 'new-password' : 'current-password'}
          autoCapitalize="none"
          spellCheck={false}
          aria-invalid={erro ? true : undefined}
          aria-describedby={ajuda ? `${id}-ajuda` : undefined}
        />
        <button type="button" aria-describedby={`${id}-estado`} onClick={() => setVisivel(!visivel)}>
          {visivel ? 'Ocultar' : 'Mostrar'}
        </button>
      </div>
      <span id={`${id}-estado`} className="so-leitor" role="status">
        {visivel ? 'Senha visível' : 'Senha oculta'}
      </span>
      {ajuda && (
        <small id={`${id}-ajuda`} className={erro ? 'erro-do-campo' : undefined}>
          {ajuda}
        </small>
      )}
    </div>
  )
}
