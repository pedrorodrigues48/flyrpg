package br.com.flyrpg.regras.op;

/** As 28 perícias. Algumas só com treino; algumas sofrem com o peso que o agente carrega. */
public enum Pericia {
    ACROBACIA("Acrobacia", Atributo.AGILIDADE, false, true),
    ADESTRAMENTO("Adestramento", Atributo.PRESENCA, true, false),
    ARTES("Artes", Atributo.PRESENCA, true, false),
    ATLETISMO("Atletismo", Atributo.FORCA, false, false),
    ATUALIDADES("Atualidades", Atributo.INTELECTO, false, false),
    CIENCIAS("Ciências", Atributo.INTELECTO, true, false),
    CRIME("Crime", Atributo.AGILIDADE, true, true),
    DIPLOMACIA("Diplomacia", Atributo.PRESENCA, false, false),
    ENGANACAO("Enganação", Atributo.PRESENCA, false, false),
    FORTITUDE("Fortitude", Atributo.VIGOR, false, false),
    FURTIVIDADE("Furtividade", Atributo.AGILIDADE, false, true),
    INICIATIVA("Iniciativa", Atributo.AGILIDADE, false, false),
    INTIMIDACAO("Intimidação", Atributo.PRESENCA, false, false),
    INTUICAO("Intuição", Atributo.PRESENCA, false, false),
    INVESTIGACAO("Investigação", Atributo.INTELECTO, false, false),
    LUTA("Luta", Atributo.FORCA, false, false),
    MEDICINA("Medicina", Atributo.INTELECTO, false, false),
    OCULTISMO("Ocultismo", Atributo.INTELECTO, true, false),
    PERCEPCAO("Percepção", Atributo.PRESENCA, false, false),
    PILOTAGEM("Pilotagem", Atributo.AGILIDADE, true, false),
    PONTARIA("Pontaria", Atributo.AGILIDADE, false, false),
    PROFISSAO("Profissão", Atributo.INTELECTO, true, false),
    REFLEXOS("Reflexos", Atributo.AGILIDADE, false, false),
    RELIGIAO("Religião", Atributo.PRESENCA, true, false),
    SOBREVIVENCIA("Sobrevivência", Atributo.INTELECTO, false, false),
    TATICA("Tática", Atributo.INTELECTO, true, false),
    TECNOLOGIA("Tecnologia", Atributo.INTELECTO, true, false),
    VONTADE("Vontade", Atributo.PRESENCA, false, false);

    private final String nome;
    private final Atributo atributo;
    private final boolean soTreinada;
    private final boolean sofreComCarga;

    Pericia(String nome, Atributo atributo, boolean soTreinada, boolean sofreComCarga) {
        this.nome = nome;
        this.atributo = atributo;
        this.soTreinada = soTreinada;
        this.sofreComCarga = sofreComCarga;
    }

    public String nome() {
        return nome;
    }

    public Atributo atributo() {
        return atributo;
    }

    public boolean soTreinada() {
        return soTreinada;
    }

    public boolean sofreComCarga() {
        return sofreComCarga;
    }

    /** As três com que se resiste a um efeito. */
    public boolean ehResistencia() {
        return this == FORTITUDE || this == REFLEXOS || this == VONTADE;
    }
}
