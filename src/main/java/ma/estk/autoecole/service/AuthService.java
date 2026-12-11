package ma.estk.autoecole.service;

import java.util.Optional;
import ma.estk.autoecole.modele.Utilisateur;

public interface AuthService {
    Optional<Utilisateur> authentifier(String identifiant, char[] motDePasse);
}