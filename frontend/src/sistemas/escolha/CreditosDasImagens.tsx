import estilo from './CreditosDasImagens.module.css'

const CC_BY = { nome: 'CC BY 2.0', endereco: 'https://creativecommons.org/licenses/by/2.0/' }
const GPL = { nome: 'GNU GPL v2 ou posterior', endereco: 'https://www.gnu.org/licenses/old-licenses/gpl-2.0.html' }

/** A mesma lista está em docs/creditos-das-imagens.md. */
const IMAGENS = [
  {
    obra: 'Pintura de paisagem do jogo Battle for Wesnoth (landscape-mountains-04)', autor: 'Emilien Rotival (LordBob)', licenca: GPL,
    origem: { nome: 'wesnoth.org', endereco: 'https://www.wesnoth.org' },
  },
  {
    obra: '“Foggy Night”', autor: 'Pratap Sankar', licenca: CC_BY,
    origem: { nome: 'Flickr', endereco: 'https://www.flickr.com/photos/gugugagaa/5513842838' },
  },
  {
    obra: '“Milky way 7/15”', autor: 'Steven Valkenberg', licenca: CC_BY,
    origem: { nome: 'Flickr', endereco: 'https://www.flickr.com/photos/129912966@N07/15913414063' },
  },
]

/** As licenças das três imagens da escolha pedem o autor, a licença, a origem e o aviso do que mudou. */
export function CreditosDasImagens() {
  return (
    <details className={estilo.creditos}>
      <summary>Créditos das imagens</summary>
      <ul>
        {IMAGENS.map(({ obra, autor, licenca, origem }) => (
          <li key={obra}>
            {obra}, de {autor}. Licença <Fora {...licenca} />. Origem: <Fora {...origem} />.
          </li>
        ))}
      </ul>
      <p>As imagens foram cortadas para caber nos cartões e convertidas para WebP.</p>
    </details>
  )
}

function Fora({ nome, endereco }: { nome: string; endereco: string }) {
  return (
    <a href={endereco} target="_blank" rel="noreferrer">
      {nome}
    </a>
  )
}
