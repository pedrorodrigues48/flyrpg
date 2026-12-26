import { useRef, type ReactNode } from 'react'

type Props = { children: ReactNode; rotulo: string; className: string; desabilitado?: boolean; aoEscolher: (texto: string) => Promise<unknown> }

/** Um botão que abre a escolha de um arquivo JSON e devolve o texto dele. */
export function BotaoDeArquivo({ children, rotulo, className, desabilitado, aoEscolher }: Props) {
  const campo = useRef<HTMLInputElement>(null)
  return (
    <>
      <button type="button" className={className} disabled={desabilitado} onClick={() => campo.current?.click()}>
        {children}
      </button>
      <input
        ref={campo}
        type="file"
        hidden
        accept=".json,application/json"
        aria-label={rotulo}
        onChange={(e) => {
          const escolhido = e.target.files?.[0]
          if (!escolhido) return
          void escolhido
            .text()
            .then(aoEscolher)
            .finally(() => {
              // Para dar para escolher o mesmo arquivo depois de arrumar
              if (campo.current) campo.current.value = ''
            })
        }}
      />
    </>
  )
}
