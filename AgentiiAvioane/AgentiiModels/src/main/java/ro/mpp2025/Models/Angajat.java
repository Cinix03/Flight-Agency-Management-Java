package ro.mpp2025.Models;

import java.io.Serializable;

public class Angajat extends Entity<Long> implements Serializable {
    private Agentie agentie;
    private String nume;
    private String prenume;
    private String username;
    private String password;

    public Angajat(Long id, Agentie agentie, String nume, String prenume, String username, String password) {
        super.setId(id);
        this.agentie = agentie;
        this.nume = nume;
        this.prenume = prenume;
        this.username = username;
        this.password = password;
    }

    public Angajat(Agentie agentie, String nume, String prenume, String username, String password) {
        this.agentie = agentie;
        this.nume = nume;
        this.prenume = prenume;
        this.username = username;
        this.password = password;
    }

    public Angajat(){
        this.username = null;
        this.password = null;
        this.nume = null;
        this.prenume = null;
        this.agentie = null;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

}
