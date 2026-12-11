package ma.estk.autoecole.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/app/tableau-de-bord")
public final class TableauDeBordServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        requete.getRequestDispatcher("/WEB-INF/vues/tableau-de-bord.jsp")
                .forward(requete, reponse);
    }
}