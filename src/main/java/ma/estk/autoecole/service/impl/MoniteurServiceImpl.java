package ma.estk.autoecole.service.impl;

import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.regex.Pattern;

import ma.estk.autoecole.dao.MoniteurDao;
import ma.estk.autoecole.modele.Moniteur;
import ma.estk.autoecole.service.MoniteurService;

public final class MoniteurServiceImpl implements MoniteurService {
    private static final Pattern ADRESSE_EMAIL =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final MoniteurDao dao;

    public MoniteurServiceImpl(MoniteurDao dao) {
        this.dao = dao;
    }

    @Override
    public List<Moniteur> lister(String texte, String filtreActif) throws SQLException {
        return dao.lister(texte, filtreActif);
    }

    @Override
    public Optional<Moniteur> trouverParId(long id) throws SQLException {
        return dao.trouverParId(id);
    }

    @Override
    public void creer(Moniteur moniteur) throws SQLException {
        dao.creer(valider(moniteur));
    }

    @Override
    public void modifier(Moniteur moniteur) throws SQLException {
        Moniteur valide = valider(moniteur);
        verifierExistence(valide.getId());
        dao.modifier(valide);
    }

    @Override
    public void supprimer(long id) throws SQLException {
        verifierExistence(id);
        try {
            dao.supprimer(id);
        } catch (SQLException erreur) {
            if (erreur.getErrorCode() == 1451 && "23000".equals(erreur.getSQLState())) {
                throw new IllegalArgumentException(
                        "Ce moniteur est lié à une séance et ne peut pas être supprimé.", erreur);
            }
            throw erreur;
        }
    }

    @Override
    public int compter() throws SQLException {
        return dao.compter();
    }

    private void verifierExistence(long id) throws SQLException {
        if (dao.trouverParId(id).isEmpty()) {
            throw new NoSuchElementException("Moniteur introuvable.");
        }
    }

    private static Moniteur valider(Moniteur moniteur) {
        String nom = nettoyer(moniteur.getNom());
        String prenom = nettoyer(moniteur.getPrenom());
        String email = nettoyer(moniteur.getEmail());
        String telephone = nettoyer(moniteur.getTelephone());

        if (nom == null || prenom == null) {
            throw new IllegalArgumentException("Le nom et le prénom sont obligatoires.");
        }
        if (nom.length() > 100 || prenom.length() > 100) {
            throw new IllegalArgumentException("Le nom et le prénom sont limités à 100 caractères.");
        }
        if (email != null && (email.length() > 254 || !ADRESSE_EMAIL.matcher(email).matches())) {
            throw new IllegalArgumentException("Saisissez une adresse e-mail valide.");
        }
        if (telephone != null && telephone.length() > 30) {
            throw new IllegalArgumentException("Le téléphone est limité à 30 caractères.");
        }

        return new Moniteur(moniteur.getId(), nom, prenom, email, telephone, moniteur.isActif());
    }

    private static String nettoyer(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.strip();
    }
}
