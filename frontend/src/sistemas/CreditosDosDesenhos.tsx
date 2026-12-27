/** A mesma lista está em docs/creditos-das-imagens.md. */
export function CreditosDosDesenhos() {
  return (
    <ul>
      <li>
        Figuras do agente sem foto, símbolos das classes do OP, envelope, lacre e d20 do menu: Lorc e Delapouite, em{' '}
        <Fora nome="game-icons.net" endereco="https://game-icons.net" />. Licença{' '}
        <Fora nome="CC BY 3.0" endereco="https://creativecommons.org/licenses/by/3.0/" />. As cores foram alteradas e o fundo preto foi tirado.
      </li>
      <li>
        Ícones do menu, dos botões e do quadro de pistas: <Fora nome="Lucide" endereco="https://lucide.dev" />. Licença{' '}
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
