package br.com.flyrpg.tesouro;

import br.com.flyrpg.regras.dnd5e.Bolsa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** As moedas que são de todo o grupo. */
@Entity
@Table(name = "bau")
public class Bau {

    @Id
    @Column(name = "campanha_id")
    private Long campanhaId;

    private int pc;
    private int pp;
    private int pe;
    private int po;
    private int pl;

    protected Bau() {
    }

    Bolsa getMoedas() {
        return new Bolsa(pc, pp, pe, po, pl);
    }

    void guardar(Bolsa moedas) {
        this.pc = moedas.pc();
        this.pp = moedas.pp();
        this.pe = moedas.pe();
        this.po = moedas.po();
        this.pl = moedas.pl();
    }
}
