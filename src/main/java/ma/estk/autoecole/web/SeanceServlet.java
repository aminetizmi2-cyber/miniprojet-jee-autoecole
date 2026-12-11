package ma.estk.autoecole.web;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.estk.autoecole.modele.Seance;
import ma.estk.autoecole.service.MetierException;
import ma.estk.autoecole.service.SeanceService;

@WebServlet("/app/seances/*")
public final class SeanceServlet extends HttpServlet {
    private static final String ROUTE = "/app/seances";
    private static final String VUES = "/WEB-INF/vues/seances/";
    private static final String FLASH = "messageSuccesSeance";

    private SeanceService service;

    @Override
    public void init() throws ServletException {
        Object attribut = getServletContext().getAttribute("serviceSeance");
        if (!(attribut instanceof SeanceService serviceSeance)) {
            throw new ServletException("Le service Séances n'est pas configuré.");
        }
        service = serviceSeance;
    }

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        try {
            switch (actionGet(requete)) {
                case "/", "/lister" -> afficherListe(requete, reponse);
                case "/nouveau" -> afficherFormulaire(requete, reponse, new Seance());
                case "/modifier" -> afficherFormulaire(requete, reponse,
                        service.trouverSeance(lireId(requete.getParameter("id"))));
                default -> reponse.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (MetierException erreur) {
            requete.setAttribute("erreurs", erreur.getMessage());
            afficherListe(requete, reponse);
        }
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        requete.setCharacterEncoding("UTF-8");

        try {
            switch (actionPost(requete)) {
                case "/creer" -> enregistrer(requete, reponse, false);
                case "/modifier" -> modifier(requete, reponse);
                case "/supprimer" -> {
                    service.supprimer(lireId(requete.getParameter("id")));
                    redirigerAvecSucces(requete, reponse, "Séance supprimée.");
                }
                default -> reponse.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (MetierException erreur) {
            reponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            requete.setAttribute("erreurs", erreur.getMessage());
            afficherListe(requete, reponse);
        }
    }

    private void modifier(HttpServletRequest requete, HttpServletResponse reponse)
            throws MetierException, ServletException, IOException {
        if ("statut".equals(requete.getParameter("action"))) {
            service.changerStatutSeance(lireId(requete.getParameter("id")), requete.getParameter("statut"));
            redirigerAvecSucces(requete, reponse, "Statut de la séance mis à jour.");
            return;
        }
        enregistrer(requete, reponse, true);
    }

    private void enregistrer(HttpServletRequest requete, HttpServletResponse reponse,
                             boolean modification)
            throws MetierException, ServletException, IOException {
        Seance seance = new Seance();
        if (modification) {
            seance.setId(lireId(requete.getParameter("id")));
        }
        seance.setCandidatId(lireIdOptionnel(requete.getParameter("candidatId")));
        seance.setMoniteurId(lireIdOptionnel(requete.getParameter("moniteurId")));
        seance.setDebut(lireDate(requete.getParameter("debut")));
        seance.setFin(lireDate(requete.getParameter("fin")));
        seance.setNotes(requete.getParameter("notes"));

        try {
            if (modification) {
                service.modifierSeance(seance);
            } else {
                service.planifierSeance(seance);
            }
        } catch (MetierException erreur) {
            reponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            requete.setAttribute("erreurs", erreur.getMessage());
            afficherFormulaire(requete, reponse, seance);
            return;
        }

        redirigerAvecSucces(requete, reponse,
                modification ? "Séance modifiée avec succès." : "Séance planifiée avec succès.");
    }

    private void afficherListe(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        String candidatSaisi = requete.getParameter("candidatId");
        Long candidatId = lireIdOptionnel(candidatSaisi);
        String statut = requete.getParameter("statut");
        if (statut != null && statut.isBlank()) {
            statut = null;
        }
        requete.setAttribute("filtreCandidatId", candidatId);
        requete.setAttribute("filtreStatut", statut);

        try {
            requete.setAttribute("candidatsFiltre", service.listerCandidats());
            if (candidatSaisi != null && !candidatSaisi.isBlank() && candidatId == null) {
                throw new MetierException("Filtre candidat invalide.");
            }
            requete.setAttribute("seances", service.lister(candidatId, statut));
        } catch (MetierException erreur) {
            if (requete.getAttribute("erreurs") == null) {
                requete.setAttribute("erreurs", erreur.getMessage());
            }
        }

        HttpSession session = requete.getSession(false);
        if (session != null) {
            requete.setAttribute("messageSucces", session.getAttribute(FLASH));
            session.removeAttribute(FLASH);
        }
        requete.getRequestDispatcher(VUES + "liste.jsp").forward(requete, reponse);
    }

    private void afficherFormulaire(HttpServletRequest requete, HttpServletResponse reponse,
                                     Seance seance)
            throws MetierException, ServletException, IOException {
        requete.setAttribute("seance", seance);
        requete.setAttribute("candidats", service.listerCandidatsActifs());
        requete.setAttribute("moniteurs", service.listerMoniteursActifs());
        requete.getRequestDispatcher(VUES + "formulaire.jsp").forward(requete, reponse);
    }

    private static void redirigerAvecSucces(HttpServletRequest requete, HttpServletResponse reponse,
                                            String message)
            throws IOException {
        requete.getSession().setAttribute(FLASH, message);
        reponse.sendRedirect(requete.getContextPath() + ROUTE);
    }

    private static String actionGet(HttpServletRequest requete) {
        String chemin = requete.getPathInfo();
        if (chemin != null && !"/".equals(chemin)) {
            return chemin;
        }
        String action = requete.getParameter("action");
        return action == null || action.isBlank() ? "/" : "/" + action;
    }

    private static String actionPost(HttpServletRequest requete) {
        String chemin = requete.getPathInfo();
        if (chemin != null && !"/".equals(chemin)) {
            return chemin;
        }
        boolean modification = "statut".equals(requete.getParameter("action"))
                || requete.getParameter("id") != null;
        return modification ? "/modifier" : "/creer";
    }

    private static long lireId(String valeur) throws MetierException {
        Long id = lireIdOptionnel(valeur);
        if (id == null) {
            throw new MetierException("Identifiant de séance invalide.");
        }
        return id;
    }

    private static Long lireIdOptionnel(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            long id = Long.parseLong(valeur.strip());
            return id > 0 ? id : null;
        } catch (NumberFormatException erreur) {
            return null;
        }
    }

    private static LocalDateTime lireDate(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(valeur);
        } catch (DateTimeParseException erreur) {
            return null;
        }
    }
}