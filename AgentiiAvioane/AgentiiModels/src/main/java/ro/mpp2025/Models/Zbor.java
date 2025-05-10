package ro.mpp2025.Models;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Zbor implements Serializable, Entity<Long> {
    private Long id;
    private String destinatia;
    private LocalDateTime dataSiOraPlecarii;
    private String aeroport;
    private Integer numarLocuriDisponibile;
    private double pret;

    public Zbor(Long id, String destinatia, LocalDateTime dataSiOraPlecarii, String aeroport, Integer numarLocuriDisponibile, double pret) {
        setId(id);
        this.destinatia = destinatia;
        this.dataSiOraPlecarii = dataSiOraPlecarii;
        this.aeroport = aeroport;
        this.numarLocuriDisponibile = numarLocuriDisponibile;
        this.pret = pret;
    }
    public Zbor(LocalDate dataSiOra, String destinatia) {
        this.destinatia = destinatia;
        this.dataSiOraPlecarii = dataSiOra.atStartOfDay();
    }
    public String getDestinatia() {
        return destinatia;
    }
    public void setDestinatia(String destinatia) {
        this.destinatia = destinatia;
    }
    public LocalDateTime getDataSiOraPlecarii() {
        return dataSiOraPlecarii;
    }
    public void setDataSiOraPlecarii(LocalDateTime dataSiOraPlecarii) {
        this.dataSiOraPlecarii = dataSiOraPlecarii;
    }
    public String getAeroport() {
        return aeroport;
    }
    public void setAeroport(String aeroport) {
        this.aeroport = aeroport;
    }
    public Integer getNumarLocuriDisponibile() {
        return numarLocuriDisponibile;
    }
    public void setNumarLocuriDisponibile(Integer numarLocuriDisponibile) {
        this.numarLocuriDisponibile = numarLocuriDisponibile;
    }
    public double getPret() {
        return pret;
    }
    public void setPret(double pret) {
        this.pret = pret;
    }

    @Override
    public void setId(Long aLong) {
        id = aLong;
    }

    @Override
    public Long getId() {
        return id;
    }
}
