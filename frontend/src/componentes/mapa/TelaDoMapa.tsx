import type { ReactNode } from 'react'
import { BotaoDeModo } from '../BotaoDeModo'
import mundos from './mundos.svg?raw'
import estilo from './TelaDoMapa.module.css'

/**
 * A tela de fora do portal: o mapa ocupa a janela inteira e um pergaminho fica por cima dele.
 * Serve para entrar, criar conta e abrir um convite de D&D.
 */
export function TelaDoMapa({ children, logoEhTitulo = false }: { children: ReactNode; logoEhTitulo?: boolean }) {
  const Logo = logoEhTitulo ? 'h1' : 'p'
  return (
    <div className={estilo.tela}>
      {/* O desenho é um arquivo do próprio projeto; as cores dele são variáveis do tema. */}
      <div className={estilo.mapa} aria-hidden="true" dangerouslySetInnerHTML={{ __html: mundos }} />
      <div className={estilo.moldura} aria-hidden="true" />
      <header className={estilo.cabecalho}>
        <Logo className={estilo.logo}>FlyRPG</Logo>
        <p className={estilo.frase}>Fichas, campanhas e mesa de RPG.</p>
      </header>
      <BotaoDeModo className={estilo.modo} />
      <main className={estilo.lugar}>{children}</main>
    </div>
  )
}
