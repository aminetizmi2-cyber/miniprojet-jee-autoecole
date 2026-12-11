package ma.estk.autoecole.service.impl;

import java.sql.SQLException;
import java.util.Optional;
import ma.estk.autoecole.dao.UtilisateurDao;
import ma.estk.autoecole.modele.Utilisateur;
import ma.estk.autoecole.securite.MotsDePasse;
import ma.estk.autoecole.service.AuthService;

public final class AuthServiceImpl implements AuthService {
    private final UtilisateurDao utilisateurs;

    public AuthServiceImpl(UtilisateurDao utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @Override
    public Optional<Utilisateur> authentifier(String identifiant, char[] motDePasse) {
        if (identifiant == null || motDePasse == null || motDePasse.length == 0) {
            return Optional.empty();
        }

        String identifiantNettoye = identifiant.strip();
        if (identifiantNettoye.isEmpty() || identifiantNettoye.length() > 60) {
            return Optional.empty();
        }

        try {
            Optional<Utilisateur> resultat =
                    utilisateurs.trouverParIdentifiant(identifiantNettoye);

            if (resultat.isEmpty()) {
                return Optional.empty();
            }

            Utilisateur compte = resultat.get();
            String role = compte.getRole();
            boolean roleAutorise = "ADMIN".equals(role) || "AGENT".equals(role);
            boolean motDePasseValide =
                    MotsDePasse.verifier(motDePasse, compte.getMotDePasseHash());

            if (!compte.isActif() || !roleAutorise || !motDePasseValide) {
                return Optional.empty();
            }

            return Optional.of(new Utilisateur(
                    compte.getId(), compte.getIdentifiant(), null, role, compte.isActif()));
        } catch (SQLException erreur) {
            throw new IllegalStateException("Impossible de lire le compte utilisateur.", erreur);
        }
    }
}