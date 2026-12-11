package ma.estk.autoecole.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.estk.autoecole.modele.Candidat;
import ma.estk.autoecole.service.CandidatService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@WebServlet("/app/candidats/*")
public class CandidatServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VUE_LISTE = "/WEB-INF/vues/candidats/liste.jsp";
    private static final String VUE_FORMULAIRE = "/WEB-INF/vues/candidats/formulaire.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        switch (chemin(req)) {
            case "/":
                afficherListe(req, resp, req.getParameter("q"), req.getParameter("statut"));
                break;
            case "/nouveau":
                afficherNouveau(req, resp);
                break;
            case "/modifier":
                afficherModification(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        switch (chemin(req)) {
            case "/creer":
                creer(req, resp);
                break;
            case "/modifier":
                modifier(req, resp);
                break;
            case "/supprimer":
                supprimer(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void afficherListe(HttpServletRequest req, HttpServletResponse resp,
                               String texte, String statut) throws ServletException, IOException {
        req.setAttribute("candidats", service(req).lister(texte, statut));
        req.setAttribute("texte", texte);
        req.setAttribute("statut", statut);
        req.getRequestDispatcher(VUE_LISTE).forward(req, resp);
    }

    private void afficherNouveau(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Candidat c = new Candidat();
        c.setStatut(Candidat.STATUT_ACTIF);
        c.setDateInscription(LocalDate.now());
        c.setNbLeconsForfait(10);
        req.setAttribute("candidat", c);
        req.getRequestDispatcher(VUE_FORMULAIRE).forward(req, resp);
    }

    private void afficherModification(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long id = lireLong(req, "id");
        if (id == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Optional<Candidat> c = service(req).trouverParId(id);
        if (c.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("candidat", c.get());
        req.getRequestDispatcher(VUE_FORMULAIRE).forward(req, resp);
    }

    private void creer(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Map<String, String> erreursSaisie = new LinkedHashMap<>();
        Candidat c = lireCandidat(req, erreursSaisie);
        if (!erreursSaisie.isEmpty()) {
            retourFormulaire(req, resp, c, erreursSaisie);
            return;
        }
        try {
            service(req).creer(c);
        } catch (CandidatService.ValidationException e) {
            retourFormulaire(req, resp, c, e.getErreurs());
            return;
        }
        succes(req, resp, "Candidat créé avec succès.");
    }

    private void modifier(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long id = lireLong(req, "id");
        if (id == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Map<String, String> erreursSaisie = new LinkedHashMap<>();
        Candidat c = lireCandidat(req, erreursSaisie);
        c.setId(id);
        if (!erreursSaisie.isEmpty()) {
            retourFormulaire(req, resp, c, erreursSaisie);
            return;
        }
        try {
            service(req).modifier(c);
        } catch (CandidatService.ValidationException e) {
            retourFormulaire(req, resp, c, e.getErreurs());
            return;
        }
        succes(req, resp, "Candidat modifié avec succès.");
    }

    private void supprimer(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long id = lireLong(req, "id");
        if (id == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            service(req).supprimer(id);
        } catch (CandidatService.ValidationException e) {
            req.setAttribute("erreurs", e.getErreurs());
            afficherListe(req, resp, null, null);
            return;
        }
        succes(req, resp, "Candidat supprimé avec succès.");
    }

    private void retourFormulaire(HttpServletRequest req, HttpServletResponse resp,
                                  Candidat c, Map<String, String> erreurs)
            throws ServletException, IOException {
        req.setAttribute("candidat", c);
        req.setAttribute("erreurs", erreurs);
        req.getRequestDispatcher(VUE_FORMULAIRE).forward(req, resp);
    }

    private void succes(HttpServletRequest req, HttpServletResponse resp, String message)
            throws IOException {
        req.getSession().setAttribute("messageSucces", message);
        resp.sendRedirect(req.getContextPath() + "/app/candidats/");
    }

    private Candidat lireCandidat(HttpServletRequest req, Map<String, String> erreursSaisie) {
        Candidat c = new Candidat();
        c.setNom(req.getParameter("nom"));
        c.setPrenom(req.getParameter("prenom"));
        c.setCin(req.getParameter("cin"));
        c.setEmail(req.getParameter("email"));
        c.setTelephone(req.getParameter("telephone"));
        c.setStatut(req.getParameter("statut"));

        String date = req.getParameter("dateInscription");
        if (date != null && !date.isBlank()) {
            try {
                c.setDateInscription(LocalDate.parse(date.trim()));
            } catch (DateTimeParseException e) {
                erreursSaisie.put("dateInscription", "La date d'inscription est invalide.");
            }
        }

        String forfait = req.getParameter("nbLeconsForfait");
        try {
            c.setNbLeconsForfait(Integer.parseInt(forfait == null ? "" : forfait.trim()));
        } catch (NumberFormatException e) {
            erreursSaisie.put("nbLeconsForfait", "Le forfait doit être un nombre entier.");
        }
        return c;
    }

    private Long lireLong(HttpServletRequest req, String nom) {
        String valeur = req.getParameter(nom);
        if (valeur == null) {
            return null;
        }
        try {
            return Long.valueOf(valeur.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String chemin(HttpServletRequest req) {
        String chemin = req.getPathInfo();
        return (chemin == null || chemin.isEmpty()) ? "/" : chemin;
    }

    private CandidatService service(HttpServletRequest req) throws ServletException {
        Object service = getServletContext().getAttribute("serviceCandidat");
        if (!(service instanceof CandidatService)) {
            throw new ServletException("serviceCandidat absent du ServletContext.");
        }
        return (CandidatService) service;
    }
}
