import type { OrigemDoConteudo } from '../../api/tipos'

type Props = { origem: OrigemDoConteudo; duplicar: () => void; editar: () => void; apagar: () => void; ocupado?: boolean }

/** O que dá para fazer com um conteúdo, no próprio item: duplicar qualquer um; editar e apagar só os meus. */
export function AcoesDoConteudo({ origem, duplicar, editar, apagar, ocupado }: Props) {
  return (
    <>
      <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={duplicar}>
        Duplicar
      </button>
      {origem === 'MEU' && (
        <>
          <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={editar}>
            Editar
          </button>
          <button type="button" className="ds-botao ds-botao--perigo ds-botao--pequeno" disabled={ocupado} onClick={apagar}>
            Apagar
          </button>
        </>
      )}
    </>
  )
}
