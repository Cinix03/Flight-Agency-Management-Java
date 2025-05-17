package ro.mpp2025.Models;

public class AngajatDto {
    private Long id;
    private String username;
    private String prenume;
    private String nume;

    public AngajatDto() {}
    public AngajatDto(Long id, String username, String prenume, String nume) {
        this.id = id;
        this.username = username;
        this.prenume = prenume;
        this.nume = nume;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getPrenume() {
        return prenume;
    }
    public void setPrenume(String prenume) {
        this.prenume = prenume;
    }
    public String getNume() {
        return nume;
    }
    public void setNume(String nume) {
        this.nume = nume;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
}

