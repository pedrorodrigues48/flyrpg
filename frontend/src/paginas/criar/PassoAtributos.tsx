import type { Atributo, Atributos, MetodoDeAtributos, Raca, Previa, RolagemDeAtributos } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { ATRIBUTOS, infoDoAtributo, sinal } from '../../util/formato'
import { MAXIMO_DA_COMPRA, MINIMO_DA_COMPRA, PONTOS_DA_COMPRA, pontosGastos } from '../../util/regras'
import type { ErroDaApi } from '../../api/cliente'
import estilo from './CriarPersonagem.module.css'

export type Distribuicao = Partial<Record<Atributo, number>>

type Props = {
  raca: Raca | undefined
  metodo: MetodoDeAtributos
  trocarMetodo: (metodo: MetodoDeAtributos) => void
  /** Os valores para distribuir: os padrão ou os rolados. */
  valores: number[]
  distribuicao: Distribuicao
  distribuir: (atributo: Atributo, indice: number | undefined) => void
  compra: Atributos
  comprar: (atributo: Atributo, valor: number) => void
  rolagem: RolagemDeAtributos | null
  rolar: () => void
  rolando: boolean
  erroDaRolagem: ErroDaApi | null
  escolhidosDaRaca: Atributo[]
  escolherDaRaca: (atributo: Atributo, marcado: boolean) => void
  base: Partial<Atributos>
  /** Os totais, já com a raça. */
  previa?: Previa
}

const METODOS: { valor: MetodoDeAtributos; nome: string; explica: string }[] = [
  { valor: 'VALORES_PADRAO', nome: 'Valores padrão', explica: 'Distribua 15, 14, 13, 12, 10 e 8 entre os atributos.' },
  { valor: 'COMPRA_DE_PONTOS', nome: 'Compra de pontos', explica: 'Gaste 27 pontos; cada atributo vai de 8 a 15.' },
  { valor: 'ROLAGEM', nome: 'Rolagem', explica: 'O servidor rola 4d6 seis vezes e descarta o menor dado de cada.' },
]

export function PassoAtributos(props: Props) {
  const { raca, metodo, base } = props
  const gastos = metodo === 'COMPRA_DE_PONTOS' ? pontosGastos(props.compra) : 0
  const escolhas = raca?.atributosAEscolher ?? 0

  return (
    <div className={estilo.passo}>
      <fieldset className={estilo.opcoesEmLinha}>
        <legend>Como gerar os atributos</legend>
        {METODOS.map((m) => (
          <label key={m.valor} className={estilo.opcao} data-escolhida={metodo === m.valor || undefined}>
            <input type="radio" name="metodo" checked={metodo === m.valor} onChange={() => props.trocarMetodo(m.valor)} />
            <span className={estilo.nomeDaOpcao}>{m.nome}</span>
            <span className="discreto">{m.explica}</span>
          </label>
        ))}
      </fieldset>

      {metodo === 'COMPRA_DE_PONTOS' && (
        <p className={gastos > PONTOS_DA_COMPRA ? 'alerta' : 'aviso'} role="status">
          {gastos > PONTOS_DA_COMPRA
            ? `Gastou ${gastos} pontos, o máximo é ${PONTOS_DA_COMPRA}.`
            : `Restam ${PONTOS_DA_COMPRA - gastos} de ${PONTOS_DA_COMPRA} pontos.`}
        </p>
      )}

      {metodo === 'ROLAGEM' && !props.rolagem && (
        <div className={estilo.rolar}>
          <button type="button" className="botao" onClick={props.rolar} disabled={props.rolando}>
            {props.rolando ? 'Rolando…' : 'Rolar 4d6 seis vezes'}
          </button>
          <Erro erro={props.erroDaRolagem} />
        </div>
      )}

      {metodo === 'ROLAGEM' && props.rolagem && (
        <ol className={estilo.rolados} aria-label="Valores rolados">
          {props.rolagem.detalhes.map((v, i) => (
            <li key={i}>
              <span className="numero">{v.valor}</span>
              <span className="discreto">
                {v.dados.join(' + ')}, sem o {v.descartado}
              </span>
            </li>
          ))}
        </ol>
      )}

      {(metodo !== 'ROLAGEM' || props.rolagem) && (
        <table className={estilo.tabelaDeAtributos}>
          <thead>
            <tr>
              <th scope="col">Atributo</th>
              <th scope="col">Valor</th>
              <th scope="col">Raça</th>
              {escolhas > 0 && <th scope="col">+1 à escolha</th>}
              <th scope="col">Total</th>
            </tr>
          </thead>
          <tbody>
            {ATRIBUTOS.map((a) => {
              const daRaca = raca?.bonusDeAtributo[a.codigo] ?? 0
              const escolhido = props.escolhidosDaRaca.includes(a.codigo)
              const proibido = raca?.atributosProibidosNaEscolha.includes(a.codigo) ?? false
              const valorBase = base[a.chave]
              const total = props.previa?.atributos[a.codigo]
              return (
                <tr key={a.codigo}>
                  <th scope="row">{a.nome}</th>
                  <td>
                    {metodo === 'COMPRA_DE_PONTOS' ? (
                      <span className={estilo.contador}>
                        <button
                          type="button"
                          className="botao botao-contorno botao-pequeno"
                          aria-label={`Diminuir ${a.nome}`}
                          disabled={props.compra[a.chave] <= MINIMO_DA_COMPRA}
                          onClick={() => props.comprar(a.codigo, props.compra[a.chave] - 1)}
                        >
                          −
                        </button>
                        <span className="numero">{props.compra[a.chave]}</span>
                        <button
                          type="button"
                          className="botao botao-contorno botao-pequeno"
                          aria-label={`Aumentar ${a.nome}`}
                          disabled={props.compra[a.chave] >= MAXIMO_DA_COMPRA}
                          onClick={() => props.comprar(a.codigo, props.compra[a.chave] + 1)}
                        >
                          +
                        </button>
                      </span>
                    ) : (
                      <SeletorDeValor
                        atributo={a.codigo}
                        nome={a.nome}
                        valores={props.valores}
                        distribuicao={props.distribuicao}
                        distribuir={props.distribuir}
                      />
                    )}
                  </td>
                  <td>{daRaca ? sinal(daRaca) : ''}</td>
                  {escolhas > 0 && (
                    <td>
                      <input
                        type="checkbox"
                        aria-label={`+1 em ${a.nome}`}
                        checked={escolhido}
                        disabled={proibido || (!escolhido && props.escolhidosDaRaca.length >= escolhas)}
                        onChange={(e) => props.escolherDaRaca(a.codigo, e.target.checked)}
                      />
                    </td>
                  )}
                  <td>
                    {valorBase === undefined ? (
                      <span className="discreto">falta</span>
                    ) : (
                      total && (
                        <>
                          <span className="numero">{total.valor}</span>{' '}
                          <span className="discreto">({sinal(total.modificador)})</span>
                        </>
                      )
                    )}
                  </td>
                </tr>
              )
            })}
          </tbody>
        </table>
      )}

      {escolhas > 0 && (
        <p className="discreto">
          {raca?.nome} ganha +1 em {escolhas} atributos à sua escolha
          {raca?.atributosProibidosNaEscolha.length
            ? `, menos ${raca.atributosProibidosNaEscolha.map((a) => infoDoAtributo(a).nome).join(' e ')}`
            : ''}. Marcados:{' '}
          {props.escolhidosDaRaca.length} de {escolhas}.
        </p>
      )}
    </div>
  )
}

function SeletorDeValor(props: {
  atributo: Atributo
  nome: string
  valores: number[]
  distribuicao: Distribuicao
  distribuir: (atributo: Atributo, indice: number | undefined) => void
}) {
  const atual = props.distribuicao[props.atributo]
  const usados = new Set(
    Object.entries(props.distribuicao)
      .filter(([atributo]) => atributo !== props.atributo)
      .map(([, indice]) => indice),
  )
  return (
    <select
      aria-label={`Valor de ${props.nome}`}
      value={atual ?? ''}
      onChange={(e) => props.distribuir(props.atributo, e.target.value === '' ? undefined : Number(e.target.value))}
    >
      <option value="">Escolha</option>
      {props.valores.map((valor, indice) =>
        usados.has(indice) ? null : (
          <option key={indice} value={indice}>
            {valor}
          </option>
        ),
      )}
    </select>
  )
}
