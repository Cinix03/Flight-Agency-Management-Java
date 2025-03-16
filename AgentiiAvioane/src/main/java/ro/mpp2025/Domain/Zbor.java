package ro.mpp2025.Domain;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public class Zbor extends Entity<Long> {
    private String destinatia;
    private LocalDateTime dataSiOraPlecarii;
    private String aeroport;
    private Integer numarLocuriDisponibile;
    private double pret;

    public Zbor(Long id, String destinatia, LocalDateTime dataSiOraPlecarii, String aeroport, Integer numarLocuriDisponibile, double pret) {
        super.setId(id);
        this.destinatia = destinatia;
        this.dataSiOraPlecarii = dataSiOraPlecarii;
        this.aeroport = aeroport;
        this.numarLocuriDisponibile = numarLocuriDisponibile;
        this.pret = pret;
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
}
