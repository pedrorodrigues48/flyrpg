import { Navigate, Outlet, Route, Routes } from 'react-router'
import { Moldura } from './componentes/Moldura'
import { ProvedorDaBandeja } from './dados/ProvedorDaBandeja'
import { Campanhas } from './paginas/campanha/Campanhas'
import { Bestiario } from './paginas/campanha/Bestiario'
import { ConteudoDaMesa } from './paginas/campanha/ConteudoDaMesa'
import { Encontros } from './paginas/campanha/Encontros'
import { Wiki } from './paginas/campanha/Wiki'
import { CalendarioDoMundo } from './paginas/campanha/CalendarioDoMundo'
import { Lojas } from './paginas/campanha/Lojas'
import { Tesouros } from './paginas/campanha/Tesouros'
import { FichaEmLeitura } from './paginas/campanha/FichaEmLeitura'
import { PaginaDoConvite } from './paginas/campanha/PaginaDoConvite'
import { PaginaDaCampanha } from './paginas/campanha/PaginaDaCampanha'
import { Ferramentas } from './paginas/Ferramentas'
import { MinhaConta } from './paginas/MinhaConta'
import { PaginaDeDados } from './paginas/PaginaDeDados'
import { Acesso } from './paginas/acesso/Acesso'
import { CriarPersonagem } from './paginas/criar/CriarPersonagem'
import { EscolherPronto } from './paginas/criar/EscolherPronto'
import { Personagens } from './paginas/Personagens'
import { Caracteristicas } from './paginas/personagem/Caracteristicas'
import { Diario } from './paginas/personagem/Diario'
import { Estado } from './paginas/personagem/Estado'
import { Ficha } from './paginas/personagem/Ficha'
import { Inventario } from './paginas/personagem/Inventario'
import { Magias } from './paginas/personagem/Magias'
import { FichaDeImpressao } from './paginas/personagem/FichaDeImpressao'
import { PaginaDoPersonagem } from './paginas/personagem/PaginaDoPersonagem'
import { RotaProtegida } from './sessao/RotaProtegida'

export function App() {
  return (
    <Routes>
      <Route path="/entrar" element={<Acesso modo="entrar" />} />
      <Route path="/cadastrar" element={<Acesso modo="cadastrar" />} />
      <Route element={<RotaProtegida />}>
        <Route path="/personagens/:id/imprimir" element={<FichaDeImpressao />} />
        <Route
          element={
            <ProvedorDaBandeja>
              <Outlet />
            </ProvedorDaBandeja>
          }
        >
          <Route element={<Moldura />}>
            <Route index element={<Personagens />} />
            <Route path="ferramentas" element={<Ferramentas />} />
            <Route path="conta" element={<MinhaConta />} />
            <Route path="dados" element={<PaginaDeDados />} />
            <Route path="campanhas" element={<Campanhas />} />
            <Route path="campanhas/:id" element={<PaginaDaCampanha />} />
            <Route path="campanhas/:id/bestiario" element={<Bestiario />} />
            <Route path="campanhas/:id/encontros" element={<Encontros />} />
            <Route path="campanhas/:id/conteudo" element={<ConteudoDaMesa />} />
            <Route path="campanhas/:id/wiki" element={<Wiki />} />
            <Route path="campanhas/:id/tesouros" element={<Tesouros />} />
            <Route path="campanhas/:id/calendario" element={<CalendarioDoMundo />} />
            <Route path="campanhas/:id/lojas" element={<Lojas />} />
            <Route path="campanhas/:id/membros/:membroId" element={<FichaEmLeitura />} />
            <Route path="convite/:codigo" element={<PaginaDoConvite />} />
            <Route path="personagens/novo" element={<CriarPersonagem />} />
            <Route path="personagens/prontos" element={<EscolherPronto />} />
            <Route path="personagens/:id" element={<PaginaDoPersonagem />}>
              <Route index element={<Ficha />} />
              <Route path="caracteristicas" element={<Caracteristicas />} />
              <Route path="inventario" element={<Inventario />} />
              <Route path="magias" element={<Magias />} />
              <Route path="estado" element={<Estado />} />
              <Route path="diario" element={<Diario />} />
            </Route>
          </Route>
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
