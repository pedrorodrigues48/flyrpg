import { caracteristicas as api } from '../../api/fly'
import type { Caracteristicas } from '../../api/tipos'
import { useAcao } from '../../util/usarDados'
import type { AcaoDeUso } from './Contador'
import { useDoPersonagem } from './contexto'

/** Executa uma mudança nas características e atualiza a ficha inteira: quase tudo nela pode ter mudado. */
export function useMudarCaracteristicas() {
  const { id, trocarCaracteristicas } = useDoPersonagem()
  const acao = useAcao()

  async function mudar(pedido: () => Promise<Caracteristicas>): Promise<boolean> {
    const novas = await acao.executar(pedido)
    if (novas) trocarCaracteristicas(novas)
    return novas !== undefined
  }

  return {
    ocupado: acao.ocupado,
    erro: acao.erro,
    limparErro: acao.limparErro,
    mudar,
    agir: (qual: AcaoDeUso, chave: string, quantidade: number) => void mudar(() => api.agir(id, qual, chave, quantidade)),
  }
}
