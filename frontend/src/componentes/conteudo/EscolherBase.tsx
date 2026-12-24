type Props = { bases: string[]; nomes: Map<string, string>; valor: string; aoMudar: (base: string) => void }

/** A "Arma +1" pode ser qualquer arma: aqui se escolhe qual. */
export function EscolherBase({ bases, nomes, valor, aoMudar }: Props) {
  return (
    <label className="ds-campo">
      <span>Feito de</span>
      <select value={valor} onChange={(e) => aoMudar(e.target.value)}>
        {bases
          .map((b) => ({ codigo: b, nome: nomes.get(b) ?? b }))
          .sort((a, b) => a.nome.localeCompare(b.nome, 'pt'))
          .map((b) => (
            <option key={b.codigo} value={b.codigo}>
              {b.nome}
            </option>
          ))}
      </select>
    </label>
  )
}
