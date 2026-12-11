package ma.estk.autoecole.config;

import java.sql.Connection;
import java.sql.SQLException;
import javax.naming.NamingException;
import javax.sql.DataSource;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.estk.autoecole.dao.SeanceDao;
import ma.estk.autoecole.dao.jdbc.JdbcCandidatDao;
import ma.estk.autoecole.dao.jdbc.JdbcDashboardDao;
import ma.estk.autoecole.dao.jdbc.JdbcMoniteurDao;
import ma.estk.autoecole.dao.jdbc.JdbcUtilisateurDao;
import ma.estk.autoecole.service.AuthService;
import ma.estk.autoecole.service.CandidatService;
import ma.estk.autoecole.service.DashboardService;
import ma.estk.autoecole.service.MoniteurService;
import ma.estk.autoecole.service.SeanceService;
import ma.estk.autoecole.service.impl.AuthServiceImpl;
import ma.estk.autoecole.service.impl.CandidatServiceImpl;
import ma.estk.autoecole.service.impl.DashboardServiceImpl;
import ma.estk.autoecole.service.impl.MoniteurServiceImpl;

@WebListener
public final class InitialisationApplication implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent evenement) {
        try {
            DataSource source = SourceDonnees.obtenir();

            try (Connection connexion = source.getConnection()) {
                if (!connexion.isValid(5)) {
                    throw new SQLException("La connexion JDBC n'est pas valide.");
                }
                evenement.getServletContext().log(
                        "AutoEcoleDB : connexion JDBC valide (" + connexion.getCatalog() + ")");
            }

            AuthService serviceAuth = new AuthServiceImpl(new JdbcUtilisateurDao(source));
            evenement.getServletContext().setAttribute("serviceAuth", serviceAuth);

            JdbcMoniteurDao moniteurDao = new JdbcMoniteurDao(source);
            MoniteurService serviceMoniteur = new MoniteurServiceImpl(moniteurDao);
            evenement.getServletContext().setAttribute("serviceMoniteur", serviceMoniteur);

            DashboardService serviceDashboard = new DashboardServiceImpl(new JdbcDashboardDao(source));
            evenement.getServletContext().setAttribute("serviceDashboard", serviceDashboard);

            JdbcCandidatDao candidatDao = new JdbcCandidatDao(source);
            CandidatService serviceCandidat = new CandidatServiceImpl(candidatDao);
            evenement.getServletContext().setAttribute("serviceCandidat", serviceCandidat);

            SeanceService serviceSeance = new SeanceService(new SeanceDao(source), candidatDao, moniteurDao);
            evenement.getServletContext().setAttribute("serviceSeance", serviceSeance);
        } catch (NamingException | SQLException erreur) {
            throw new IllegalStateException(
                    "Impossible d'initialiser jdbc/AutoEcoleDB.", erreur);
        }
    }
}