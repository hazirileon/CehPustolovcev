package com.example.cehpustolovcev;

/** Podatkovni razred za eno nalogo na oglasni tabli. */
public class Naloga {

    private final String naslov;
    private final int dan;
    private final int mesec; // 0 = januar (kot v Calendar)
    private final int leto;
    private final String nagrada;
    private boolean opravljena;

    public Naloga(String naslov, int leto, int mesec, int dan, String nagrada) {
        this.naslov = naslov;
        this.leto = leto;
        this.mesec = mesec;
        this.dan = dan;
        this.nagrada = nagrada;
        this.opravljena = false;
    }

    public String getNaslov() { return naslov; }
    public int getDan() { return dan; }
    public int getMesec() { return mesec; }
    public int getLeto() { return leto; }
    public String getNagrada() { return nagrada; }
    public boolean isOpravljena() { return opravljena; }

    public void setOpravljena(boolean opravljena) {
        this.opravljena = opravljena;
    }
}
