import type { AtributosDoOp, CatalogoDoOp, ClasseDoOp, PreviaDoAgente } from '../../api/op'
import { Emblema } from '../../componentes/Emblema'
import { emMetros, nomesDePericias, testeEscrito } from './nomes'
import { Pentagono } from './Pentagono'
import estilo from './CriarAgente.module.css'

type Props = {
  nome: string
  origem?: string
  classe?: { codigo: ClasseDoOp; nome: string }
  atributos: AtributosDoOp
  previa?: PreviaDoAgente
  catalogo: CatalogoDoOp
}

/** A ficha com o que já dá para saber. Todo número vem da API. */
export function FichaEmBranco({ nome, origem, classe, atributos, previa, catalogo }: Props) {
  const ficha = previa?.ficha
  const treinadas = ficha?.pericias.filter((p) => p.treino !== 'DESTREINADO') ?? []
  return (
    <section className={estilo.ficha} aria-label="Como está ficando">
      <header>
        {classe && <Emblema sistema="OP" id={0} papel={classe.codigo} nome={nome} className={estilo.emblema} />}
        <div>
          <h3>{nome || 'Agente sem nome'}</h3>
          <p>{[classe?.nome, origem].filter(Boolean).join(', ') || 'A ficha se preenche conforme você escolhe.'}</p>
        </div>
      </header>
      <Pentagono atributos={atributos} pequeno />
      <dl className={estilo.numeros}>
        <Numero nome="Vida" valor={ficha?.maximos.pv} />
        <Numero nome="Sanidade" valor={ficha?.maximos.sanidade} />
        <Numero nome="Esforço" valor={ficha?.maximos.pe} />
        <Numero nome="Defesa" valor={ficha?.defesa} />
        <Numero nome="Anda" valor={ficha && emMetros(ficha.deslocamento)} />
        <Numero nome="Carga" valor={ficha && `${ficha.carga.usada}/${ficha.carga.limite}`} />
      </dl>
      {treinadas.length > 0 && (
        <p>
          <strong>Treinado em</strong> {nomesDePericias(catalogo, treinadas.map((p) => p.pericia))}.
        </p>
      )}
      {ficha && ficha.ataques.length > 0 && (
        <p>
          <strong>Ataca com</strong> {ficha.ataques.map((a) => `${a.nome.toLowerCase()} (${testeEscrito(a.teste)}, ${a.dano})`).join(', ')}.
        </p>
      )}
    </section>
  )
}

function Numero({ nome, valor }: { nome: string; valor?: number | string | null }) {
  return (
    <div>
      <dt>{nome}</dt>
      <dd>
        {valor ?? (
          <>
            <span aria-hidden="true">?</span>
            <span className="so-leitor">falta escolher</span>
          </>
        )}
      </dd>
    </div>
  )
}
