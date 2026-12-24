import { useMemo, useState } from 'react'
import type { CaracteristicasDaClasse } from '../../api/tipos'
import { AcoesDoConteudo } from '../../componentes/conteudo/AcoesDoConteudo'
import { FormularioDeConteudo } from '../../componentes/conteudo/FormularioDeConteudo'
import { ListaDeConteudo } from '../../componentes/conteudo/ListaDeConteudo'
import { camposDaSubclasse, entradaDeSubclasse } from '../../componentes/conteudo/subclasses'
import { DetalheDaSubclasse } from '../../componentes/conteudo/DetalheDaSubclasse'
import { useConteudo } from '../../componentes/conteudo/usarConteudo'
import { Erro } from '../../componentes/Erro'
import secoes from './Secoes.module.css'

type Props = { de: CaracteristicasDaClasse; ocupado: boolean; escolher: (codigo: string) => void; fechar: () => void }

/** As subclasses desta classe: as do SRD, as minhas e as das campanhas, com "Criar" no mesmo lugar. */
export function EscolherSubclasse({ de, ocupado, escolher, fechar }: Props) {
  const campos = useMemo(() => camposDaSubclasse(de.classe.codigo, de.subclasseNoNivel), [de.classe.codigo, de.subclasseNoNivel])
  const subclasses = useConteudo('SUBCLASSE', campos)
  const [busca, setBusca] = useState('')

  if (subclasses.rascunho) {
    return (
      <FormularioDeConteudo
        key={`${subclasses.rascunho.id}-${subclasses.rascunho.valores.nome}`}
        singular="subclasse"
        campos={campos}
        inicial={subclasses.rascunho}
        aoSalvar={(pedido) => void subclasses.salvar(pedido).then((salva) => salva && setBusca(salva.nome))}
        cancelar={subclasses.cancelar}
        ocupado={subclasses.ocupado}
        erro={subclasses.erro}
      />
    )
  }
  if (!subclasses.lista.dados) {
    return subclasses.lista.erro ? <Erro erro={subclasses.lista.erro} /> : <p className="ds-rotulo">Carregando...</p>
  }
  return (
    <div className={secoes.secao}>
      <h3 className="ds-titulo">Escolher: {de.nomeDaSubclasse}</h3>
      {de.subclasse && (
        <p className="ds-rotulo">Trocar apaga o que você escolheu e gastou nas características de {de.subclasse.nome}.</p>
      )}
      <Erro erro={subclasses.erro} />
      <ListaDeConteudo
        singular="subclasse"
        entradas={subclasses.lista.dados.filter((s) => s.dados.classe === de.classe.codigo).map(entradaDeSubclasse)}
        busca={busca}
        aoBuscar={setBusca}
        aberta={subclasses.aberta}
        aoAbrir={subclasses.abrir}
        aoCriar={subclasses.criar}
        detalhe={(s) => (
          <>
            <DetalheDaSubclasse subclasse={s.dados} />
            <div className={secoes.acoesDoConteudo}>
              <button
                type="button"
                className="ds-botao ds-botao--pequeno"
                disabled={ocupado || s.codigo === de.subclasse?.codigo}
                onClick={() => escolher(s.codigo)}
              >
                {s.codigo === de.subclasse?.codigo ? 'É a sua' : `Escolher ${s.nome}`}
              </button>
              <AcoesDoConteudo
                origem={s.origem}
                duplicar={() => subclasses.duplicar(s)}
                editar={() => subclasses.editar(s)}
                apagar={() => void subclasses.apagar(s)}
                ocupado={subclasses.ocupado}
              />
            </div>
          </>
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
