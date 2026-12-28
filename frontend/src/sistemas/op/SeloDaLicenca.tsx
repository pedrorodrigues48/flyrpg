import { Link } from 'react-router'
import { ENDERECO } from '../endereco'
import seloBranco from './selo-branco.png'
import seloPreto from './selo-preto.png'
import estilo from './SeloDaLicenca.module.css'

/**
 * O que a licença da comunidade pede na capa ou equivalente (o cartão da escolha e a ficha em PDF): o selo oficial
 * inteiro, sem mudança e com pelo menos 10% da largura, a frase de conteúdo não oficial, o aviso de IA e o de conteúdo sensível.
 *
 * @param fundo a cor de trás: o selo branco vai no escuro, o preto no claro
 */
export function SeloDaLicenca({ fundo }: { fundo: 'escuro' | 'claro' }) {
  return (
    <div className={estilo.licenca}>
      <img src={fundo === 'escuro' ? seloBranco : seloPreto} width="1942" height="1917" alt="Selo da licença: não oficial, não canônico" />
      <div>
        <FrasesDaLicenca />
        <p>
          <Link to={`${ENDERECO.OP}/licencas`}>Licenças e créditos</Link>
        </p>
      </div>
    </div>
  )
}

/** As frases que a licença pede, também sem o selo. */
export function FrasesDaLicenca() {
  return (
    <>
      <p>Este é um conteúdo não oficial, publicado sob a Licença da Comunidade de Ordem Paranormal.</p>
      <p>Contém material gerado por inteligência artificial. Contém violência e terror.</p>
    </>
  )
}
