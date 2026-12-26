package br.com.flyrpg.calendario;

import br.com.flyrpg.calendario.CalendarioDoMundo.Data;
import br.com.flyrpg.calendario.CalendarioDoMundo.Mes;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** O calendário de uma campanha e que dia é hoje no mundo dela. */
@Entity
@Table(name = "calendario")
public class Calendario {

    @Id
    @Column(name = "campanha_id")
    private Long campanhaId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private List<Mes> meses;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private List<String> semana;

    private int ano;
    private int mes;
    private int dia;

    protected Calendario() {
    }

    Calendario(long campanhaId, CalendarioDoMundo mundo, Data hoje) {
        this.campanhaId = campanhaId;
        montar(mundo, hoje);
    }

    final void montar(CalendarioDoMundo mundo, Data hoje) {
        this.meses = mundo.meses();
        this.semana = mundo.semana();
        irPara(mundo.conferir(hoje));
    }

    final void irPara(Data data) {
        this.ano = data.ano();
        this.mes = data.mes();
        this.dia = data.dia();
    }

    CalendarioDoMundo mundo() {
        return new CalendarioDoMundo(meses, semana);
    }

    Data hoje() {
        return new Data(ano, mes, dia);
    }
}
