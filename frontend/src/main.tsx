import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router'
// A base vem antes de tudo: assim os estilos de cada componente, carregados depois, valem por cima dela.
import './estilo/base.css'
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
