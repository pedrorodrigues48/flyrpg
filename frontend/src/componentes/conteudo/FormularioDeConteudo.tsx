import { useState, type FormEvent } from 'react'
import type { ErroDaApi } from '../../api/cliente'
import type { PedidoDeConteudo } from '../../api/tipos'
import { Erro } from '../Erro'
import { EditorDeCaracteristicas } from './EditorDeCaracteristicas'
import { EditorDeDefesas } from './EditorDeDefesas'
import { EditorDeEfeitos } from './EditorDeEfeitos'
import { EditorDeHabilidades } from './EditorDeHabilidades'
import { EditorDeMagiasPorNivel } from './EditorDeMagiasPorNivel'
import { marcados, pedidoDe, type Campo, type Rascunho } from './campos'
import estilo from './FormularioDeConteudo.module.css'

type Props = {
  singular: string
  campos: Campo[]
  inicial: Rascunho
  aoSalvar: (pedido: PedidoDeConteudo) => void
  cancelar: () => void
  ocupado: boolean
  erro: ErroDaApi | null
}

const NOME: Campo = { chave: 'nome', rotulo: 'Nome', tipo: 'texto', maximoDeLetras: 80 }
const FONTE: Campo = {
  chave: 'fonte', rotulo: 'Fonte (opcional)', tipo: 'texto', opcional: true, maximoDeLetras: 120, mais: true,
  exemplo: 'Nome do livro e página',
}

/** O formulário de todo conteúdo: o essencial à vista e o resto em "Mais opções". */
export function FormularioDeConteudo({ singular, campos, inicial, aoSalvar, cancelar, ocupado, erro }: Props) {
  const [rascunho, setRascunho] = useState(inicial)
  const [maisAberto, setMaisAberto] = useState(false)
  const visiveis = campos.filter((c) => c.tipo !== 'oculto' && (!c.quando || c.quando(rascunho.valores)))
  const escondidos = [...visiveis.filter((c) => c.mais), FONTE]

  function enviar(evento: FormEvent) {
    evento.preventDefault()
    aoSalvar(pedidoDe(campos, rascunho))
  }

  const desenhar = (lista: Campo[]) =>
    emLinhas(lista).map((linha) => (
      <div key={linha[0]!.chave} className={linha.length > 1 ? estilo.linha : undefined} data-linha={linha[0]!.linha}>
        {linha.map((c) =>
          c.tipo === 'efeitos' ? (
            <EditorDeEfeitos
              key={c.chave}
              tipos={c.efeitos!}
              efeitos={rascunho.efeitos}
              aoMudar={(efeitos) => setRascunho((r) => ({ ...r, efeitos }))}
            />
          ) : (
          <Entrada
            key={c.chave}
            campo={c}
            valor={rascunho.valores[c.chave] ?? ''}
            foco={c === NOME}
            aoMudar={(valor) => setRascunho((r) => ({ ...r, valores: { ...r.valores, [c.chave]: valor } }))}
          />
          ),
        )}
      </div>
    ))

  return (
    <form className={estilo.formulario} onSubmit={enviar} aria-label={`${inicial.id === null ? 'Criar' : 'Editar'} ${singular}`}>
      <h2 className="ds-titulo">
        {inicial.id === null ? 'Criar' : 'Editar'} {singular}
      </h2>
      {desenhar([NOME, ...visiveis.filter((c) => !c.mais)])}
      <details
        className={estilo.mais}
        open={maisAberto}
        onToggle={(e) => setMaisAberto(e.currentTarget.open)}
        // Um campo escondido com erro travaria o "Salvar" sem dizer por quê: abre para mostrar
        onInvalidCapture={() => setMaisAberto(true)}
      >
        <summary>Mais opções</summary>
        <div className={estilo.escondidos}>{desenhar(escondidos)}</div>
      </details>
      <Erro erro={erro} />
      <div className={estilo.acoes}>
        <button className="ds-botao" disabled={ocupado}>
          Salvar {singular}
        </button>
        <button type="button" className="ds-botao ds-botao--contorno" onClick={cancelar}>
          Cancelar
        </button>
      </div>
    </form>
  )
}

function emLinhas(campos: Campo[]): Campo[][] {
  const linhas: Campo[][] = []
  for (const campo of campos) {
    const ultima = linhas.at(-1)
    if (ultima && campo.linha && ultima[0]!.linha === campo.linha) ultima.push(campo)
    else linhas.push([campo])
  }
  return linhas
}

function Entrada({ campo: c, valor, foco, aoMudar }: { campo: Campo; valor: string; foco: boolean; aoMudar: (v: string) => void }) {
  if (c.tipo === 'habilidades') return <EditorDeHabilidades valor={valor} aoMudar={aoMudar} />
  if (c.tipo === 'defesas') return <EditorDeDefesas valor={valor} aoMudar={aoMudar} />
  if (c.tipo === 'caracteristicas') return <EditorDeCaracteristicas valor={valor} aoMudar={aoMudar} />
  if (c.tipo === 'magiasPorNivel') {
    return <EditorDeMagiasPorNivel rotulo={c.rotulo} valor={valor} nivelInicial={c.min ?? 1} aoMudar={aoMudar} />
  }
  if (c.editor) return <c.editor rotulo={c.rotulo} valor={valor} aoMudar={aoMudar} />
  if (c.tipo === 'marcas') {
    const atuais = marcados(valor)
    return (
      <fieldset className={estilo.marcas}>
        <legend>{c.rotulo}</legend>
        {c.opcoes!.map((o) => (
          <label key={o.valor}>
            <input
              type="checkbox"
              checked={atuais.includes(o.valor)}
              onChange={(e) => aoMudar((e.target.checked ? [...atuais, o.valor] : atuais.filter((a) => a !== o.valor)).join(','))}
            />
            {o.nome}
          </label>
        ))}
      </fieldset>
    )
  }
  const comum = { value: valor, required: !c.opcional, maxLength: c.maximoDeLetras, placeholder: c.exemplo }
  return (
    <label className="ds-campo">
      <span>
        {c.rotulo}
        {c.dica?.(valor)}
      </span>
      {(c.tipo === 'selecao' || c.tipo === 'simNao' || c.tipo === 'grupo') && (
        <select value={valor} onChange={(e) => aoMudar(e.target.value)}>
          {c.opcoes!.map((o) => (
            <option key={o.valor} value={o.valor}>
              {o.nome}
            </option>
          ))}
        </select>
      )}
      {c.tipo === 'area' && <textarea rows={6} {...comum} onChange={(e) => aoMudar(e.target.value)} />}
      {c.tipo === 'texto' && <input {...comum} autoFocus={foco} autoComplete="off" onChange={(e) => aoMudar(e.target.value)} />}
      {c.tipo === 'numero' && (
        <input
          type="number"
          inputMode={c.passo ? 'decimal' : 'numeric'}
          value={valor}
          min={c.min}
          max={c.max}
          step={c.passo ?? 1}
          required={!c.opcional}
          onChange={(e) => aoMudar(e.target.value)}
        />
      )}
    </label>
  )
}
