import estilo from './Carregando.module.css'

/** O esqueleto do que vai aparecer. Só surge se demorar um pouco: numa resposta rápida ele nem pisca. */
export function Carregando({ texto = 'Carregando…' }: { texto?: string }) {
  return (
    <div className={estilo.esqueleto} role="status">
      <span className="so-leitor">{texto}</span>
      <span className={estilo.titulo} aria-hidden="true" />
      <span className={estilo.linha} aria-hidden="true" />
      <span className={estilo.linha} aria-hidden="true" />
      <span className={estilo.linha} aria-hidden="true" />
    </div>
  )
}
