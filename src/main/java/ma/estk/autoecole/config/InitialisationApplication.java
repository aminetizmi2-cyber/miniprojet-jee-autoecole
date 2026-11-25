package ma.estk.autoecole.config;

import java.sql.Connection;
import java.sql.SQLException;
import javax.naming.NamingException;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public final class InitialisationApplication implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent evenement) {
        try (Connection connexion = SourceDonnees.obtenir().getConnection()) {
            if (!connexion.isValid(5)) {
                throw new SQLException("La connexion JDBC n'est pas valide.");
            }

            evenement.getServletContext().log(
                    "AutoEcoleDB : connexion JDBC valide (" + connexion.getCatalog() + ")");
        } catch (NamingException | SQLException erreur) {
            throw new IllegalStateException(
                    "Impossible d'initialiser jdbc/AutoEcoleDB.", erreur);
        }
    }
}