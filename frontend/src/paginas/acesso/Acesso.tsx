import { useState, type FormEvent } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router'
import type { ErroDaApi } from '../../api/cliente'
import { Erro } from '../../componentes/Erro'
import { useSessao } from '../../sessao/contexto'
import { comoErro } from '../../util/usarDados'
import estilo from './Acesso.module.css'
import { MapaDaMasmorra } from './MapaDaMasmorra'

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
    <div className={estilo.pagina}>
      <section className={estilo.apresentacao}>
        <h1 className={estilo.marca}>FlyRPG</h1>
        <p className={estilo.frase}>
          Sua ficha de D&amp;D 5e que faz as contas sozinha. Crie o personagem, acompanhe PV, magias e inventário, e
          role os dados na mesa.
        </p>
        <MapaDaMasmorra className={estilo.mapa} />
      </section>

      <section className={`folha ${estilo.cartao}`} aria-labelledby="titulo-acesso">
        <h2 id="titulo-acesso">{cadastrando ? 'Criar conta' : 'Entrar'}</h2>
        {sessao.aviso && !cadastrando && <p className="aviso">{sessao.aviso}</p>}

        <form className={estilo.formulario} onSubmit={enviar} noValidate>
          {cadastrando && (
            <label className="campo">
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
          <label className="campo">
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
          <label className="campo">
            <span>Senha</span>
            <input
              type="password"
              value={senha}
              onChange={(e) => setSenha(e.target.value)}
              autoComplete={cadastrando ? 'new-password' : 'current-password'}
              aria-invalid={erroDo('senha') ? true : undefined}
            />
            {cadastrando && !erroDo('senha') && <small>De 8 a 72 caracteres.</small>}
            {erroDo('senha') && <small className="erro-do-campo">{erroDo('senha')}</small>}
          </label>

          {temErroGeral && <Erro erro={erro} />}

          <button className="botao" disabled={enviando}>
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
    </div>
  )
}
