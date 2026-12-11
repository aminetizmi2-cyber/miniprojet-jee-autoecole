package ma.estk.autoecole.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import ma.estk.autoecole.modele.Moniteur;

public interface MoniteurService {
    List<Moniteur> lister(String texte, String filtreActif) throws SQLException;

    Optional<Moniteur> trouverParId(long id) throws SQLException;

    void creer(Moniteur moniteur) throws SQLException;

    void modifier(Moniteur moniteur) throws SQLException;

    void supprimer(long id) throws SQLException;

    int compter() throws SQLException;
}
