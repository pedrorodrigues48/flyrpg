import { conteudos } from '../../api/fly'
import { useCarregar } from '../../util/usarDados'
import { circuloEscrito, porCirculo } from './magias'
import estilo from './FormularioDeConteudo.module.css'

type Props = { rotulo: string; valor: string; nivelInicial: number; aoMudar: (valor: string) => void }
type Linha = { nivel: number; magia: string }

/** As magias que a subclasse dá e em que nível: guardadas como { "3": ["bencao"] }. */
export function EditorDeMagiasPorNivel({ rotulo, valor, nivelInicial, aoMudar }: Props) {
  const { dados } = useCarregar(() => conteudos.listar('MAGIA'), 'conteudos-MAGIA')
  const linhas: Linha[] = Object.entries(valor ? (JSON.parse(valor) as Record<string, string[]>) : {})
    .flatMap(([nivel, magias]) => magias.map((magia) => ({ nivel: Number(nivel), magia })))
  const magias = [...(dados ?? [])].sort(porCirculo)

  function guardar(novas: Linha[]) {
    const mapa: Record<string, string[]> = {}
    for (const l of novas) (mapa[l.nivel] ??= []).push(l.magia)
    aoMudar(novas.length ? JSON.stringify(mapa) : '')
  }
  const trocar = (i: number, nova: Partial<Linha>) => guardar(linhas.map((l, j) => (i === j ? { ...l, ...nova } : l)))

  return (
    <div role="group" aria-label={rotulo} className={estilo.editor}>
      <span className={estilo.rotulo}>{rotulo}</span>
      {linhas.map((l, i) => (
        <div key={i} className={estilo.efeito}>
          <label className="ds-campo">
            <span>Nível</span>
            <select value={l.nivel} onChange={(e) => trocar(i, { nivel: Number(e.target.value) })}>
              {Array.from({ length: 20 }, (_, n) => <option key={n} value={n + 1}>{n + 1}º</option>)}
            </select>
          </label>
          <label className="ds-campo">
            <span>Magia</span>
            <select value={l.magia} onChange={(e) => trocar(i, { magia: e.target.value })}>
              {!magias.some((m) => m.codigo === l.magia) && <option value={l.magia}>{l.magia}</option>}
              {magias.map((m) => (
                <option key={m.codigo} value={m.codigo}>
                  {m.nome} ({circuloEscrito(m.dados.circulo)})
                </option>
              ))}
            </select>
          </label>
          <button type="button" className="ds-botao ds-botao--contorno" onClick={() => guardar(linhas.filter((_, j) => j !== i))}>
            Tirar
          </button>
        </div>
      ))}
      <button
        type="button"
        className="ds-botao ds-botao--contorno ds-botao--pequeno"
        disabled={!dados}
        onClick={() => guardar([...linhas, { nivel: linhas.at(-1)?.nivel ?? nivelInicial, magia: magias[0]!.codigo }])}
      >
        Somar magia
      </button>
    </div>
  )
}
