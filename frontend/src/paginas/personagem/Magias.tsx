import { useState } from 'react'
import { magias as api } from '../../api/fly'
import type { MagiaConhecida, MagiaRolada, Magias as MagiasDoPersonagem } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { useBandeja } from '../../dados/contexto'
import { infoDoAtributo, plural, sinal } from '../../util/formato'
import { useAcao } from '../../util/usarDados'
import { useDoPersonagem } from './contexto'
import { EscolherMagias } from './EscolherMagias'
import { LinhaDeMagia } from './LinhaDeMagia'
import estilo from './Magias.module.css'
import secoes from './Secoes.module.css'

export function Magias() {
  const { id, magias, trocarMagias, recarregarCaracteristicas } = useDoPersonagem()
  const [editando, setEditando] = useState(false)

  if (!magias.dados) {
    if (!magias.erro) return <Carregando />
    // 422: a classe não conjura (guerreiro, ladino, bárbaro, monge)
    return magias.erro.status === 422 ? (
      <p className="folha">{magias.erro.mensagens[0]}. Nada para preparar aqui.</p>
    ) : (
      <Erro erro={magias.erro} />
    )
  }

  return editando ? (
    <EscolherMagias
      id={id}
      atual={magias.dados}
      aoTerminar={(novas) => {
        if (novas) trocarMagias(novas)
        setEditando(false)
      }}
    />
  ) : (
    <Grimorio id={id} magias={magias.dados} trocar={trocarMagias} editar={() => setEditando(true)} gastou={recarregarCaracteristicas} />
  )
}

function Grimorio(props: {
  id: number
  magias: MagiasDoPersonagem
  trocar: (m: MagiasDoPersonagem) => void
  editar: () => void
  /** Sem espaço, a conjuração pode ter gasto o uso de uma característica. */
  gastou: () => void
}) {
  const { id, magias, trocar } = props
  const acao = useAcao()
  const bandeja = useBandeja()
  const [recado, setRecado] = useState<string | null>(null)
  const [rolada, setRolada] = useState<MagiaRolada | null>(null)
  // O que foi escolhido antes e uma característica passou a dar aparece uma vez só
  const deSempre = new Set(magias.sempre.map((m) => m.codigo))
  const todas = [...magias.truques, ...magias.sempre, ...magias.magias.filter((m) => !deSempre.has(m.codigo))]
  const lista = magias.prepara ? 'preparadas' : 'conhecidas'

  async function conjurar(magia: MagiaConhecida, circulo: number, ritual: boolean) {
    setRecado(null)
    const resultado = await acao.executar(() => api.conjurar(id, magia.codigo, circulo, ritual, bandeja.modo))
    if (!resultado) return
    trocar(resultado.magias)
    if (circulo === 0 && magia.circulo > 0) props.gastou()
    mostrar(resultado.rolada)
    const partes = [
      resultado.circuloGasto > 0
        ? `Conjurou ${magia.nome} com um espaço de ${resultado.circuloGasto}º círculo.`
        : `Conjurou ${magia.nome} sem gastar espaço.`,
    ]
    const encerrada = resultado.concentracaoEncerrada
    // Conjurar de novo a mesma magia recomeça a concentração: não há o que avisar.
    if (encerrada && encerrada.codigo !== magia.codigo) partes.push(`Parou de se concentrar em ${encerrada.nome}.`)
    setRecado(partes.join(' '))
  }

  async function rolar(magia: MagiaConhecida, circulo: number) {
    setRecado(null)
    const resultado = await acao.executar(() => api.rolar(id, magia.codigo, circulo, bandeja.modo))
    if (resultado) mostrar(resultado)
  }

  function mostrar(nova: MagiaRolada | null) {
    setRolada(nova)
    // O primeiro ataque entra por último: é ele que aparece em destaque, com o 20 dourado
    for (const golpe of [...(nova?.golpes ?? [])].reverse()) {
      for (const valor of golpe.valores) if (valor.rolagem) bandeja.registrar(valor.rolagem)
      if (golpe.ataque) bandeja.registrar(golpe.ataque)
    }
  }

  async function encerrar() {
    setRecado(null)
    const novas = await acao.executar(() => api.encerrarConcentracao(id))
    if (novas) {
      trocar(novas)
      setRecado('Concentração encerrada.')
    }
  }

  return (
    <div className={secoes.secao}>
      <dl className={estilo.numeros}>
        <div>
          <dt>Atributo</dt>
          <dd>{infoDoAtributo(magias.atributo).nome}</dd>
        </div>
        <div>
          <dt>CD das magias</dt>
          <dd className="numero">{magias.cd}</dd>
        </div>
        <div>
          <dt>Ataque mágico</dt>
          <dd className="numero">{sinal(magias.bonusDeAtaque)}</dd>
        </div>
      </dl>
      {magias.espacos.length > 0 && (
        <p className="discreto">
          {magias.dePacto
            ? 'Seus espaços são de pacto: voltam no descanso curto e no longo.'
            : 'Os espaços de magia, no topo, voltam no descanso longo.'}
        </p>
      )}

      <Erro erro={acao.erro} />
      {recado && (
        <p className={secoes.resultado} role="status">
          {recado}
        </p>
      )}

      {magias.concentrandoEm && (
        <p className="aviso">
          Concentrando em <strong>{magias.concentrandoEm.nome}</strong>.{' '}
          <button type="button" className="botao-texto" disabled={acao.ocupado} onClick={() => void encerrar()}>
            Encerrar concentração
          </button>
        </p>
      )}

      <section className={`folha ${secoes.secao}`} aria-labelledby="titulo-lista">
        <div className={secoes.titulo}>
          <h2 id="titulo-lista">Truques e magias {lista}</h2>
          <button type="button" className="botao botao-contorno botao-pequeno" onClick={props.editar}>
            Mudar a lista
          </button>
        </div>
        {todas.length === 0 ? (
          <p className="discreto">
            Nenhuma magia ainda. Escolha até {plural(magias.limiteDeTruques, 'truque', 'truques')} e{' '}
            {plural(magias.limiteDeMagias, 'magia', 'magias')} em &quot;Mudar a lista&quot;.
          </p>
        ) : (
          <ul className={estilo.lista}>
            {todas.map((m) => (
              <LinhaDeMagia
                key={m.codigo}
                magia={m}
                daFicha={magias}
                ocupado={acao.ocupado}
                conjurar={conjurar}
                rolar={rolar}
                rolada={rolada?.codigo === m.codigo ? rolada : null}
              />
            ))}
          </ul>
        )}
      </section>
    </div>
  )
}
