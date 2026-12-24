// Monta os catálogos do SRD em src/main/resources/srd. Rodar na raiz do projeto: node scripts/srd/gerar.mjs
import { gerarArmas } from './armas.mjs'
import { gerarMagias } from './magias.mjs'
import { gerarMonstros } from './monstros.mjs'

gerarArmas()
gerarMagias()
gerarMonstros()
