export function Carregando({ texto = 'Carregando…' }: { texto?: string }) {
  return (
    <p className="discreto" role="status" style={{ padding: '24px 0' }}>
      {texto}
    </p>
  )
}
