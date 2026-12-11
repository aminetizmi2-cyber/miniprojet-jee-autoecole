package ma.estk.autoecole.web.filtre;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.estk.autoecole.modele.Utilisateur;

@WebFilter("/app/*")
public final class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest requete, ServletResponse reponse,
                         FilterChain chaine) throws IOException, ServletException {
        HttpServletRequest http = (HttpServletRequest) requete;
        HttpServletResponse resultat = (HttpServletResponse) reponse;
        HttpSession session = http.getSession(false);
        Object compte = session == null ? null : session.getAttribute("utilisateurConnecte");

        if (!(compte instanceof Utilisateur)) {
            resultat.sendRedirect(http.getContextPath() + "/connexion");
            return;
        }

        resultat.setHeader("Cache-Control", "no-store");
        chaine.doFilter(requete, reponse);
    }
}