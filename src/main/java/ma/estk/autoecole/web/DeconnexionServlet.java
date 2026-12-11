package ma.estk.autoecole.web;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/deconnexion")
public final class DeconnexionServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws IOException {
        HttpSession session = requete.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        reponse.sendRedirect(requete.getContextPath() + "/connexion");
    }
}