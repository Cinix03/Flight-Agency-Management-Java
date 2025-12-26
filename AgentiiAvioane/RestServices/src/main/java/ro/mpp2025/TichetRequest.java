package ro.mpp2025;

public class TichetRequest {
    private Long idAngajat;
    private Long idZbor;
    private Integer numarLocuri;

    public TichetRequest() {

    }
    public Long getIdAngajat() {
        return idAngajat;
    }
    public void setIdAngajat(Long idAngajat) {
        this.idAngajat = idAngajat;
    }
    public Long getIdZbor() {
        return idZbor;
    }
    public void setIdZbor(Long idZbor) {
        this.idZbor = idZbor;
    }
    public Integer getNumarLocuri() {
        return numarLocuri;
    }
    public void setNumarLocuri(Integer numarLocuri) {
        this.numarLocuri = numarLocuri;
    }
}
