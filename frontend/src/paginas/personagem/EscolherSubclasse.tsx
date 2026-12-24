import { useMemo } from 'react'
import type { CaracteristicasDaClasse } from '../../api/tipos'
import { DetalheDaSubclasse } from '../../componentes/conteudo/DetalheDaSubclasse'
import { ListaComCriar } from '../../componentes/conteudo/ListaComCriar'
import { camposDaSubclasse, entradaDeSubclasse } from '../../componentes/conteudo/subclasses'
import secoes from './Secoes.module.css'

type Props = { de: CaracteristicasDaClasse; ocupado: boolean; escolher: (codigo: string) => void; fechar: () => void }

/** As subclasses desta classe: as do SRD, as minhas e as das campanhas, com "Criar" no mesmo lugar. */
export function EscolherSubclasse({ de, ocupado, escolher, fechar }: Props) {
  const campos = useMemo(() => camposDaSubclasse(de.classe.codigo, de.subclasseNoNivel), [de.classe.codigo, de.subclasseNoNivel])
  return (
    <div className={secoes.secao}>
      <h3 className="ds-titulo">Escolher: {de.nomeDaSubclasse}</h3>
      {de.subclasse && (
        <p className="ds-rotulo">Trocar apaga o que você escolheu e gastou nas características de {de.subclasse.nome}.</p>
      )}
      <ListaComCriar
        tipo="SUBCLASSE"
        singular="subclasse"
        campos={campos}
        so={(s) => s.dados.classe === de.classe.codigo}
        entrada={entradaDeSubclasse}
        detalhe={(s) => <DetalheDaSubclasse subclasse={s.dados} />}
        acao={(s) => (
          <button
            type="button"
            className="ds-botao ds-botao--pequeno"
            disabled={ocupado || s.codigo === de.subclasse?.codigo}
            onClick={() => escolher(s.codigo)}
          >
            {s.codigo === de.subclasse?.codigo ? 'É a sua' : `Escolher ${s.nome}`}
          </button>
        )}
      />
      <div className={secoes.acoes}>
        <button type="button" className="ds-botao ds-botao--contorno" onClick={fechar}>
          Fechar
        </button>
      </div>
    </div>
  )
}
