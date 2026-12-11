package ma.estk.autoecole.modele;

public final class Moniteur {
    private final long id;
    private final String nom;
    private final String prenom;
    private final String email;
    private final String telephone;
    private final boolean actif;

    public Moniteur(long id, String nom, String prenom, String email,
                    String telephone, boolean actif) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.actif = actif;
    }

    public long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getEmail() {
        return email;
    }

    public String getTelephone() {
        return telephone;
    }

    public boolean isActif() {
        return actif;
    }
}