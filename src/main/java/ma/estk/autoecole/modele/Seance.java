package ma.estk.autoecole.modele;

import java.time.LocalDateTime;

public class Seance {
    private Long id;
    private Long candidatId;
    private Long moniteurId;
    private LocalDateTime debut;
    private LocalDateTime fin;
    private String statut; // PLANIFIEE, TERMINEE, ANNULEE
    private String notes;

    
    private String candidatNomComplet;
    private String moniteurNomComplet;

    public Seance() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCandidatId() {
        return candidatId;
    }

    public void setCandidatId(Long candidatId) {
        this.candidatId = candidatId;
    }

    public Long getMoniteurId() {
        return moniteurId;
    }

    public void setMoniteurId(Long moniteurId) {
        this.moniteurId = moniteurId;
    }

    public LocalDateTime getDebut() {
        return debut;
    }

    public void setDebut(LocalDateTime debut) {
        this.debut = debut;
    }

    public LocalDateTime getFin() {
        return fin;
    }

    public void setFin(LocalDateTime fin) {
        this.fin = fin;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getCandidatNomComplet() {
        return candidatNomComplet;
    }

    public void setCandidatNomComplet(String candidatNomComplet) {
        this.candidatNomComplet = candidatNomComplet;
    }

    public String getMoniteurNomComplet() {
        return moniteurNomComplet;
    }

    public void setMoniteurNomComplet(String moniteurNomComplet) {
        this.moniteurNomComplet = moniteurNomComplet;
    }
}