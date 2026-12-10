package ma.estk.autoecole.modele;

import java.time.LocalDate;

/**
 * Candidat à l'auto-école (table candidat).
 * Contrat v2 : Candidat(id, nom, prenom, cin, email, telephone,
 * dateInscription, statut, nbLeconsForfait).
 * statut : "ACTIF" ou "INACTIF" (String, pas d'enum : convention d'équipe).
 */
public class Candidat {

    public static final String STATUT_ACTIF = "ACTIF";
    public static final String STATUT_INACTIF = "INACTIF";

    private long id;
    private String nom;
    private String prenom;
    private String cin;
    private String email;
    private String telephone;
    private LocalDate dateInscription;
    private String statut;
    private int nbLeconsForfait;

    public Candidat() {
    }

    public Candidat(long id, String nom, String prenom, String cin, String email,
                    String telephone, LocalDate dateInscription, String statut,
                    int nbLeconsForfait) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.cin = cin;
        this.email = email;
        this.telephone = telephone;
        this.dateInscription = dateInscription;
        this.statut = statut;
        this.nbLeconsForfait = nbLeconsForfait;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getCin() {
        return cin;
    }

    public void setCin(String cin) {
        this.cin = cin;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(LocalDate dateInscription) {
        this.dateInscription = dateInscription;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public int getNbLeconsForfait() {
        return nbLeconsForfait;
    }

    public void setNbLeconsForfait(int nbLeconsForfait) {
        this.nbLeconsForfait = nbLeconsForfait;
    }

    @Override
    public String toString() {
        return "Candidat{id=" + id + ", nom='" + nom + "', prenom='" + prenom
                + "', cin='" + cin + "', statut='" + statut
                + "', nbLeconsForfait=" + nbLeconsForfait + "}";
    }
}