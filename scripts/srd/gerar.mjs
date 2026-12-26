// Monta os catálogos do SRD em src/main/resources/srd. Rodar na raiz do projeto: node scripts/srd/gerar.mjs
import { gerarArmas } from './armas.mjs'
import { gerarClasses } from './classes.mjs'
import { gerarEquipamentoInicial } from './equipamento-inicial.mjs'
import { gerarItens } from './itens.mjs'
import { gerarMagias } from './magias.mjs'
import { gerarMonstros } from './monstros.mjs'
import { gerarTalentos } from './talentos.mjs'
import { gerarTracos } from './tracos.mjs'

gerarArmas()
gerarItens()
gerarMagias()
gerarMonstros()
gerarClasses()
gerarTalentos()
gerarEquipamentoInicial()
gerarTracos()
