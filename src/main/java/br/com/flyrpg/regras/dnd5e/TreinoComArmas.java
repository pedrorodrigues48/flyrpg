package br.com.flyrpg.regras.dnd5e;

import java.util.HashSet;
import java.util.Set;

/**
 * Com quais armas a pessoa tem proficiência.
 *
 * @param categorias todas as simples, todas as marciais
 * @param armas      códigos das armas que entram uma a uma
 */
public record TreinoComArmas(Set<CategoriaDeArma> categorias, Set<String> armas) {

    public static final TreinoComArmas NENHUM = new TreinoComArmas(Set.of(), Set.of());

    public TreinoComArmas {
        categorias = Set.copyOf(categorias);
        armas = Set.copyOf(armas);
    }

    public boolean cobre(String codigo, Arma arma) {
        return categorias.contains(arma.categoria()) || armas.contains(codigo);
    }

    public TreinoComArmas mais(TreinoComArmas outro) {
        Set<CategoriaDeArma> todas = new HashSet<>(categorias);
        todas.addAll(outro.categorias);
        Set<String> uma = new HashSet<>(armas);
        uma.addAll(outro.armas);
        return new TreinoComArmas(todas, uma);
    }
}
