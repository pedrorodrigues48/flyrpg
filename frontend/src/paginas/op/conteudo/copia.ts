import type { CatalogoDoOp, EfeitoDoOp } from '../../../api/op'

/** Alguns efeitos são regra de uma habilidade só e não dá para copiar: a cópia leva os que o formulário conhece. */
function efeitosQueCopiam(efeitos: EfeitoDoOp[], catalogo: CatalogoDoOp): EfeitoDoOp[] {
  return efeitos
    .filter((e) => catalogo.efeitos.some((t) => t.codigo === e.tipo))
    .map((e) => (e.tipo === 'PERICIA' && !e.alvo ? { ...e, alvo: catalogo.pericias[0]!.codigo } : e))
}

export function paraCopiar(valor: object, catalogo: CatalogoDoOp): object {
  const v = valor as { efeitos?: EfeitoDoOp[]; habilidades?: { efeitos: EfeitoDoOp[] }[] }
  return {
    ...v,
    ...(v.efeitos && { efeitos: efeitosQueCopiam(v.efeitos, catalogo) }),
    ...(v.habilidades && { habilidades: v.habilidades.map((h) => ({ ...h, efeitos: efeitosQueCopiam(h.efeitos, catalogo) })) }),
  }
}
