package br.com.flyrpg.calendario;

import br.com.flyrpg.calendario.CalendarioDoMundo.Data;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Algo marcado num dia do calendário. Escondida, só o mestre vê. */
@Entity
@Table(name = "calendario_nota")
public class Nota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campanha_id", nullable = false, updatable = false)
    private long campanhaId;

    private int ano;
    private int mes;
    private int dia;

    @Column(nullable = false)
    private String texto;

    @Column(nullable = false)
    private boolean revelada;

    protected Nota() {
    }

    Nota(long campanhaId, Data data, String texto, boolean revelada) {
        this.campanhaId = campanhaId;
        reescrever(data, texto, revelada);
    }

    final void reescrever(Data data, String novoTexto, boolean novaRevelada) {
        this.ano = data.ano();
        this.mes = data.mes();
        this.dia = data.dia();
        this.texto = novoTexto;
        this.revelada = novaRevelada;
    }

    Data data() {
        return new Data(ano, mes, dia);
    }

    Long getId() { return id; }
    String getTexto() { return texto; }
    boolean isRevelada() { return revelada; }
}
