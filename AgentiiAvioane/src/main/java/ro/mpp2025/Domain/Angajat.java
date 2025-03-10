package ro.mpp2025.Domain;

public class Angajat extends Entity<Long> {
    private Agentie agentie;
    private String nume;
    private String prenume;
    private String username;

    public Angajat(Long id, Agentie agentie, String nume, String prenume, String username) {
        super.setId(id);
        this.agentie = agentie;
        this.nume = nume;
        this.prenume = prenume;
        this.username = username;
    }

    public Agentie getAgentie() {
        return agentie;
    }

    public void setAgentie(Agentie agentie) {
        this.agentie = agentie;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getPrenume() {
        return prenume;
    }

    public void setPrenume(String prenume) {
        this.prenume = prenume;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
    

}
