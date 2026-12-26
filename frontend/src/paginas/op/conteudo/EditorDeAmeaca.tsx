import type { AcaoDaAmeaca, CatalogoDoOp, DefesaDaAmeaca } from '../../../api/op'
import { daLista, emLista } from '../../../componentes/conteudo/campos'
import estilo from '../../../componentes/conteudo/FormularioDeConteudo.module.css'

type Props = { valor: string; aoMudar: (valor: string) => void; catalogo: CatalogoDoOp }

const ACAO: AcaoDaAmeaca = { nome: '', execucao: 'Padrão', ataque: null, dano: null, tipoDeDano: null, descricao: '' }
const ATAQUE = { dados: 1, bonus: 0, margem: 20, multiplicador: 2, alcance: null }

/** Os ataques e as habilidades. Um ataque vira um botão de rolar na mesa do mestre. */
export function EditorDeAcoes({ valor, aoMudar, catalogo }: Props) {
  const acoes = daLista<AcaoDaAmeaca>(valor)
  const trocar = (i: number, novo: Partial<AcaoDaAmeaca>) => aoMudar(emLista(acoes.map((a, j) => (i === j ? { ...a, ...novo } : a))))

  return (
    <div role="group" aria-label="Ações e habilidades" className={estilo.editor}>
      {acoes.map((a, i) => {
        const ataque = (novo: Partial<typeof ATAQUE>) => trocar(i, { ataque: { ...ATAQUE, ...a.ataque, ...novo } })
        return (
          <fieldset key={i} className={estilo.parte}>
            <legend>{a.nome || `Ação ${i + 1}`}</legend>
            <div className={estilo.linha}>
              <label className="ds-campo">
                <span>Nome da ação</span>
                <input value={a.nome} required maxLength={80} autoComplete="off" placeholder="Mordida" onChange={(e) => trocar(i, { nome: e.target.value })} />
              </label>
              <label className="ds-campo">
                <span>Execução</span>
                <select value={a.execucao ?? ''} onChange={(e) => trocar(i, { execucao: e.target.value || null })}>
                  {['Padrão', 'Movimento', 'Completa', 'Livre', 'Reação'].map((x) => <option key={x}>{x}</option>)}
                  <option value="">Sempre vale</option>
                </select>
              </label>
              <label className="ds-campo">
                <span>É um ataque?</span>
                <select value={a.ataque ? 'sim' : ''} onChange={(e) => trocar(i, { ataque: e.target.value ? ATAQUE : null })}>
                  <option value="">Não</option>
                  <option value="sim">Sim</option>
                </select>
              </label>
            </div>
            {a.ataque && (
              <div className={estilo.linha}>
                <Numero rotulo="Quantos d20" valor={a.ataque.dados} minimo={1} maximo={20} mudar={(dados) => ataque({ dados })} />
                <Numero rotulo="Bônus" valor={a.ataque.bonus} minimo={-50} maximo={99} mudar={(bonus) => ataque({ bonus })} />
                <Numero rotulo="Crítico a partir de" valor={a.ataque.margem} minimo={2} maximo={20} mudar={(margem) => ataque({ margem })} />
                <Numero rotulo="Crítico vezes" valor={a.ataque.multiplicador} minimo={2} maximo={10} mudar={(multiplicador) => ataque({ multiplicador })} />
              </div>
            )}
            <div className={estilo.linha}>
              <label className="ds-campo">
                <span>Dano (opcional)</span>
                <input value={a.dano ?? ''} maxLength={30} autoComplete="off" placeholder="2d6+3" onChange={(e) => trocar(i, { dano: e.target.value || null })} />
              </label>
              <label className="ds-campo">
                <span>Tipo de dano</span>
                <select value={a.tipoDeDano ?? ''} onChange={(e) => trocar(i, { tipoDeDano: e.target.value || null })}>
                  <option value="">Sem tipo</option>
                  {catalogo.danos.map((d) => (
                    <option key={d.codigo} value={d.codigo}>
                      {d.nome}
                    </option>
                  ))}
                </select>
              </label>
            </div>
            <label className="ds-campo">
              <span>O que faz (opcional)</span>
              <textarea rows={2} value={a.descricao ?? ''} maxLength={10000} onChange={(e) => trocar(i, { descricao: e.target.value })} />
            </label>
            <div>
              <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => aoMudar(emLista(acoes.filter((_, j) => j !== i)))}>
                Tirar {a.nome || 'esta ação'}
              </button>
            </div>
          </fieldset>
        )
      })}
      <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => aoMudar(emLista([...acoes, ACAO]))}>
        Somar ação ou habilidade
      </button>
    </div>
  )
}

function Numero({ rotulo, valor, minimo, maximo, mudar }: { rotulo: string; valor: number; minimo: number; maximo: number; mudar: (n: number) => void }) {
  return (
    <label className="ds-campo">
      <span>{rotulo}</span>
      <input type="number" required min={minimo} max={maximo} value={valor} onChange={(e) => mudar(Number(e.target.value))} />
    </label>
  )
}

const CLASSES = { RESISTENTE: 'Resiste', IMUNE: 'É imune', VULNERAVEL: 'É vulnerável' }

/** Contra que danos ela se defende: é o que a API usa para descontar do golpe. */
export function EditorDeResistencias({ valor, aoMudar, catalogo }: Props) {
  const defesas = daLista<DefesaDaAmeaca>(valor)
  const trocar = (i: number, novo: Partial<DefesaDaAmeaca>) => aoMudar(emLista(defesas.map((d, j) => (i === j ? { ...d, ...novo } : d))))
  return (
    <div role="group" aria-label="Resistências" className={estilo.editor}>
      {defesas.map((d, i) => (
        <fieldset key={i} className={estilo.parte}>
          <legend className="so-leitor">Resistência {i + 1}</legend>
          <div className={estilo.linha}>
            <label className="ds-campo">
              <span>Como</span>
              <select
                value={d.classe}
                onChange={(e) => trocar(i, { classe: e.target.value as DefesaDaAmeaca['classe'], valor: e.target.value === 'RESISTENTE' ? 5 : 0 })}
              >
                {Object.entries(CLASSES).map(([codigo, nome]) => (
                  <option key={codigo} value={codigo}>
                    {nome}
                  </option>
                ))}
              </select>
            </label>
            {d.classe === 'RESISTENTE' && <Numero rotulo="Quanto tira do dano" valor={d.valor} minimo={1} maximo={999} mudar={(v) => trocar(i, { valor: v })} />}
          </div>
          <fieldset className={estilo.marcas}>
            <legend>Contra que danos</legend>
            {catalogo.danos.map((x) => (
              <label key={x.codigo}>
                <input
                  type="checkbox" checked={d.danos.includes(x.codigo)} disabled={d.danos.length === 1 && d.danos.includes(x.codigo)}
                  onChange={(e) => trocar(i, { danos: e.target.checked ? [...d.danos, x.codigo] : d.danos.filter((y) => y !== x.codigo) })}
                />
                {x.nome}
              </label>
            ))}
          </fieldset>
          <div>
            <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => aoMudar(emLista(defesas.filter((_, j) => j !== i)))}>
              Tirar resistência
            </button>
          </div>
        </fieldset>
      ))}
      <button
        type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno"
        onClick={() => aoMudar(emLista([...defesas, { classe: 'RESISTENTE', danos: ['CORTE'], valor: 5 } satisfies DefesaDaAmeaca]))}
      >
        Somar uma resistência
      </button>
    </div>
  )
}
