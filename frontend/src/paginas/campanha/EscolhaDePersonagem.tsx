import { Link } from 'react-router'
import { personagens } from '../../api/fly'
import { agentes } from '../../api/op'
import type { Sistema } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { ENDERECO } from '../../sistemas/endereco'
import { PALAVRAS } from '../../sistemas/palavras'
import { classesENivel } from '../../util/formato'
import { useCarregar } from '../../util/usarDados'

type Props = { sistema: Sistema; escolhido: number | null; escolher: (personagemId: number | null) => void; ocupado?: boolean }

const MEUS: Record<Sistema, () => Promise<{ id: number; nome: string; resumo: string }[]>> = {
  DND_5E: async () => (await personagens.listar()).map((p) => ({ id: p.id, nome: p.nome, resumo: classesENivel(p) })),
  OP: async () => (await agentes.listar()).map((a) => ({ id: a.id, nome: a.nome, resumo: `${a.nomeDaClasse}, NEX ${a.nex}%` })),
}

/** Com qual dos meus personagens eu jogo. Usado no convite e na página da campanha. */
export function EscolhaDePersonagem({ sistema, escolhido, escolher, ocupado }: Props) {
  const meus = useCarregar(MEUS[sistema], `personagens-da-mesa-${sistema}`)
  const palavras = PALAVRAS[sistema]

  if (!meus.dados) return meus.erro ? <Erro erro={meus.erro} /> : <Carregando />
  if (meus.dados.length === 0) {
    return (
      <p>
        {/* O convite não tem sistema no endereço: o link vai inteiro */}
        Você ainda não tem {palavras.personagens.toLowerCase()}. <Link to={`${ENDERECO[sistema]}/personagens/novo`}>Crie o primeiro</Link> e volte aqui.
      </p>
    )
  }
  return (
    <label className="ds-campo">
      <span>{palavras.personagem}</span>
      <select value={escolhido ?? ''} disabled={ocupado} onChange={(e) => escolher(Number(e.target.value) || null)}>
        <option value="">Escolher depois</option>
        {meus.dados.map((p) => (
          <option key={p.id} value={p.id}>
            {p.nome} ({p.resumo})
          </option>
        ))}
      </select>
    </label>
  )
}
