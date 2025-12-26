package ro.mpp2025.Models;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;

import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "Angajati")
public class Angajat implements ro.mpp2025.Models.Entity<Long>, Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @JoinColumn(name = "idAgentie", nullable = false)
    private Agentie agentie;

    @Column(nullable = false)
    private String nume;

    @Column(nullable = false)
    private String prenume;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    public Angajat() {}

    public Angajat(Agentie agentie, String nume, String prenume, String username, String password) {
        this.agentie = agentie;
        this.nume = nume;
        this.prenume = prenume;
        this.username = username;
        this.password = password;
    }

    public Angajat(Long id, Agentie agentie, String nume, String prenume, String username, String password) {
        this(agentie, nume, prenume, username, password);
        this.id = id;
    }

    @Override
    public Long getId() { return id; }
    @Override
    public void setId(Long id) { this.id = id; }

    public Agentie getAgentie() { return agentie; }
    public void setAgentie(Agentie agentie) { this.agentie = agentie; }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }

    public String getPrenume() { return prenume; }
    public void setPrenume(String prenume) { this.prenume = prenume; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Angajat)) return false;
        Angajat that = (Angajat) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}