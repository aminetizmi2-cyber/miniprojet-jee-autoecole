<%@ page pageEncoding="UTF-8" %>
<%@ page import="java.util.Map, ma.estk.autoecole.modele.Seance" %>
<%
    Seance seance = (Seance) request.getAttribute("seance");
    boolean estModification = (seance != null && seance.getId() != null);
    Map<Long, String> candidats = (Map<Long, String>) request.getAttribute("candidats");
    Map<Long, String> moniteurs = (Map<Long, String>) request.getAttribute("moniteurs");
    String erreur = (String) request.getAttribute("erreur");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><%= estModification ? "Modifier une séance" : "Planifier une séance" %></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
    <style>
        .champ { margin-bottom: 12px; }
        .champ label { display: block; font-weight: bold; margin-bottom: 4px; }
        .champ select, .champ input, .champ textarea { width: 100%; max-width: 450px; padding: 8px; }
        .alerte-err { background: #fee2e2; color: #991b1b; padding: 10px; border-radius: 5px; margin-bottom: 15px; }
    </style>
</head>
<body>
<header class="entete-site">
    <div class="conteneur">Auto-école — <%= estModification ? "Modification de séance" : "Nouvelle séance" %></div>
</header>
<main class="conteneur contenu">
    <h2><%= estModification ? "Modifier la séance #" + seance.getId() : "Planifier une nouvelle séance" %></h2>

    <% if (erreur != null) { %>
        <div class="alerte-err"><%= erreur %></div>
    <% } %>

    <form method="post" action="${pageContext.request.contextPath}/seances">
        <% if (estModification) { %>
            <input type="hidden" name="id" value="<%= seance.getId() %>">
        <% } %>

        <div class="champ">
            <label for="candidatId">Candidat *</label>
            <select id="candidatId" name="candidatId" required>
                <option value="">-- Choisir un candidat actif --</option>
                <% if (candidats != null) {
                    for (Map.Entry<Long, String> entry : candidats.entrySet()) {
                        boolean selected = (seance != null && entry.getKey().equals(seance.getCandidatId()));
                %>
                    <option value="<%= entry.getKey() %>" <%= selected ? "selected" : "" %>><%= entry.getValue() %></option>
                <%  }
                   } %>
            </select>
        </div>

        <div class="champ">
            <label for="moniteurId">Moniteur *</label>
            <select id="moniteurId" name="moniteurId" required>
                <option value="">-- Choisir un moniteur actif --</option>
                <% if (moniteurs != null) {
                    for (Map.Entry<Long, String> entry : moniteurs.entrySet()) {
                        boolean selected = (seance != null && entry.getKey().equals(seance.getMoniteurId()));
                %>
                    <option value="<%= entry.getKey() %>" <%= selected ? "selected" : "" %>><%= entry.getValue() %></option>
                <%  }
                   } %>
            </select>
        </div>

        <div class="champ">
            <label for="debut">Date et heure de début *</label>
            <input type="datetime-local" id="debut" name="debut" required
                   value="<%= (seance != null && seance.getDebut() != null) ? seance.getDebut().toString() : "" %>">
        </div>

        <div class="champ">
            <label for="fin">Date et heure de fin *</label>
            <input type="datetime-local" id="fin" name="fin" required
                   value="<%= (seance != null && seance.getFin() != null) ? seance.getFin().toString() : "" %>">
        </div>

        <div class="champ">
            <label for="notes">Notes (optionnel)</label>
            <textarea id="notes" name="notes" rows="3" maxlength="255"><%= (seance != null && seance.getNotes() != null) ? seance.getNotes() : "" %></textarea>
        </div>

        <button type="submit"><%= estModification ? "Enregistrer les modifications" : "Planifier la séance" %></button>
        <a href="${pageContext.request.contextPath}/seances" style="margin-left:10px;">Annuler</a>
    </form>
</main>
</body>
</html>