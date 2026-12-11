package ma.estk.autoecole.modele;

public final class Utilisateur {
    private final long id;
    private final String identifiant;
    private final String motDePasseHash;
    private final String role;
    private final boolean actif;

    public Utilisateur(long id, String identifiant, String motDePasseHash,
                       String role, boolean actif) {
        this.id = id;
        this.identifiant = identifiant;
        this.motDePasseHash = motDePasseHash;
        this.role = role;
        this.actif = actif;
    }

    public long getId() {
        return id;
    }

    public String getIdentifiant() {
        return identifiant;
    }

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public String getRole() {
        return role;
    }

    public boolean isActif() {
        return actif;
    }
}