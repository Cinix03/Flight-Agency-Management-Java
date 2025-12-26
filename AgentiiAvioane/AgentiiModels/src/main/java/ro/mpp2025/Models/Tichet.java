package ro.mpp2025.Models;


import java.io.Serializable;

public class Tichet implements Serializable, Entity<Tuple<Long, Long>> {
    private Tuple<Long, Long> id;
    private Integer numar;
    private Angajat angajat;
    private Zbor zbor;

    public Tichet(Angajat angajat, Zbor zbor, Integer numar) {
        this.angajat = angajat;
        this.zbor = zbor;
        setId(new Tuple<>(angajat.getId(), zbor.getId()));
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

    @Override
    public void setId(Tuple<Long, Long> longLongTuple) {
        this.id = longLongTuple;
    }

    @Override
    public Tuple<Long, Long> getId() {
        return id;
    }
}
