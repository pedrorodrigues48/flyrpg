import { Navigate, Outlet, Route, Routes, useLocation } from 'react-router'
import { Moldura, MolduraNeutra } from './componentes/Moldura'
import { ProvedorDaBandeja } from './dados/ProvedorDaBandeja'
import { Ajustes } from './paginas/campanha/Ajustes'
import { Campanhas } from './paginas/campanha/Campanhas'
import { Bestiario } from './paginas/campanha/Bestiario'
import { ConteudoDaMesa } from './paginas/campanha/ConteudoDaMesa'
import { Encontros } from './paginas/campanha/Encontros'
import { Grupo } from './paginas/campanha/Grupo'
import { Mesa } from './paginas/campanha/Mesa'
import { Mundo } from './paginas/campanha/Mundo'
import { Preparar } from './paginas/campanha/Preparar'
import { Wiki } from './paginas/campanha/Wiki'
import { CalendarioDoMundo } from './paginas/campanha/CalendarioDoMundo'
import { Lojas } from './paginas/campanha/Lojas'
import { Tesouros } from './paginas/campanha/Tesouros'
import { FichaEmLeitura } from './paginas/campanha/FichaEmLeitura'
import { PaginaDoConvite } from './paginas/campanha/PaginaDoConvite'
import { PaginaDaCampanha } from './paginas/campanha/PaginaDaCampanha'
import { EscolhaDoSistema } from './paginas/EscolhaDoSistema'
import { Ferramentas } from './paginas/Ferramentas'
import { MinhaConta } from './paginas/MinhaConta'
import { PaginaDeDados } from './paginas/PaginaDeDados'
import { AgenteEmLeitura } from './paginas/op/mesa/AgenteEmLeitura'
import { AmeacasDaCampanha } from './paginas/op/mesa/AmeacasDaCampanha'
import { EncontrosDoOp } from './paginas/op/mesa/EncontrosDoOp'
import { AgenteParaImprimir } from './paginas/op/AgenteParaImprimir'
import { Agentes } from './paginas/op/Agentes'
import { AgentesProntos } from './paginas/op/AgentesProntos'
import { Combate } from './paginas/op/Combate'
import { CriarAgente } from './paginas/op/CriarAgente'
import { DiarioDoAgente } from './paginas/op/DiarioDoAgente'
import { FolhaDoAgente } from './paginas/op/FolhaDoAgente'
import { Licencas } from './paginas/op/Licencas'
import { Mochila } from './paginas/op/Mochila'
import { PaginaDoAgente } from './paginas/op/PaginaDoAgente'
import { Poderes } from './paginas/op/Poderes'
import { Rituais } from './paginas/op/Rituais'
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
import { ENDERECO } from './sistemas/endereco'
import { useTemaDoEndereco } from './tema/tema'

/** Os endereços de antes de o portal ter mais de um sistema: eram todos do D&D. Uma campanha de outro sistema se acerta sozinha. */
function LinkAntigo() {
  const { pathname, search } = useLocation()
  return <Navigate to={ENDERECO.DND_5E + pathname + search} replace />
}

export function App() {
  useTemaDoEndereco()
  return (
    <Routes>
      <Route path="/entrar" element={<Acesso modo="entrar" />} />
      <Route path="/cadastrar" element={<Acesso modo="cadastrar" />} />
      <Route element={<RotaProtegida />}>
        <Route path="/convite/:codigo" element={<PaginaDoConvite />} />
        <Route path="/dnd5e/personagens/:id/imprimir" element={<FichaDeImpressao />} />
        <Route path="/op/personagens/:id/imprimir" element={<AgenteParaImprimir />} />
        <Route
          element={
            <ProvedorDaBandeja>
              <Outlet />
            </ProvedorDaBandeja>
          }
        >
          <Route element={<MolduraNeutra />}>
            <Route index element={<EscolhaDoSistema />} />
            <Route path="conta" element={<MinhaConta />} />
          </Route>
          <Route path="dnd5e" element={<Moldura sistema="DND_5E" />}>
            <Route index element={<Personagens />} />
            <Route path="ferramentas" element={<Ferramentas />} />
            <Route path="dados" element={<PaginaDeDados />} />
            <Route path="campanhas" element={<Campanhas />} />
            <Route path="campanhas/:id" element={<PaginaDaCampanha />}>
              <Route index element={<Mesa />} />
              <Route path="grupo" element={<Grupo />} />
              <Route path="preparar" element={<Preparar />} />
              <Route path="mundo" element={<Mundo />} />
              <Route path="ajustes" element={<Ajustes />} />
              <Route path="bestiario" element={<Bestiario />} />
              <Route path="encontros" element={<Encontros />} />
              <Route path="conteudo" element={<ConteudoDaMesa />} />
              <Route path="wiki" element={<Wiki />} />
              <Route path="tesouros" element={<Tesouros />} />
              <Route path="calendario" element={<CalendarioDoMundo />} />
              <Route path="lojas" element={<Lojas />} />
              <Route path="membros/:membroId" element={<FichaEmLeitura />} />
            </Route>
            <Route path="personagens" element={<Navigate to=".." replace />} />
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
          <Route path="op" element={<Moldura sistema="OP" />}>
            <Route index element={<Agentes />} />
            <Route path="ferramentas" element={<Ferramentas key="op" sistema="OP" />} />
            <Route path="licencas" element={<Licencas />} />
            <Route path="dados" element={<PaginaDeDados />} />
            <Route path="campanhas" element={<Campanhas />} />
            <Route path="campanhas/:id" element={<PaginaDaCampanha />}>
              <Route index element={<Mesa />} />
              <Route path="grupo" element={<Grupo />} />
              <Route path="preparar" element={<Preparar />} />
              <Route path="mundo" element={<Mundo />} />
              <Route path="ajustes" element={<Ajustes />} />
              <Route path="bestiario" element={<AmeacasDaCampanha />} />
              <Route path="encontros" element={<EncontrosDoOp />} />
              <Route path="conteudo" element={<ConteudoDaMesa />} />
              <Route path="wiki" element={<Wiki />} />
              <Route path="calendario" element={<CalendarioDoMundo />} />
              <Route path="membros/:membroId" element={<AgenteEmLeitura />} />
            </Route>
            <Route path="personagens" element={<Navigate to=".." replace />} />
            <Route path="personagens/novo" element={<CriarAgente />} />
            <Route path="personagens/prontos" element={<AgentesProntos />} />
            <Route path="personagens/:id" element={<PaginaDoAgente />}>
              <Route index element={<FolhaDoAgente />} />
              <Route path="combate" element={<Combate />} />
              <Route path="poderes" element={<Poderes />} />
              <Route path="rituais" element={<Rituais />} />
              <Route path="inventario" element={<Mochila />} />
              <Route path="diario" element={<DiarioDoAgente />} />
            </Route>
          </Route>
          {['personagens', 'campanhas', 'ferramentas', 'dados'].map((parte) => (
            <Route key={parte} path={`${parte}/*`} element={<LinkAntigo />} />
          ))}
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
