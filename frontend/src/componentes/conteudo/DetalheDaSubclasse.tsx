import { conteudos } from '../../api/fly'
import type { DadosDeSubclasse } from '../../api/tipos'
import { useCarregar } from '../../util/usarDados'
import { TextoRico } from '../TextoRico'
import estilo from './FormularioDeConteudo.module.css'

export function DetalheDaSubclasse({ subclasse: s }: { subclasse: DadosDeSubclasse }) {
  const niveis = Object.entries(s.magias)
  return (
    <div className={estilo.editor}>
      {s.descricao && <TextoRico texto={s.descricao} />}
      {s.caracteristicas.map((c) => (
        <details key={c.codigo} className={estilo.parte}>
          <summary>
            <strong>{c.nome}</strong> <span className="ds-rotulo">{c.nivel}º nível</span>
          </summary>
          <TextoRico texto={c.descricao} />
        </details>
      ))}
      {niveis.length > 0 && <Magias niveis={niveis} soNaLista={s.soNaLista} />}
    </div>
  )
}

function Magias({ niveis, soNaLista }: { niveis: [string, string[]][]; soNaLista: boolean }) {
  const { dados } = useCarregar(() => conteudos.listar('MAGIA'), 'conteudos-MAGIA')
  const nome = (codigo: string) => dados?.find((m) => m.codigo === codigo)?.nome ?? codigo
  return (
    <div>
      <p className="ds-rotulo">{soNaLista ? 'Magias que entram na sua lista' : 'Magias sempre preparadas'}</p>
      <ul>
        {niveis.map(([nivel, codigos]) => (
          <li key={nivel}>
            {nivel}º nível: {codigos.map(nome).join(', ')}
          </li>
        ))}
      </ul>
    </div>
  )
}
