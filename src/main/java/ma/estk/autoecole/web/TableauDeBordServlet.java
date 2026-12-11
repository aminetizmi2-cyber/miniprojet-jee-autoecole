package ma.estk.autoecole.web;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.estk.autoecole.modele.StatistiquesDashboard;
import ma.estk.autoecole.service.DashboardService;

@WebServlet("/app/tableau-de-bord")
public final class TableauDeBordServlet extends HttpServlet {
    private DashboardService service;

    @Override
    public void init() throws ServletException {
        Object attribut = getServletContext().getAttribute("serviceDashboard");
        if (!(attribut instanceof DashboardService serviceDashboard)) {
            throw new ServletException("Le service Dashboard n'est pas configuré.");
        }
        service = serviceDashboard;
    }

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        StatistiquesDashboard statistiques;
        try {
            statistiques = service.obtenirStatistiques();
        } catch (SQLException erreur) {
            throw new ServletException("Impossible de charger les statistiques du tableau de bord.",
                    erreur);
        }

        requete.setAttribute("totalCandidats", statistiques.candidats());
        requete.setAttribute("totalMoniteursActifs", statistiques.moniteursActifs());
        requete.setAttribute("totalSeancesPlanifiees", statistiques.seancesPlanifiees());
        requete.getRequestDispatcher("/WEB-INF/vues/tableau-de-bord.jsp")
                .forward(requete, reponse);
    }
}
