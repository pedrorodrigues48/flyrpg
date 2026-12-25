/** O minimapa de uma masmorra, como num jogo (cada casa = 24px). */
export function MapaDaMasmorra({ className }: { className?: string }) {
  const parede = { fill: 'var(--ds-sup-fundo)', stroke: 'var(--ds-sup-acento)', strokeWidth: 2, strokeLinejoin: 'round' as const }
  const porta = { fill: 'var(--ds-sup-fundo)', stroke: 'var(--ds-sup-acento)', strokeWidth: 2 }
  const numero = { fill: 'var(--ds-sup-fraco)', fontFamily: 'var(--ds-fonte-dados)', fontWeight: 800, fontSize: 22 }
  return (
    <svg className={className} viewBox="0 0 480 360" role="img" aria-label="Mapa de uma masmorra com quatro salas">
      {/* corredores primeiro, as salas por cima escondem as emendas */}
      <path d="M96 144h24v72H96zM216 72h72v24h-72zM360 168h24v72h-24z" {...parede} />
      {/* 1: entrada */}
      <rect x="48" y="216" width="120" height="96" {...parede} />
      {/* 2: salão */}
      <rect x="24" y="48" width="192" height="96" {...parede} />
      {/* 3: sala das colunas */}
      <rect x="288" y="24" width="144" height="144" {...parede} />
      {/* 4: cripta */}
      <rect x="288" y="240" width="168" height="96" {...parede} />
      {/* colunas */}
      {[
        [324, 60],
        [384, 60],
        [324, 120],
        [384, 120],
      ].map(([x, y]) => (
        <rect key={`${x}-${y}`} x={x} y={y} width="12" height="12" fill="var(--ds-sup-borda)" />
      ))}
      {/* portas */}
      <rect x="99" y="210" width="18" height="12" {...porta} />
      <rect x="99" y="138" width="18" height="12" {...porta} />
      <rect x="210" y="75" width="12" height="18" {...porta} />
      <rect x="363" y="234" width="18" height="12" {...porta} />
      {/* escada descendo na entrada */}
      <path d="M60 288h36M60 276h36M60 264h36M60 252h36" stroke="var(--ds-sup-borda)" strokeWidth="2" />
      {/* o tesouro marcado em âmbar, a cor dos dados */}
      <path d="M414 282l20 20M434 282l-20 20" stroke="var(--ds-sup-texto)" strokeWidth="4" strokeLinecap="round" />
      <text x="128" y="300" {...numero}>1</text>
      <text x="36" y="76" {...numero}>2</text>
      <text x="300" y="52" {...numero}>3</text>
      <text x="300" y="268" {...numero}>4</text>
    </svg>
  )
}
