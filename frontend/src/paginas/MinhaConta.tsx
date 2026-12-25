import { useState, type FormEvent } from 'react'
import { Link } from 'react-router'
import { contas } from '../api/fly'
import type { OQueSome } from '../api/tipos'
import { Carregando } from '../componentes/Carregando'
import { Erro } from '../componentes/Erro'
import { CorDoDado } from '../dados/CorDoDado'
import { useSessao } from '../sessao/contexto'
import { mudarAparencia, useAparencia, type Letra, type Modo } from '../tema/aparencia'
import { baixarJson } from '../util/arquivo'
import { useInstalar } from '../util/instalar'
import { useAcao, useCarregar } from '../util/usarDados'
import estilo from './MinhaConta.module.css'

/** Aparência, trocar a senha, instalar, baixar os dados e apagar a conta. */
export function MinhaConta() {
  const { conta } = useSessao()
  return (
    <div className={estilo.pagina}>
      <div>
        <h1>Minha conta</h1>
        <p className="ds-rotulo">
          {conta?.nome} · {conta?.email}
        </p>
      </div>
      <Aparencia />
      <TrocarSenha />
      <Instalar />
      <BaixarDados />
      <ApagarConta />
    </div>
  )
}

const MODOS: { valor: Modo; nome: string }[] = [
  { valor: 'claro', nome: 'Dia' },
  { valor: 'escuro', nome: 'Noite' },
]
const LETRAS: { valor: Letra; nome: string }[] = [
  { valor: 'normal', nome: 'Normal' },
  { valor: 'grande', nome: 'Grande' },
  { valor: 'maior', nome: 'Maior' },
]

function Aparencia() {
  const { modo, letra, atalhos } = useAparencia()
  return (
    <section className={`ds-folha ${estilo.folha}`} aria-labelledby="aparencia">
      <h2 id="aparencia" className="ds-titulo">
        Aparência
      </h2>
      <p className="ds-rotulo">Vale só neste aparelho.</p>
      <Escolha rotulo="Cores" opcoes={MODOS} atual={modo} escolher={(novo) => mudarAparencia({ modo: novo })} />
      <Escolha rotulo="Tamanho da letra" opcoes={LETRAS} atual={letra} escolher={(nova) => mudarAparencia({ letra: nova })} />
      <CorDoDado />
      <label className={estilo.marcar}>
        <input type="checkbox" className="ds-marca" checked={atalhos} onChange={(e) => mudarAparencia({ atalhos: e.target.checked })} />
        Atalhos de teclado nos dados e no PV
      </label>
    </section>
  )
}

function Escolha<T extends string>(props: { rotulo: string; opcoes: { valor: T; nome: string }[]; atual: T; escolher: (valor: T) => void }) {
  return (
    <div role="group" aria-label={props.rotulo} className={estilo.botoes}>
      <span className={`ds-rotulo ${estilo.rotuloDaEscolha}`} aria-hidden="true">
        {props.rotulo}
      </span>
      {props.opcoes.map((o) => (
        <button
          key={o.valor}
          type="button"
          className={`ds-botao ds-botao--pequeno ${o.valor === props.atual ? '' : 'ds-botao--contorno'}`}
          aria-pressed={o.valor === props.atual}
          onClick={() => props.escolher(o.valor)}
        >
          {o.nome}
        </button>
      ))}
    </div>
  )
}

function TrocarSenha() {
  const { trocarSenha } = useSessao()
  const acao = useAcao()
  const [atual, setAtual] = useState('')
  const [nova, setNova] = useState('')
  const [trocou, setTrocou] = useState(false)

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    setTrocou(false)
    const deuCerto = await acao.executar(() => trocarSenha(atual, nova).then(() => true))
    if (!deuCerto) return
    setTrocou(true)
    setAtual('')
    setNova('')
  }

  return (
    <section className={`ds-folha ${estilo.folha}`} aria-labelledby="trocar-senha">
      <h2 id="trocar-senha" className="ds-titulo">
        Trocar a senha
      </h2>
      <form className={estilo.formulario} onSubmit={enviar}>
        <label className="ds-campo">
          <span>Senha atual</span>
          <input type="password" autoComplete="current-password" value={atual} onChange={(e) => setAtual(e.target.value)} required />
        </label>
        <label className="ds-campo">
          <span>Senha nova (de 8 a 72 caracteres)</span>
          <input type="password" autoComplete="new-password" value={nova} onChange={(e) => setNova(e.target.value)} minLength={8} maxLength={72} required />
        </label>
        <Erro erro={acao.erro} />
        {trocou && <p role="status">Senha trocada. Nos outros aparelhos é preciso entrar de novo.</p>}
        <button className={`ds-botao ${estilo.botao}`} disabled={acao.ocupado}>
          Trocar a senha
        </button>
      </form>
    </section>
  )
}

function Instalar() {
  const instalar = useInstalar()
  return (
    <section className={`ds-folha ${estilo.folha}`} aria-labelledby="instalar">
      <h2 id="instalar" className="ds-titulo">
        Usar como app
      </h2>
      <p>
        Instalado, o FlyRPG abre pelo ícone, em tela cheia. As fichas que você já abriu no aparelho continuam lá sem
        internet, só para ler. Ao sair da conta, elas são apagadas do aparelho.
      </p>
      {instalar ? (
        <button type="button" className={`ds-botao ds-botao--contorno ${estilo.botao}`} onClick={instalar}>
          Instalar neste aparelho
        </button>
      ) : (
        <p className="ds-rotulo">
          No menu do navegador, escolha “Instalar app” ou, no iPhone, Compartilhar e “Adicionar à Tela de Início”.
        </p>
      )}
    </section>
  )
}

function BaixarDados() {
  const acao = useAcao()

  async function baixar() {
    const dados = await acao.executar(contas.meusDados)
    if (dados) baixarJson('meus-dados-flyrpg', dados)
  }

  return (
    <section className={`ds-folha ${estilo.folha}`} aria-labelledby="baixar-dados">
      <h2 id="baixar-dados" className="ds-titulo">
        Baixar meus dados
      </h2>
      <p>
        Um arquivo com tudo o que o FlyRPG guarda sobre você: personagens, diário, rolagens, conteúdo próprio e as
        campanhas que você mestra. Nada de outros jogadores.
      </p>
      <p className="ds-rotulo">
        Para levar um personagem para outra conta, use “Exportar” na ficha dele: é outro arquivo, feito para importar.
      </p>
      <Erro erro={acao.erro} />
      <button type="button" className={`ds-botao ds-botao--contorno ${estilo.botao}`} disabled={acao.ocupado} onClick={() => void baixar()}>
        Baixar meus dados
      </button>
    </section>
  )
}

function ApagarConta() {
  const [aberto, setAberto] = useState(false)
  return (
    <section className={`ds-folha ${estilo.folha}`} aria-labelledby="apagar-conta">
      <h2 id="apagar-conta" className="ds-titulo">
        Apagar a conta
      </h2>
      {aberto ? (
        <ConfirmarApagar desistir={() => setAberto(false)} />
      ) : (
        <>
          <p>Antes de apagar, você vê o que some. Depois não dá para voltar atrás.</p>
          <button type="button" className={`ds-botao ds-botao--perigo ${estilo.botao}`} onClick={() => setAberto(true)}>
            Ver o que some
          </button>
        </>
      )}
    </section>
  )
}

function ConfirmarApagar({ desistir }: { desistir: () => void }) {
  const { apagarConta } = useSessao()
  const some = useCarregar(contas.oQueSome, 'o-que-some')
  const acao = useAcao()
  const [senha, setSenha] = useState('')

  if (some.erro) return <Erro erro={some.erro} />
  if (!some.dados) return <Carregando />

  if (some.dados.mesasComOutros.length > 0) {
    return (
      <>
        <p>
          Você mestra campanhas com outras pessoas. Avise a mesa e apague cada uma na página dela; depois volte aqui.
          Assim ninguém perde a campanha sem saber.
        </p>
        <ul className={estilo.lista}>
          {some.dados.mesasComOutros.map((mesa) => (
            <li key={mesa.id}>
              <Link to={`/campanhas/${mesa.id}`}>{mesa.nome}</Link> · {mesa.jogadores}{' '}
              {mesa.jogadores === 1 ? 'jogador' : 'jogadores'}
            </li>
          ))}
        </ul>
        <button type="button" className={`ds-botao ds-botao--contorno ${estilo.botao}`} onClick={desistir}>
          Voltar
        </button>
      </>
    )
  }

  function enviar(evento: FormEvent) {
    evento.preventDefault()
    void acao.executar(() => apagarConta(senha))
  }

  return (
    <form className={estilo.formulario} onSubmit={enviar}>
      <ul className={estilo.lista}>
        {oQueAcontece(some.dados).map((linha) => (
          <li key={linha}>{linha}</li>
        ))}
      </ul>
      <p className="ds-rotulo">Quer guardar uma cópia? Baixe seus dados e exporte seus personagens antes.</p>
      <label className="ds-campo">
        <span>Sua senha, para confirmar</span>
        <input type="password" autoComplete="current-password" value={senha} onChange={(e) => setSenha(e.target.value)} required />
      </label>
      <Erro erro={acao.erro} />
      <div className={estilo.botoes}>
        <button className="ds-botao ds-botao--perigo" disabled={acao.ocupado || !senha}>
          Apagar minha conta para sempre
        </button>
        <button type="button" className="ds-botao ds-botao--contorno" onClick={desistir}>
          Desistir
        </button>
      </div>
    </form>
  )
}

/** Uma frase para cada coisa que some, muda ou fica. */
function oQueAcontece({ personagens, mesasSoMinhas, mesasOndeJogo, conteudos }: OQueSome): string[] {
  const linhas = [
    personagens.length ? `Somem seus personagens, com o diário e o retrato: ${personagens.join(', ')}.` : 'Você não tem personagens.',
    'Somem suas rolagens, suas mensagens no chat das mesas e suas tabelas.',
  ]
  if (mesasSoMinhas.length) linhas.push(`Somem as campanhas em que só há você: ${mesasSoMinhas.join(', ')}.`)
  if (mesasOndeJogo.length) linhas.push(`Continuam, sem você: ${mesasOndeJogo.join(', ')}.`)
  if (conteudos) {
    linhas.push('O que você criou (magias, itens, monstros...) sai das listas. Se alguém já usa, continua na ficha dessa pessoa, sem o seu nome.')
  }
  return linhas
}
