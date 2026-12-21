import type { ErroDaApi } from '../api/cliente'

/** Mostra o que a API respondeu de errado, com cada regra quebrada numa linha. */
export function Erro({ erro }: { erro: ErroDaApi | null | undefined }) {
  if (!erro) return null
  return (
    <div className="alerta" role="alert">
      {erro.mensagens.length === 1 ? (
        <p>{erro.mensagens[0]}</p>
      ) : (
        <ul>
          {erro.mensagens.map((mensagem) => (
            <li key={mensagem}>{mensagem}</li>
          ))}
        </ul>
      )}
    </div>
  )
}
