import { Component, type ReactNode } from 'react'

/** Se uma tela der erro ao desenhar, a pessoa vê o que fazer em vez de uma página em branco. */
export class TelaQuebrada extends Component<{ children: ReactNode }, { quebrou: boolean }> {
  state = { quebrou: false }

  static getDerivedStateFromError() {
    return { quebrou: true }
  }

  render() {
    if (!this.state.quebrou) return this.props.children
    return (
      <main style={{ maxWidth: 560, margin: '10vh auto', padding: 'var(--ds-4)' }}>
        <div className="alerta" role="alert">
          <p>Esta tela deu um erro. O que você já tinha salvado continua salvo.</p>
        </div>
        <p style={{ display: 'flex', gap: 'var(--ds-2)', marginTop: 'var(--ds-4)' }}>
          <button type="button" className="ds-botao" onClick={() => window.location.reload()}>
            Abrir de novo
          </button>
          <a className="ds-botao ds-botao--contorno" href="/">
            Ir para os personagens
          </a>
        </p>
      </main>
    )
  }
}
