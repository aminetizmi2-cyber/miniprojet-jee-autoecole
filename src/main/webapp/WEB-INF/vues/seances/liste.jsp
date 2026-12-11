<%@ page pageEncoding="UTF-8" %>
<%@ page import="java.util.List, ma.estk.autoecole.modele.Seance, java.time.format.DateTimeFormatter" %>
<%
    List<Seance> seances = (List<Seance>) request.getAttribute("seances");
    String erreur = (String) request.getAttribute("erreurs");
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/WEB-INF/vues/commun/entete.jspf" %>
<%@ include file="/WEB-INF/vues/commun/menu.jspf" %>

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
    <div style="display:flex; justify-content:space-between; align-items:center;">
        <h2>Liste des séances</h2>
        <a href="${pageContext.request.contextPath}/app/seances/nouveau" class="btn">+ Planifier une séance</a>
    </div>

    <c:if test="${not empty requestScope.messageSucces}">
        <div class="alerte-ok" role="status"><c:out value="${requestScope.messageSucces}"/></div>
    </c:if>

    <% if (erreur != null) { %>
        <div class="alerte-err"><c:out value="${requestScope.erreurs}"/></div>
    <% } %>

    <form method="get" action="${pageContext.request.contextPath}/app/seances">
        <label for="candidatId">Candidat</label>
        <select id="candidatId" name="candidatId">
            <option value="">Tous les candidats</option>
            <c:forEach var="option" items="${requestScope.candidatsFiltre}">
                <option value="${option.key}" ${requestScope.filtreCandidatId eq option.key ? 'selected' : ''}>
                    <c:out value="${option.value}"/>
                </option>
            </c:forEach>
        </select>

        <label for="statut">Statut</label>
        <select id="statut" name="statut">
            <option value="">Tous les statuts</option>
            <option value="PLANIFIEE" ${requestScope.filtreStatut eq 'PLANIFIEE' ? 'selected' : ''}>Planifiée</option>
            <option value="TERMINEE" ${requestScope.filtreStatut eq 'TERMINEE' ? 'selected' : ''}>Terminée</option>
            <option value="ANNULEE" ${requestScope.filtreStatut eq 'ANNULEE' ? 'selected' : ''}>Annulée</option>
        </select>
        <button type="submit">Filtrer</button>
        <a href="${pageContext.request.contextPath}/app/seances">Réinitialiser</a>
    </form>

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
            for (Seance s : seances) {
                pageContext.setAttribute("seanceLigne", s);
            %>
            <tr>
                <td><%= s.getId() %></td>
                <td><c:out value="${seanceLigne.candidatNomComplet}"/></td>
                <td><c:out value="${seanceLigne.moniteurNomComplet}"/></td>
                <td><%= s.getDebut() != null ? s.getDebut().format(fmt) : "" %></td>
                <td><%= s.getFin() != null ? s.getFin().format(fmt) : "" %></td>
                <td><span class="badge badge-<%= s.getStatut() %>"><%= s.getStatut() %></span></td>
                <td><c:out value="${seanceLigne.notes}"/></td>
                <td>
                    <% if ("PLANIFIEE".equals(s.getStatut())) { %>
                    <div class="actions-inline">
                        <a href="${pageContext.request.contextPath}/app/seances/modifier?id=<%= s.getId() %>">Modifier</a>

                        <form method="post" action="${pageContext.request.contextPath}/app/seances/modifier" style="margin:0;">
                            <input type="hidden" name="action" value="statut">
                            <input type="hidden" name="id" value="<%= s.getId() %>">
                            <input type="hidden" name="statut" value="TERMINEE">
                            <button type="submit">Terminer</button>
                        </form>

                        <form method="post" action="${pageContext.request.contextPath}/app/seances/modifier" style="margin:0;">
                            <input type="hidden" name="action" value="statut">
                            <input type="hidden" name="id" value="<%= s.getId() %>">
                            <input type="hidden" name="statut" value="ANNULEE">
                            <button type="submit" onclick="return confirm('Annuler cette séance ?');">Annuler</button>
                        </form>
                    </div>
                    <% } else { %>
                        <em>Clôturée</em>
                    <% } %>
                    <form method="post" action="${pageContext.request.contextPath}/app/seances/supprimer"
                          onsubmit="return window.confirm('Supprimer définitivement cette séance ?');">
                        <input type="hidden" name="id" value="<%= s.getId() %>">
                        <button type="submit">Supprimer</button>
                    </form>
                </td>
            </tr>
        <%  }
           } %>
        </tbody>
    </table>
<%@ include file="/WEB-INF/vues/commun/pied.jspf" %>