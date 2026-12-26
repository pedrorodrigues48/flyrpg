// Quando é a sessão, do jeito que se fala: "hoje às 19h", "sábado às 19h30", "12 de março às 20h".

const DIA = 24 * 60 * 60 * 1000
const diaDaSemana = new Intl.DateTimeFormat('pt-BR', { weekday: 'long' })
const diaEMes = new Intl.DateTimeFormat('pt-BR', { day: 'numeric', month: 'long' })
const diaMesEAno = new Intl.DateTimeFormat('pt-BR', { day: 'numeric', month: 'long', year: 'numeric' })

const meiaNoite = (d: Date) => new Date(d.getFullYear(), d.getMonth(), d.getDate()).getTime()

export function quandoVai(data: Date, agora = new Date()): string {
  const dias = Math.round((meiaNoite(data) - meiaNoite(agora)) / DIA)
  const minutos = data.getMinutes()
  const hora = `${data.getHours()}h${minutos ? String(minutos).padStart(2, '0') : ''}`
  return `${dia(data, dias, agora)} às ${hora}`
}

function dia(data: Date, dias: number, agora: Date): string {
  if (dias === 0) return 'hoje'
  if (dias === 1) return 'amanhã'
  if (dias === -1) return 'ontem'
  if (dias > 1 && dias < 7) return diaDaSemana.format(data)
  return (data.getFullYear() === agora.getFullYear() ? diaEMes : diaMesEAno).format(data)
}
