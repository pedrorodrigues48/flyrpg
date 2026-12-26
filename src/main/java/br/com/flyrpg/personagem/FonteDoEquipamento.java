package br.com.flyrpg.personagem;

import br.com.flyrpg.regras.dnd5e.Equipamento;

/** Quem sabe o que o personagem está usando. O módulo de inventário responde; a ficha só pergunta. */
public interface FonteDoEquipamento {

    Equipamento.Vestido vestidoPor(long personagemId);
}
