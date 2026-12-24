import { compendio } from '../../api/fly'
import type { EquipamentoInicial, EscolhaDeEquipamento, OpcaoDeEquipamento } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { useCarregar } from '../../util/usarDados'
import estilo from './CriarPersonagem.module.css'

/** A resposta de cada pergunta, na ordem; undefined enquanto falta. */
export type Respostas = (EscolhaDeEquipamento | undefined)[]

type Props = {
  /** O código da classe ou do antecedente. */
  de: string
  nome: string
  respostas: Respostas
  responder: (respostas: Respostas) => void
}

/** O que a classe ou o antecedente dá, e as escolhas entre (a) e (b) do SRD. */
export function PassoEquipamento({ de, nome, respostas, responder }: Props) {
  const dados = useCarregar(() => compendio.equipamentoInicial(de), `equipamento-inicial-${de}`)
  if (!dados.dados) return dados.erro ? <Erro erro={dados.erro} /> : <Carregando />
  const { equipamento, nomes } = dados.dados
  const lista = (itens: EquipamentoInicial['itens']) =>
    itens.map((i) => (i.quantidade > 1 ? `${i.quantidade} × ${nomes[i.codigo]}` : nomes[i.codigo])).join(', ')
  const prontos = [lista(equipamento.itens), equipamento.po > 0 && `${equipamento.po} po`].filter(Boolean).join(', ')
  const rotulo = (o: OpcaoDeEquipamento) =>
    [o.livre && maiuscula(o.livre.nome), lista(o.itens)].filter(Boolean).join(' + ') + (o.seSouberUsar ? ' (se souber usar)' : '')

  function trocar(pergunta: number, resposta: EscolhaDeEquipamento) {
    responder(equipamento.escolhas.map((_, i) => (i === pergunta ? resposta : respostas[i])))
  }

  return (
    <section className={estilo.passo} aria-label={`Equipamento de ${nome}`}>
      <h3>{nome}</h3>
      {prontos && (
        <p>
          Já vem: <strong>{prontos}</strong>.
        </p>
      )}
      {equipamento.escolhas.map((opcoes, pergunta) => {
        const resposta = respostas[pergunta]
        const escolhida = resposta && opcoes[resposta.opcao]
        const livre = escolhida?.livre ?? (opcoes.length === 1 ? opcoes[0]!.livre : null)
        const livres = resposta?.livres ?? []
        return (
          <fieldset key={pergunta} className={estilo.equipamento}>
            <legend>{opcoes.length === 1 ? `Escolha ${opcoes[0]!.livre!.nome}` : `Escolha ${pergunta + 1}: fique com uma`}</legend>
            {opcoes.length > 1 &&
              opcoes.map((o, i) => (
                <label key={i} data-escolhida={resposta?.opcao === i || undefined}>
                  <input
                    type="radio"
                    name={`${de}-${pergunta}`}
                    checked={resposta?.opcao === i}
                    onChange={() => trocar(pergunta, { opcao: i, livres: Array<string>(o.livre?.quantidade ?? 0).fill('') })}
                  />
                  {rotulo(o)}
                </label>
              ))}
            {livre && (
              <div className={estilo.livres}>
                {Array.from({ length: livre.quantidade }, (_, i) => (
                  <label key={i} className="campo">
                    <span>{livre.quantidade > 1 ? `Qual (${i + 1})` : 'Qual'}</span>
                    <select
                      value={livres[i] ?? ''}
                      onChange={(e) => {
                        const novos = Array.from({ length: livre.quantidade }, (_v, j) => (j === i ? e.target.value : (livres[j] ?? '')))
                        trocar(pergunta, { opcao: resposta?.opcao ?? 0, livres: novos })
                      }}
                    >
                      <option value="">Escolha…</option>
                      {[...livre.codigos]
                        .sort((a, b) => nomes[a]!.localeCompare(nomes[b]!, 'pt-BR'))
                        .map((c) => (
                          <option key={c} value={c}>
                            {nomes[c]}
                          </option>
                        ))}
                    </select>
                  </label>
                ))}
              </div>
            )}
          </fieldset>
        )
      })}
    </section>
  )
}

const maiuscula = (texto: string) => texto[0]!.toUpperCase() + texto.slice(1)
