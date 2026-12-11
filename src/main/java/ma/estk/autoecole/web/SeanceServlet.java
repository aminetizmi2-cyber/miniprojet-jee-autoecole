package ma.estk.autoecole.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import ma.estk.autoecole.modele.Seance;
import ma.estk.autoecole.service.MetierException;
import ma.estk.autoecole.service.SeanceService;

@WebServlet("/app/seances")
public class SeanceServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private SeanceService seanceService;

    @Override
    public void init() throws ServletException {
        Object attribut = getServletContext().getAttribute("serviceSeance");
        if (!(attribut instanceof SeanceService service)) {
            throw new ServletException("Le service Séances n'est pas configuré.");
        }
        seanceService = service;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if (action == null || action.isBlank()) {
            action = "lister";
        }

        try {
            switch (action) {
                case "nouveau":
                    chargerListesFormulaire(req);
                    req.getRequestDispatcher("/WEB-INF/vues/seances/formulaire.jsp").forward(req, resp);
                    break;

                case "modifier":
                    Long id = parseLong(req.getParameter("id"));
                    Seance seance = seanceService.trouverSeance(id);
                    req.setAttribute("seance", seance);
                    chargerListesFormulaire(req);
                    req.getRequestDispatcher("/WEB-INF/vues/seances/formulaire.jsp").forward(req, resp);
                    break;

                case "lister":
                default:
                    List<Seance> seances = seanceService.listerToutesLesSeances();
                    req.setAttribute("seances", seances);
                    req.getRequestDispatcher("/WEB-INF/vues/seances/liste.jsp").forward(req, resp);
                    break;
            }
        } catch (MetierException e) {
            req.setAttribute("erreur", e.getMessage());
            try {
                req.setAttribute("seances", seanceService.listerToutesLesSeances());
            } catch (MetierException ignored) {
            }
            req.getRequestDispatcher("/WEB-INF/vues/seances/liste.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("statut".equals(action)) {
            try {
                Long id = parseLong(req.getParameter("id"));
                String nouveauStatut = req.getParameter("statut");
                seanceService.changerStatutSeance(id, nouveauStatut);
                resp.sendRedirect(req.getContextPath() + "/app/seances?succes=statut");
            } catch (MetierException e) {
                req.setAttribute("erreur", e.getMessage());
                doGet(req, resp);
            }
            return;
        }

        Seance seance = extraireSeanceDepuisRequete(req);
        if (req.getParameter("id") != null && seance.getId() == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant de séance invalide.");
            return;
        }
        try {
            if (seance.getId() == null) {
                seanceService.planifierSeance(seance);
                resp.sendRedirect(req.getContextPath() + "/app/seances?succes=creation");
            } else {
                seanceService.modifierSeance(seance);
                resp.sendRedirect(req.getContextPath() + "/app/seances?succes=modification");
            }
        } catch (MetierException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("seance", seance);
            try {
                chargerListesFormulaire(req);
            } catch (MetierException ignored) {
            }
            req.getRequestDispatcher("/WEB-INF/vues/seances/formulaire.jsp").forward(req, resp);
        }
    }

    private void chargerListesFormulaire(HttpServletRequest req) throws MetierException {
        req.setAttribute("candidats", seanceService.listerCandidatsActifs());
        req.setAttribute("moniteurs", seanceService.listerMoniteursActifs());
    }

    private Seance extraireSeanceDepuisRequete(HttpServletRequest req) {
        Seance s = new Seance();
        s.setId(parseLong(req.getParameter("id")));
        s.setCandidatId(parseLong(req.getParameter("candidatId")));
        s.setMoniteurId(parseLong(req.getParameter("moniteurId")));
        s.setNotes(req.getParameter("notes"));

        String debutStr = req.getParameter("debut");
        if (debutStr != null && !debutStr.isBlank()) {
            try {
                s.setDebut(LocalDateTime.parse(debutStr));
            } catch (DateTimeParseException ignored) {
            }
        }

        String finStr = req.getParameter("fin");
        if (finStr != null && !finStr.isBlank()) {
            try {
                s.setFin(LocalDateTime.parse(finStr));
            } catch (DateTimeParseException ignored) {
            }
        }
        return s;
    }

    private Long parseLong(String val) {
        if (val == null || val.isBlank()) {
            return null;
        }
        try {
            long id = Long.parseLong(val.trim());
            return id > 0 ? id : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}