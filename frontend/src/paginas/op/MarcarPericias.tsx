import type { CatalogoDoOp } from '../../api/op'
import estilo from './MarcarPericias.module.css'

type Props = {
  titulo: string
  catalogo: CatalogoDoOp
  opcoes: string[]
  marcadas: string[]
  limite: number
  mudar: (pericias: string[]) => void
}

export function MarcarPericias({ titulo, catalogo, opcoes, marcadas, limite, mudar }: Props) {
  const lista = catalogo.pericias.filter((p) => opcoes.includes(p.codigo)).sort((a, b) => a.nome.localeCompare(b.nome, 'pt'))
  return (
    <fieldset className={estilo.pericias}>
      <legend>
        {titulo} ({marcadas.length} de {limite})
      </legend>
      {lista.map((p) => {
        const marcada = marcadas.includes(p.codigo)
        return (
          <label key={p.codigo} data-marcada={marcada || undefined}>
            <input
              type="checkbox"
              className="ds-marca"
              checked={marcada}
              disabled={!marcada && marcadas.length >= limite}
              onChange={() => mudar(marcada ? marcadas.filter((c) => c !== p.codigo) : [...marcadas, p.codigo])}
            />
            <span>{p.nome}</span>
            <small>{p.siglaDoAtributo}</small>
          </label>
        )
      })}
    </fieldset>
  )
}
