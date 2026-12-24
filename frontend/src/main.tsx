import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router'
// A base vem antes de tudo: assim os estilos de cada componente, carregados depois, valem por cima dela.
import './estilo/base.css'
// O design system novo (fontes, tokens e componentes .ds-*), por cima da base antiga.
import './styles/index.css'
import { App } from './App'
import { ProvedorDeSessao } from './sessao/ProvedorDeSessao'
import { lerAparencia } from './tema/aparencia'
import { TelaQuebrada } from './componentes/TelaQuebrada'
import { esperarConviteParaInstalar } from './util/instalar'

lerAparencia()
esperarConviteParaInstalar()

// Só no app de verdade (npm run build): no modo de desenvolvimento, telas guardadas atrapalhariam ver as mudanças
if (import.meta.env.PROD && 'serviceWorker' in navigator) void navigator.serviceWorker.register('/sw.js')

createRoot(document.getElementById('raiz')!).render(
  <StrictMode>
    <TelaQuebrada>
      <BrowserRouter>
        <ProvedorDeSessao>
          <App />
        </ProvedorDeSessao>
      </BrowserRouter>
    </TelaQuebrada>
  </StrictMode>,
)
