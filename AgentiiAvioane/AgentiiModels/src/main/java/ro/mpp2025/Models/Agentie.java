package ro.mpp2025.Models;

//schimba rolul clasei
public class Agentie extends Entity<Long> {
    private String nume;
    //nu cred ca o folosesc
    public Agentie(Long id, String nume) {
        this.setId(id);
        this.nume = nume;
    }
    public Agentie(){
        this.nume="";
    }

    public Agentie(String nume) {
        this.nume = nume;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }
}
