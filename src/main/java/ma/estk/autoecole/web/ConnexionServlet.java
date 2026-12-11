package ma.estk.autoecole.web;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.estk.autoecole.modele.Utilisateur;
import ma.estk.autoecole.service.AuthService;

@WebServlet("/connexion")
public final class ConnexionServlet extends HttpServlet {
    private AuthService serviceAuth;

    @Override
    public void init() throws ServletException {
        Object service = getServletContext().getAttribute("serviceAuth");
        if (!(service instanceof AuthService authentification)) {
            throw new ServletException("Le service d'authentification est indisponible.");
        }
        serviceAuth = authentification;
    }

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        afficherFormulaire(requete, reponse);
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        requete.setCharacterEncoding("UTF-8");
        String identifiant = requete.getParameter("identifiant");
        String saisie = requete.getParameter("motDePasse");
        char[] motDePasse = saisie == null ? new char[0] : saisie.toCharArray();

        Optional<Utilisateur> resultat;
        try {
            resultat = serviceAuth.authentifier(identifiant, motDePasse);
        } catch (IllegalStateException erreur) {
            getServletContext().log("Echec du service d'authentification.", erreur);
            reponse.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        } finally {
            Arrays.fill(motDePasse, '\0');
        }

        if (resultat.isEmpty()) {
            requete.setAttribute("erreurs", "Identifiant ou mot de passe incorrect.");
            requete.setAttribute("identifiantSaisi", identifiant);
            afficherFormulaire(requete, reponse);
            return;
        }

        HttpSession session = requete.getSession();
        requete.changeSessionId();
        session.setAttribute("utilisateurConnecte", resultat.get());
        reponse.sendRedirect(requete.getContextPath() + "/app/tableau-de-bord");
    }

    private void afficherFormulaire(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        requete.getRequestDispatcher("/WEB-INF/vues/auth/connexion.jsp")
                .forward(requete, reponse);
    }
}