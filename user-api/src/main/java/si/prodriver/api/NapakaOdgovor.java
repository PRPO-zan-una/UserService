package si.prodriver.api;

public class NapakaOdgovor {

    private int status;
    private String napaka;
    private String sporocilo;

    public NapakaOdgovor() {
    }

    public NapakaOdgovor(int status, String napaka, String sporocilo) {
        this.status = status;
        this.napaka = napaka;
        this.sporocilo = sporocilo;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getNapaka() {
        return napaka;
    }

    public void setNapaka(String napaka) {
        this.napaka = napaka;
    }

    public String getSporocilo() {
        return sporocilo;
    }

    public void setSporocilo(String sporocilo) {
        this.sporocilo = sporocilo;
    }
}
