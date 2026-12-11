package ma.estk.autoecole.web;

import java.io.IOException;
import java.sql.SQLException;
import java.util.NoSuchElementException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.estk.autoecole.modele.Moniteur;
import ma.estk.autoecole.modele.Utilisateur;
import ma.estk.autoecole.service.MoniteurService;

@WebServlet("/app/moniteurs/*")
public final class MoniteurServlet extends HttpServlet {
    private static final String ROUTE = "/app/moniteurs";
    private static final String VUES = "/WEB-INF/vues/moniteurs/";

    private MoniteurService service;

    @Override
    public void init() throws ServletException {
        Object attribut = getServletContext().getAttribute("serviceMoniteur");
        if (!(attribut instanceof MoniteurService serviceMoniteur)) {
            throw new ServletException("Le service Moniteur n'est pas configuré.");
        }
        service = serviceMoniteur;
    }

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        String role = lireRole(requete);
        boolean administrateur = "ADMIN".equals(role);
        String action = lireAction(requete);

        if (!administrateur && (!"AGENT".equals(role) || !"/".equals(action))) {
            reponse.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            switch (action) {
                case "/" -> afficherListe(requete, reponse);
                case "/nouveau" -> afficherFormulaire(requete, reponse,
                        new Moniteur(0, "", "", "", "", true), false);
                case "/modifier" -> {
                    Moniteur moniteur = service.trouverParId(lireId(requete))
                            .orElseThrow(() -> new NoSuchElementException("Moniteur introuvable."));
                    afficherFormulaire(requete, reponse, moniteur, true);
                }
                default -> reponse.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (IllegalArgumentException erreur) {
            reponse.sendError(HttpServletResponse.SC_BAD_REQUEST, erreur.getMessage());
        } catch (NoSuchElementException erreur) {
            reponse.sendError(HttpServletResponse.SC_NOT_FOUND, erreur.getMessage());
        } catch (SQLException erreur) {
            throw new ServletException("Impossible de charger les moniteurs.", erreur);
        }
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        if (!"ADMIN".equals(lireRole(requete))) {
            reponse.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        requete.setCharacterEncoding("UTF-8");

        try {
            switch (lireAction(requete)) {
                case "/creer" -> enregistrer(requete, reponse, false);
                case "/modifier" -> enregistrer(requete, reponse, true);
                case "/supprimer" -> supprimer(requete, reponse);
                default -> reponse.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (IllegalArgumentException erreur) {
            reponse.sendError(HttpServletResponse.SC_BAD_REQUEST, erreur.getMessage());
        } catch (NoSuchElementException erreur) {
            reponse.sendError(HttpServletResponse.SC_NOT_FOUND, erreur.getMessage());
        } catch (SQLException erreur) {
            throw new ServletException("Impossible d'enregistrer le moniteur.", erreur);
        }
    }

    private void enregistrer(HttpServletRequest requete, HttpServletResponse reponse,
                             boolean modification)
            throws IOException, SQLException, ServletException {
        long id = modification ? lireId(requete) : 0;
        Moniteur saisie = new Moniteur(
                id,
                requete.getParameter("nom"),
                requete.getParameter("prenom"),
                requete.getParameter("email"),
                requete.getParameter("telephone"),
                "true".equals(requete.getParameter("actif")));

        try {
            if (modification) {
                service.modifier(saisie);
            } else {
                service.creer(saisie);
            }
        } catch (IllegalArgumentException erreur) {
            reponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            requete.setAttribute("erreurs", erreur.getMessage());
            afficherFormulaire(requete, reponse, saisie, modification);
            return;
        }

        redirigerAvecSucces(requete, reponse,
                modification ? "Moniteur modifié." : "Moniteur ajouté.");
    }

    private void supprimer(HttpServletRequest requete, HttpServletResponse reponse)
            throws IOException, SQLException, ServletException {
        long id = lireId(requete);
        try {
            service.supprimer(id);
        } catch (IllegalArgumentException erreur) {
            reponse.setStatus(HttpServletResponse.SC_CONFLICT);
            requete.setAttribute("erreurs", erreur.getMessage());
            afficherListe(requete, reponse);
            return;
        }
        redirigerAvecSucces(requete, reponse, "Moniteur supprimé.");
    }

    private void afficherListe(HttpServletRequest requete, HttpServletResponse reponse)
            throws SQLException, ServletException, IOException {
        String texte = requete.getParameter("texte");
        String filtreActif = requete.getParameter("filtreActif");

        requete.setAttribute("moniteurs", service.lister(texte, filtreActif));
        requete.setAttribute("texte", texte);
        requete.setAttribute("filtreActif", filtreActif);

        HttpSession session = requete.getSession(false);
        if (session != null) {
            requete.setAttribute("messageSucces", session.getAttribute("messageSuccesMoniteur"));
            session.removeAttribute("messageSuccesMoniteur");
        }

        requete.getRequestDispatcher(VUES + "liste.jsp").forward(requete, reponse);
    }

    private void afficherFormulaire(HttpServletRequest requete, HttpServletResponse reponse,
                                     Moniteur moniteur, boolean modification)
            throws ServletException, IOException {
        requete.setAttribute("moniteurSaisi", moniteur);
        requete.setAttribute("modification", modification);
        requete.getRequestDispatcher(VUES + "formulaire.jsp").forward(requete, reponse);
    }

    private static void redirigerAvecSucces(HttpServletRequest requete, HttpServletResponse reponse,
                                            String message)
            throws IOException {
        requete.getSession().setAttribute("messageSuccesMoniteur", message);
        reponse.sendRedirect(requete.getContextPath() + ROUTE);
    }

    private static String lireAction(HttpServletRequest requete) {
        String chemin = requete.getPathInfo();
        return chemin == null ? "/" : chemin;
    }

    private static String lireRole(HttpServletRequest requete) {
        HttpSession session = requete.getSession(false);
        Object compte = session == null ? null : session.getAttribute("utilisateurConnecte");
        return compte instanceof Utilisateur utilisateur ? utilisateur.getRole() : null;
    }

    private static long lireId(HttpServletRequest requete) {
        long id;
        try {
            id = Long.parseLong(requete.getParameter("id"));
        } catch (NumberFormatException erreur) {
            throw new IllegalArgumentException("Identifiant de moniteur invalide.", erreur);
        }
        if (id <= 0) {
            throw new IllegalArgumentException("Identifiant de moniteur invalide.");
        }
        return id;
    }
}
