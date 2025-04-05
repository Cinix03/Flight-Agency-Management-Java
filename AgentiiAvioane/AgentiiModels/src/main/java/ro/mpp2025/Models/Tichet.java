package ro.mpp2025.Models;


import java.io.Serializable;

public class Tichet extends Entity<Tuple<Long, Long>> implements Serializable {
    private Integer numar;
    private Angajat angajat;
    private Zbor zbor;

    public Tichet(Angajat angajat, Zbor zbor, Integer numar) {
        this.angajat = angajat;
        this.zbor = zbor;
        super.setId(new Tuple<>(angajat.getId(), zbor.getId()));
        this.numar = numar;
    }
    public Integer getNumar() {
        return numar;
    }
    public void setNumar(Integer numar) {
        this.numar = numar;
    }
    public Angajat getAngajat() {
        return angajat;
    }
    public void setAngajat(Angajat angajat) {
        this.angajat = angajat;
    }
    public Zbor getZbor() {
        return zbor;
    }
    public void setZbor(Zbor zbor) {
        this.zbor = zbor;
    }
}
