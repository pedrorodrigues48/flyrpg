import { useState } from 'react'
import { caracteristicas as api } from '../../api/fly'
import type { OpcoesDaCaracteristica } from '../../api/tipos'
import { circuloEscrito } from '../../componentes/conteudo/magias'
import { Erro } from '../../componentes/Erro'
import { TextoRico } from '../../componentes/TextoRico'
import { normalizar } from '../../util/monstros'
import { useCarregar } from '../../util/usarDados'
import { useDoPersonagem } from './contexto'
import estilo from './Caracteristicas.module.css'
import secoes from './Secoes.module.css'
import { useMudarCaracteristicas } from './usarCaracteristicas'

const COM_BUSCA = 12

export function EscolherOpcoes({ chave, fechar }: { chave: string; fechar: () => void }) {
  const { id } = useDoPersonagem()
  const { dados, erro } = useCarregar(() => api.opcoes(id, chave), chave)
  if (!dados) return erro ? <Erro erro={erro} /> : <p className="ds-rotulo">Carregando...</p>
  return <Lista de={dados} fechar={fechar} />
}

function Lista({ de, fechar }: { de: OpcoesDaCaracteristica; fechar: () => void }) {
  const { id } = useDoPersonagem()
  const { ocupado, erro, mudar } = useMudarCaracteristicas()
  const [marcadas, setMarcadas] = useState(() => de.opcoes.filter((o) => o.escolhida).map((o) => o.codigo))
  const [busca, setBusca] = useState('')
  const termo = normalizar(busca.trim())
  const visiveis = de.opcoes.filter((o) => !termo || normalizar(o.nome).includes(termo))

  function alternar(codigo: string) {
    // Com uma vaga só, marcar outra já troca
    setMarcadas((atuais) =>
      atuais.includes(codigo) ? atuais.filter((c) => c !== codigo) : de.quantas === 1 ? [codigo] : [...atuais, codigo],
    )
  }

  async function salvar() {
    if (await mudar(() => api.escolher(id, de.chave, marcadas))) fechar()
  }

  return (
    <div className={estilo.opcoes} role="group" aria-label={`Escolher ${de.nome}`}>
      <p role="status" className="ds-rotulo">
        {marcadas.length} de {de.quantas}
      </p>
      {de.opcoes.length > COM_BUSCA && (
        <label className="ds-campo">
          <span>Buscar</span>
          <input value={busca} onChange={(e) => setBusca(e.target.value)} autoComplete="off" />
        </label>
      )}
      <ul>
        {visiveis.map((o) => {
          const marcada = marcadas.includes(o.codigo)
          const cabe = marcadas.length < de.quantas || de.quantas === 1
          return (
            <li key={o.codigo}>
              <label className={estilo.opcao}>
                <input
                  type="checkbox"
                  className="ds-marca"
                  checked={marcada}
                  disabled={!marcada && (!cabe || o.motivo !== null)}
                  onChange={() => alternar(o.codigo)}
                />
                <span>
                  {o.nome}
                  {o.circulo !== null && <small> {circuloEscrito(o.circulo)}</small>}
                  {o.motivo && !marcada && <small className={estilo.motivo}> {o.motivo}</small>}
                </span>
              </label>
              {o.descricao && (
                <details className={estilo.sobre}>
                  <summary aria-label={`Ler ${o.nome}`}>Ler</summary>
                  <TextoRico texto={o.descricao} />
                </details>
              )}
            </li>
          )
        })}
      </ul>
      {visiveis.length === 0 && <p>Nada com &quot;{busca.trim()}&quot;.</p>}
      <Erro erro={erro} />
      <div className={secoes.acoes}>
        <button type="button" className="ds-botao ds-botao--contorno" onClick={fechar}>
          Cancelar
        </button>
        <button type="button" className="ds-botao" disabled={ocupado} onClick={() => void salvar()}>
          Salvar escolha
        </button>
      </div>
    </div>
  )
}
