import { useState } from 'react'
import { inicio, personagens, retrato as apiDoRetrato } from '../api/fly'
import type { Inicio, Personagem, PersonagemImportado } from '../api/tipos'
import { BarraDePv } from '../componentes/BarraDePv'
import { BotaoDeArquivo } from '../componentes/BotaoDeArquivo'
import { Carregando } from '../componentes/Carregando'
import { Emblema } from '../componentes/Emblema'
import { Erro } from '../componentes/Erro'
import { Link, useNavigate } from '../sistemas/navegacao'
import { classesENivel } from '../util/formato'
import { useAcao, useCarregar } from '../util/usarDados'
import { useImagem } from '../util/usarImagem'
import { ContinuarJogando } from './ContinuarJogando'
import estilo from './Personagens.module.css'

export function Personagens() {
  const lista = useCarregar(personagens.listar, 'personagens')
  const resumo = useCarregar(() => inicio.ver('DND_5E'), 'inicio')
  const importacao = useAcao()
  const navegar = useNavigate()
  const [importado, setImportado] = useState<PersonagemImportado | null>(null)

  async function importar(texto: string) {
    setImportado(null)
    const feito = await importacao.executar(() => personagens.importar(texto))
    if (!feito) return
    if (feito.avisos.length || feito.conteudosNovos.length) {
      setImportado(feito)
      lista.recarregar()
      resumo.recarregar()
    } else navegar(`/personagens/${feito.personagem.id}`)
  }

  const botaoDeImportar = (
    <BotaoDeArquivo
      className="ds-botao ds-botao--contorno"
      rotulo="Arquivo de personagem para importar"
      desabilitado={importacao.ocupado}
      aoEscolher={importar}
    >
      Importar arquivo
    </BotaoDeArquivo>
  )

  return (
    <div className={estilo.pagina}>
      {resumo.dados?.continuar && <ContinuarJogando mesa={resumo.dados.continuar} />}
      <div className={estilo.cabecalho}>
        <h1>Seus personagens</h1>
        <div className={estilo.acoes}>
          <Link to="/personagens/novo" className="ds-botao">
            Criar personagem
          </Link>
          <Link to="/personagens/prontos" className="ds-botao ds-botao--contorno">
            Usar um pronto
          </Link>
          {botaoDeImportar}
        </div>
      </div>

      {importacao.erro && <p>Nada entrou. Arrume o arquivo e importe de novo:</p>}
      <Erro erro={importacao.erro} />
      {importado && (
        <div className={estilo.importado} role="status">
          <p>
            <Link to={`/personagens/${importado.personagem.id}`}>{importado.personagem.nome}</Link> entrou.
            {importado.conteudosNovos.length > 0 && ` Vieram junto e agora são seus: ${importado.conteudosNovos.join(', ')}.`}
          </p>
          {importado.avisos.length > 0 && (
            <>
              <p>Confira na ficha:</p>
              <ul>
                {importado.avisos.map((a) => (
                  <li key={a}>{a}</li>
                ))}
              </ul>
            </>
          )}
        </div>
      )}

      <Erro erro={lista.erro} />
      {!lista.dados && lista.carregando && <Carregando />}

      {lista.dados?.length === 0 && (
        <div className={`ds-folha ${estilo.vazio}`}>
          <h2>Nenhum personagem ainda</h2>
          <p>
            Com pressa? Um personagem pronto já vem com equipamento, perícias e magias escolhidos. Para fazer o seu, escolha
            raça, classe e atributos: a ficha se calcula sozinha.
          </p>
          <div className={estilo.acoes}>
            <Link to="/personagens/prontos" className="ds-botao">
              Escolher um pronto
            </Link>
            <Link to="/personagens/novo" className="ds-botao ds-botao--contorno">
              Criar o primeiro personagem
            </Link>
          </div>
        </div>
      )}

      {lista.dados && lista.dados.length > 0 && (
        <ul className={estilo.cartoes}>
          {lista.dados.map((p) => (
            <li key={p.id}>
              <CartaoDoPersonagem personagem={p} cartao={resumo.dados?.personagens.find((c) => c.personagemId === p.id)} />
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}

type PropsDoCartao = { personagem: Personagem; cartao?: Inicio['personagens'][number] }

/** Sem conexão, o resumo não vem: o cartão mostra só o PV atual, que está guardado com a lista. */
function CartaoDoPersonagem({ personagem: p, cartao }: PropsDoCartao) {
  const retrato = useImagem(() => apiDoRetrato.ver(p.id), cartao?.temRetrato ? `retrato-${p.id}` : null)
  return (
    <Link to={`/personagens/${p.id}`} className={`ds-folha ${estilo.cartao}`}>
      <span className={estilo.emblema}>
        <Emblema sistema={p.sistema} id={p.id} papel={p.classe.codigo} nome={p.nome} retrato={retrato} />
      </span>
      <span className={estilo.nome}>{p.nome}</span>
      <span className={estilo.descricao}>
        {p.raca.nome}, {classesENivel(p)}
      </span>
      <span className={estilo.vida}>
        <span>PV</span>
        <strong>{cartao ? `${p.pvAtual} / ${cartao.pvMaximo}` : p.pvAtual}</strong>
        {cartao && <BarraDePv faixa={cartao.faixa} atual={p.pvAtual} maximo={cartao.pvMaximo} />}
      </span>
      {cartao && (
        <span className={estilo.descricao}>{cartao.campanhas.map((c) => c.nome).join(', ') || 'Sem campanha'}</span>
      )}
    </Link>
  )
}
