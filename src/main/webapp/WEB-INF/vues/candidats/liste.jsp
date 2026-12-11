<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="base" value="${pageContext.request.contextPath}/app/candidats"/>
<%@ include file="/WEB-INF/vues/commun/entete.jspf" %>
<%@ include file="/WEB-INF/vues/commun/menu.jspf" %>
<style>
    .cand-barre { display: flex; justify-content: space-between; align-items: center; gap: 1rem; flex-wrap: wrap; }
    .cand-filtre { display: flex; gap: .5rem; flex-wrap: wrap; margin: 1rem 0; }
    .cand-filtre input, .cand-filtre select { padding: .45rem .6rem; border: 1px solid #b9c5d3; border-radius: 4px; }
    .cand-bouton { display: inline-block; padding: .45rem .9rem; border: 0; border-radius: 4px; background: #14344d; color: white; text-decoration: none; cursor: pointer; font-size: 1rem; }
    .cand-bouton-danger { background: #a93232; }
    .cand-bouton-clair { background: #e4eaf1; color: #182b3b; }
    .cand-table { width: 100%; border-collapse: collapse; background: white; }
    .cand-table th, .cand-table td { padding: .55rem .7rem; border-bottom: 1px solid #d7dfe8; text-align: left; }
    .cand-table th { background: #e4eaf1; }
    .cand-defile { overflow-x: auto; }
    .cand-actions { display: flex; gap: .4rem; }
    .cand-actions form { margin: 0; }
    .cand-succes { padding: .7rem 1rem; margin: 1rem 0; border-left: 4px solid #2e7d32; background: #e6f4e7; }
    .cand-alerte { padding: .7rem 1rem; margin: 1rem 0; border-left: 4px solid #a93232; background: #fbe9e9; }
</style>

<div class="cand-barre">
    <h1>Candidats</h1>
    <a class="cand-bouton" href="${base}/nouveau">Nouveau candidat</a>
</div>

<c:if test="${not empty sessionScope.messageSucces}">
    <div class="cand-succes"><c:out value="${sessionScope.messageSucces}"/></div>
    <c:remove var="messageSucces" scope="session"/>
</c:if>

<c:if test="${not empty erreurs.general}">
    <div class="cand-alerte"><c:out value="${erreurs.general}"/></div>
</c:if>

<form class="cand-filtre" method="get" action="${base}/">
    <input type="text" name="q" placeholder="Nom, prénom ou CIN" value="<c:out value='${texte}'/>">
    <select name="statut">
        <option value="">Tous les statuts</option>
        <option value="ACTIF" ${statut == 'ACTIF' ? 'selected' : ''}>Actif</option>
        <option value="INACTIF" ${statut == 'INACTIF' ? 'selected' : ''}>Inactif</option>
    </select>
    <button class="cand-bouton" type="submit">Rechercher</button>
    <a class="cand-bouton cand-bouton-clair" href="${base}/">Réinitialiser</a>
</form>

<c:choose>
    <c:when test="${empty candidats}">
        <p>Aucun candidat trouvé.</p>
    </c:when>
    <c:otherwise>
        <div class="cand-defile">
            <table class="cand-table">
                <thead>
                    <tr>
                        <th>Nom</th>
                        <th>Prénom</th>
                        <th>CIN</th>
                        <th>Email</th>
                        <th>Téléphone</th>
                        <th>Inscription</th>
                        <th>Statut</th>
                        <th>Forfait</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="c" items="${candidats}">
                        <tr>
                            <td><c:out value="${c.nom}"/></td>
                            <td><c:out value="${c.prenom}"/></td>
                            <td><c:out value="${c.cin}"/></td>
                            <td><c:out value="${c.email}"/></td>
                            <td><c:out value="${c.telephone}"/></td>
                            <td><c:out value="${c.dateInscription}"/></td>
                            <td><c:out value="${c.statut}"/></td>
                            <td><c:out value="${c.nbLeconsForfait}"/></td>
                            <td>
                                <div class="cand-actions">
                                    <a class="cand-bouton cand-bouton-clair" href="${base}/modifier?id=${c.id}">Modifier</a>
                                    <form method="post" action="${base}/supprimer"
                                          onsubmit="return confirm('Voulez-vous vraiment supprimer ce candidat ?');">
                                        <input type="hidden" name="id" value="${c.id}">
                                        <button class="cand-bouton cand-bouton-danger" type="submit">Supprimer</button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/vues/commun/pied.jspf" %>
