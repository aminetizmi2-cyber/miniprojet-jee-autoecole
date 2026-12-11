<%@ page pageEncoding="UTF-8" %>
<%@ page import="java.util.List, ma.estk.autoecole.modele.Seance, java.time.format.DateTimeFormatter" %>
<%
    List<Seance> seances = (List<Seance>) request.getAttribute("seances");
    String erreur = (String) request.getAttribute("erreur");
    String succes = request.getParameter("succes");
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Gestion des Séances - Auto-école</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
    <style>
        .badge { padding: 3px 8px; border-radius: 4px; font-size: 0.85em; font-weight: bold; }
        .badge-PLANIFIEE { background: #dbeafe; color: #1e40af; }
        .badge-TERMINEE { background: #dcfce7; color: #166534; }
        .badge-ANNULEE { background: #fee2e2; color: #991b1b; }
        .alerte-ok { background: #dcfce7; color: #166534; padding: 10px; border-radius: 5px; margin-bottom: 15px; }
        .alerte-err { background: #fee2e2; color: #991b1b; padding: 10px; border-radius: 5px; margin-bottom: 15px; }
        table { width: 100%; border-collapse: collapse; margin-top: 15px; }
        th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
        th { background-color: #f3f4f6; }
        .actions-inline { display: flex; gap: 6px; align-items: center; flex-wrap: wrap; }
    </style>
</head>
<body>
<header class="entete-site">
    <div class="conteneur">Auto-école — Planning des Séances</div>
</header>
<main class="conteneur contenu">
    <div style="display:flex; justify-content:space-between; align-items:center;">
        <h2>Liste des séances</h2>
        <a href="${pageContext.request.contextPath}/seances?action=nouveau" class="btn">+ Planifier une séance</a>
    </div>

    <% if ("creation".equals(succes)) { %>
        <div class="alerte-ok">Séance planifiée avec succès.</div>
    <% } else if ("modification".equals(succes)) { %>
        <div class="alerte-ok">Séance modifiée avec succès.</div>
    <% } else if ("statut".equals(succes)) { %>
        <div class="alerte-ok">Statut de la séance mis à jour.</div>
    <% } %>

    <% if (erreur != null) { %>
        <div class="alerte-err"><%= erreur %></div>
    <% } %>

    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Candidat</th>
                <th>Moniteur</th>
                <th>Début</th>
                <th>Fin</th>
                <th>Statut</th>
                <th>Notes</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
        <% if (seances == null || seances.isEmpty()) { %>
            <tr><td colspan="8" style="text-align:center;">Aucune séance enregistrée.</td></tr>
        <% } else {
            for (Seance s : seances) { %>
            <tr>
                <td><%= s.getId() %></td>
                <td><%= s.getCandidatNomComplet() %></td>
                <td><%= s.getMoniteurNomComplet() %></td>
                <td><%= s.getDebut() != null ? s.getDebut().format(fmt) : "" %></td>
                <td><%= s.getFin() != null ? s.getFin().format(fmt) : "" %></td>
                <td><span class="badge badge-<%= s.getStatut() %>"><%= s.getStatut() %></span></td>
                <td><%= s.getNotes() != null ? s.getNotes() : "" %></td>
                <td>
                    <% if ("PLANIFIEE".equals(s.getStatut())) { %>
                    <div class="actions-inline">
                        <a href="${pageContext.request.contextPath}/seances?action=modifier&id=<%= s.getId() %>">Modifier</a>

                        <form method="post" action="${pageContext.request.contextPath}/seances" style="margin:0;">
                            <input type="hidden" name="action" value="statut">
                            <input type="hidden" name="id" value="<%= s.getId() %>">
                            <input type="hidden" name="statut" value="TERMINEE">
                            <button type="submit">Terminer</button>
                        </form>

                        <form method="post" action="${pageContext.request.contextPath}/seances" style="margin:0;">
                            <input type="hidden" name="action" value="statut">
                            <input type="hidden" name="id" value="<%= s.getId() %>">
                            <input type="hidden" name="statut" value="ANNULEE">
                            <button type="submit" onclick="return confirm('Annuler cette séance ?');">Annuler</button>
                        </form>
                    </div>
                    <% } else { %>
                        <em>Clôturée</em>
                    <% } %>
                </td>
            </tr>
        <%  }
           } %>
        </tbody>
    </table>
</main>
</body>
</html>