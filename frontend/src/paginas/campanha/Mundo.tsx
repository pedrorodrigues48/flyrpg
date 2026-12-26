import { useCampanha } from './contextoDaCampanha'
import { HandoutsDaMesa } from './HandoutsDaMesa'
import { HojeNoMundo } from './HojeNoMundo'
import { Partes } from './Partes'
import { SessoesDaMesa } from './SessoesDaMesa'

/** A história da campanha: o que já aconteceu, quem existe e onde as coisas estão. */
export function Mundo() {
  const { campanha, souMestre } = useCampanha()
  return (
    <>
      <HojeNoMundo campanhaId={campanha.id} />
      <SessoesDaMesa campanhaId={campanha.id} souMestre={souMestre} />
      {!souMestre && <HandoutsDaMesa campanhaId={campanha.id} sistema={campanha.sistema} souMestre={false} />}
      <Partes
        campanhaId={campanha.id}
        partes={[
          { caminho: 'wiki', nome: 'Wiki', oQueE: 'Pessoas, lugares, facções e a linha do tempo.' },
          { caminho: 'calendario', nome: 'Calendário', oQueE: 'Que dia é no mundo e o que está marcado.' },
          // No OP o equipamento vem da patente, na ficha de cada um
          ...(campanha.sistema === 'DND_5E'
            ? [
                { caminho: 'tesouros', nome: 'Tesouros e baú', oQueE: 'O que o grupo achou e o que ainda divide.' },
                { caminho: 'lojas', nome: 'Lojas', oQueE: 'Onde o grupo compra e vende.' },
              ]
            : []),
        ]}
      />
    </>
  )
}
