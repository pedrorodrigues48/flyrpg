import type { Conteudo, DadosDeTalento } from '../../api/tipos'
import { TextoRico } from '../TextoRico'
import { efeitosEscritos } from './efeitos'

export function DetalheDoTalento({ talento: t }: { talento: Conteudo<DadosDeTalento> }) {
  return (
    <>
      <TextoRico texto={t.dados.descricao} />
      {t.efeitos.length > 0 && <p>Na ficha: {efeitosEscritos(t.efeitos)}.</p>}
    </>
  )
}
