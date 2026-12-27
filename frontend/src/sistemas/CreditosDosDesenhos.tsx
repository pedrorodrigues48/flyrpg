/** A mesma lista está em docs/creditos-das-imagens.md. */
export function CreditosDosDesenhos() {
  return (
    <ul>
      <li>
        Figuras do agente sem foto, símbolos das classes do OP e d20 do menu: Lorc e Delapouite, em{' '}
        <Fora nome="game-icons.net" endereco="https://game-icons.net" />. Licença{' '}
        <Fora nome="CC BY 3.0" endereco="https://creativecommons.org/licenses/by/3.0/" />. As cores foram alteradas e o fundo preto foi tirado.
      </li>
      <li>
        Envelope das pistas do OP: “Louisa May Alcott to Maggie Lukens [Envelope verso]”, Boston Public Library. Licença{' '}
        <Fora nome="CC BY 2.0" endereco="https://creativecommons.org/licenses/by/2.0/" />. Origem:{' '}
        <Fora nome="Flickr" endereco="https://www.flickr.com/photos/boston_public_library/4404529046" />. A foto foi recortada e teve a cor alterada.
      </li>
      <li>
        Ícones do menu, dos botões e do quadro de pistas, clipe da foto e dados do OP: <Fora nome="Lucide" endereco="https://lucide.dev" />. Licença{' '}
        <Fora nome="ISC" endereco="https://lucide.dev/license" />.
      </li>
    </ul>
  )
}

export function Fora({ nome, endereco }: { nome: string; endereco: string }) {
  return (
    <a href={endereco} target="_blank" rel="noreferrer">
      {nome}
    </a>
  )
}
