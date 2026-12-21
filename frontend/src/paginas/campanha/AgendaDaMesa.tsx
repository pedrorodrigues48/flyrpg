import { agenda as api } from '../../api/fly'
import type { DiaDaSemana, Horario, Periodo } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { useAoVivo } from '../../mesa/contextoDaMesa'
import { useAcao, useCarregar } from '../../util/usarDados'
import folha from './Campanha.module.css'
import estilo from './AgendaDaMesa.module.css'

const DIAS: { codigo: DiaDaSemana; curto: string; nome: string }[] = [
  { codigo: 'MONDAY', curto: 'Seg', nome: 'segunda' },
  { codigo: 'TUESDAY', curto: 'Ter', nome: 'terça' },
  { codigo: 'WEDNESDAY', curto: 'Qua', nome: 'quarta' },
  { codigo: 'THURSDAY', curto: 'Qui', nome: 'quinta' },
  { codigo: 'FRIDAY', curto: 'Sex', nome: 'sexta' },
  { codigo: 'SATURDAY', curto: 'Sáb', nome: 'sábado' },
  { codigo: 'SUNDAY', curto: 'Dom', nome: 'domingo' },
]
const PERIODOS: { codigo: Periodo; nome: string }[] = [
  { codigo: 'MANHA', nome: 'Manhã' },
  { codigo: 'TARDE', nome: 'Tarde' },
  { codigo: 'NOITE', nome: 'Noite' },
]

const igual = (a: Horario, b: Horario) => a.dia === b.dia && a.periodo === b.periodo
const nomeDoDia = (codigo: DiaDaSemana) => DIAS.find((d) => d.codigo === codigo)?.nome ?? codigo
const nomeDoPeriodo = (codigo: Periodo) => PERIODOS.find((p) => p.codigo === codigo)?.nome.toLowerCase() ?? codigo

/** Cada um marca quando pode jogar; a grade mostra quantos podem em cada horário e destaca os melhores. */
export function AgendaDaMesa({ campanhaId }: { campanhaId: number }) {
  const lista = useCarregar(() => api.ver(campanhaId), `agenda-${campanhaId}`)
  const acao = useAcao()
  useAoVivo(['agenda', 'reconectou'], lista.recarregar)

  const agenda = lista.dados
  if (!agenda) return lista.erro ? <Erro erro={lista.erro} /> : null

  async function alternar(horario: Horario) {
    if (!agenda) return
    const marcado = agenda.meus.some((m) => igual(m, horario))
    const novos = marcado ? agenda.meus.filter((m) => !igual(m, horario)) : [...agenda.meus, horario]
    const nova = await acao.executar(() => api.marcar(campanhaId, novos))
    if (nova) lista.trocar(nova)
  }

  const melhores = agenda.melhores
  const maisGente = melhores[0] ? (agenda.celulas.find((c) => igual(c.horario, melhores[0]!))?.quem.length ?? 0) : 0

  return (
    <section className={`ds-folha ${folha.folha}`} aria-labelledby="agenda">
      <h2 id="agenda" className="ds-titulo">
        Agenda da mesa
      </h2>
      <p className="ds-rotulo">Marque os horários em que você pode jogar. A mesa vê o resumo na hora.</p>
      <Erro erro={acao.erro} />

      <table className={estilo.grade}>
        <thead>
          <tr>
            <th scope="col">
              <span className="so-leitor">Período</span>
            </th>
            {DIAS.map((d) => (
              <th key={d.codigo} scope="col" title={d.nome}>
                {d.curto}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {PERIODOS.map((p) => (
            <tr key={p.codigo}>
              <th scope="row">{p.nome}</th>
              {DIAS.map((d) => {
                const horario: Horario = { dia: d.codigo, periodo: p.codigo }
                const celula = agenda.celulas.find((c) => igual(c.horario, horario))
                const melhor = melhores.some((m) => igual(m, horario))
                return (
                  <td
                    key={d.codigo}
                    className={`${estilo.celula} ${melhor ? estilo.melhor : ''} ${celula?.todos ? estilo.todos : ''}`}
                    title={celula ? celula.quem.join(', ') : 'Ninguém marcou'}
                  >
                    <label>
                      <input
                        type="checkbox"
                        checked={agenda.meus.some((m) => igual(m, horario))}
                        disabled={acao.ocupado}
                        onChange={() => void alternar(horario)}
                      />
                      <span className="so-leitor">{`${d.nome}, ${p.nome.toLowerCase()}`}</span>
                      <span className={`ds-numero ${estilo.contagem}`}>{celula?.quem.length ?? 0}</span>
                    </label>
                  </td>
                )
              })}
            </tr>
          ))}
        </tbody>
      </table>

      {melhores.length > 0 ? (
        <p>
          <strong>Melhor para a mesa:</strong>{' '}
          {melhores.map((m) => `${nomeDoDia(m.dia)}, ${nomeDoPeriodo(m.periodo)}`).join(' · ')} ({maisGente} de{' '}
          {agenda.totalDeMembros} podem)
        </p>
      ) : (
        <p>Ninguém marcou horário ainda.</p>
      )}
    </section>
  )
}
