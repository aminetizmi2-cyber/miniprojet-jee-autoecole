package ma.estk.autoecole.service.impl;

import ma.estk.autoecole.dao.CandidatDao;
import ma.estk.autoecole.modele.Candidat;
import ma.estk.autoecole.service.CandidatService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

public class CandidatServiceImpl implements CandidatService {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final CandidatDao candidatDao;

    public CandidatServiceImpl(CandidatDao candidatDao) {
        this.candidatDao = candidatDao;
    }

    @Override
    public List<Candidat> lister(String texte, String statut) {
        String t = (texte == null || texte.isBlank()) ? null : texte.trim();
        String s = (statut == null) ? null : statut.trim().toUpperCase();
        if (!Candidat.STATUT_ACTIF.equals(s) && !Candidat.STATUT_INACTIF.equals(s)) {
            s = null;
        }
        try {
            return candidatDao.lister(t, s);
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    @Override
    public Optional<Candidat> trouverParId(long id) {
        try {
            return candidatDao.trouverParId(id);
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    @Override
    public void creer(Candidat candidat) {
        Map<String, String> erreurs = verifier(candidat);
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
        try {
            candidatDao.creer(candidat);
        } catch (CandidatDao.CinDejaUtiliseException e) {
            throw new ValidationException("cin", "Ce CIN est déjà utilisé par un autre candidat.");
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    @Override
    public void modifier(Candidat candidat) {
        Map<String, String> erreurs = verifier(candidat);
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
        try {
            if (candidatDao.trouverParId(candidat.getId()).isEmpty()) {
                throw new ValidationException("general", "Candidat introuvable.");
            }
            int deja = candidatDao.compterLeconsComptabilisees(candidat.getId(), null);
            if (candidat.getNbLeconsForfait() < deja) {
                throw new ValidationException("nbLeconsForfait",
                        "Le forfait ne peut pas être inférieur aux " + deja
                                + " leçons déjà comptabilisées.");
            }
            candidatDao.modifier(candidat);
        } catch (CandidatDao.CinDejaUtiliseException e) {
            throw new ValidationException("cin", "Ce CIN est déjà utilisé par un autre candidat.");
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    @Override
    public void supprimer(long id) {
        try {
            candidatDao.supprimer(id);
        } catch (CandidatDao.CandidatLieException e) {
            throw new ValidationException("general",
                    "Suppression impossible : ce candidat est lié à des séances.");
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    @Override
    public int compter() {
        try {
            return candidatDao.compter();
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    private Map<String, String> verifier(Candidat c) {
        Map<String, String> erreurs = new LinkedHashMap<>();

        c.setNom(nettoyer(c.getNom()));
        c.setPrenom(nettoyer(c.getPrenom()));
        c.setCin(nettoyer(c.getCin()));
        c.setEmail(nettoyer(c.getEmail()));
        c.setTelephone(nettoyer(c.getTelephone()));
        if (c.getCin() != null) {
            c.setCin(c.getCin().toUpperCase());
        }
        if (c.getStatut() == null || c.getStatut().isBlank()) {
            c.setStatut(Candidat.STATUT_ACTIF);
        } else {
            c.setStatut(c.getStatut().trim().toUpperCase());
        }
        if (c.getDateInscription() == null) {
            c.setDateInscription(LocalDate.now());
        }

        if (c.getNom() == null) {
            erreurs.put("nom", "Le nom est obligatoire.");
        } else if (c.getNom().length() > 100) {
            erreurs.put("nom", "Le nom ne doit pas dépasser 100 caractères.");
        }
        if (c.getPrenom() == null) {
            erreurs.put("prenom", "Le prénom est obligatoire.");
        } else if (c.getPrenom().length() > 100) {
            erreurs.put("prenom", "Le prénom ne doit pas dépasser 100 caractères.");
        }
        if (c.getCin() == null) {
            erreurs.put("cin", "Le CIN est obligatoire.");
        } else if (c.getCin().length() > 20) {
            erreurs.put("cin", "Le CIN ne doit pas dépasser 20 caractères.");
        }
        if (c.getEmail() != null
                && (c.getEmail().length() > 254 || !EMAIL.matcher(c.getEmail()).matches())) {
            erreurs.put("email", "L'adresse email est invalide.");
        }
        if (c.getTelephone() != null && c.getTelephone().length() > 30) {
            erreurs.put("telephone", "Le téléphone ne doit pas dépasser 30 caractères.");
        }
        if (!Candidat.STATUT_ACTIF.equals(c.getStatut())
                && !Candidat.STATUT_INACTIF.equals(c.getStatut())) {
            erreurs.put("statut", "Le statut doit être ACTIF ou INACTIF.");
        }
        if (c.getNbLeconsForfait() < 1) {
            erreurs.put("nbLeconsForfait", "Le forfait doit être d'au moins 1 leçon.");
        }
        return erreurs;
    }

    private String nettoyer(String valeur) {
        if (valeur == null) {
            return null;
        }
        String v = valeur.trim();
        return v.isEmpty() ? null : v;
    }

    private ServiceException erreurTechnique(SQLException e) {
        return new ServiceException("Erreur technique lors de l'accès aux données.", e);
    }
}
