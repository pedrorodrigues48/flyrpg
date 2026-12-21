import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router'
// A base vem antes de tudo: assim os estilos de cada componente, carregados depois, valem por cima dela.
import './estilo/base.css'
// O design system novo (fontes, tokens e componentes .ds-*), por cima da base antiga.
import './styles/index.css'
import { App } from './App'
import { ProvedorDeSessao } from './sessao/ProvedorDeSessao'

createRoot(document.getElementById('raiz')!).render(
  <StrictMode>
    <BrowserRouter>
      <ProvedorDeSessao>
        <App />
      </ProvedorDeSessao>
    </BrowserRouter>
  </StrictMode>,
)
