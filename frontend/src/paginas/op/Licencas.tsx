import ogl from '../../../../docs/licencas/OGL-1.0a.txt?raw'
import { CreditosDosDesenhos, Fora } from '../../sistemas/CreditosDosDesenhos'
import { FrasesDaLicenca } from '../../sistemas/op/SeloDaLicenca'
import estilo from './Licencas.module.css'
import { NO_LIVRO } from './nomes'

const FONTE = 'https://github.com/SouOWendel/ordemparanormal_fvtt/tree/9a3bb87d65656f8fffe7a033281af850f3a6e595/packs/_source'

/** O que é de quem no OP, com a OGL inteira: ela pede uma cópia junto do conteúdo. */
export function Licencas() {
  return (
    <div className={estilo.pagina}>
      <h1>Licenças e créditos</h1>
      <section className={`ds-folha ${estilo.folha}`} aria-labelledby="titulo-comunidade">
        <h2 id="titulo-comunidade">Licença da Comunidade</h2>
        <FrasesDaLicenca />
      </section>
      <section className={`ds-folha ${estilo.folha}`} aria-labelledby="titulo-textos">
        <h2 id="titulo-textos">Textos de regras</h2>
        <p>
          São Conteúdo Open Game, sob a Open Game License 1.0a, as descrições de classes, origens, poderes de origem, poderes de classe, trilhas,
          habilidades de classe e de trilha, condições e itens comuns que já vêm no sistema. Elas saíram do livro básico.
        </p>
        <p>
          Os rituais, os poderes e itens paranormais e as regras de Sanidade não são Conteúdo Open Game. Neles aparece “{NO_LIVRO}”.
        </p>
        <p>
          Fonte dos textos: projeto <Fora nome="ordemparanormal_fvtt" endereco={FONTE} />, de SouOWendel e colaboradores. Só o texto das regras foi copiado.
        </p>
        <p>O que cada pessoa cria ou anota no FlyRPG é dela e não entra nesta licença.</p>
      </section>
      <section className={`ds-folha ${estilo.folha}`} aria-labelledby="titulo-desenhos">
        <h2 id="titulo-desenhos">Desenhos e foto</h2>
        <CreditosDosDesenhos />
      </section>
      <section className={`ds-folha ${estilo.folha}`} aria-labelledby="titulo-ogl">
        <h2 id="titulo-ogl">Open Game License 1.0a</h2>
        <div className={estilo.ogl}>{ogl}</div>
      </section>
    </div>
  )
}
