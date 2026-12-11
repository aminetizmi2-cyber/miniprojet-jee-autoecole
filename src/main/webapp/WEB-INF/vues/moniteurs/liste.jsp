<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ include file="/WEB-INF/vues/commun/entete.jspf" %>
<%@ include file="/WEB-INF/vues/commun/menu.jspf" %>

<c:set var="admin" value="${sessionScope.utilisateurConnecte.role eq 'ADMIN'}"/>
<h1>Moniteurs</h1>

<c:if test="${not empty requestScope.messageSucces}">
    <p role="status"><c:out value="${requestScope.messageSucces}"/></p>
</c:if>
<c:if test="${not empty requestScope.erreurs}">
    <p role="alert"><c:out value="${requestScope.erreurs}"/></p>
</c:if>

<form method="get" action="${pageContext.request.contextPath}/app/moniteurs">
    <label for="texte">Nom ou prénom</label>
    <input type="search" id="texte" name="texte"
           value="${fn:escapeXml(requestScope.texte)}">

    <label for="filtreActif">Statut</label>
    <select id="filtreActif" name="filtreActif">
        <option value="">Tous</option>
        <option value="ACTIF" ${requestScope.filtreActif eq 'ACTIF' ? 'selected' : ''}>Actifs</option>
        <option value="INACTIF" ${requestScope.filtreActif eq 'INACTIF' ? 'selected' : ''}>Inactifs</option>
    </select>
    <button type="submit">Rechercher</button>
</form>

<c:if test="${admin}">
    <p><a href="${pageContext.request.contextPath}/app/moniteurs/nouveau">Ajouter un moniteur</a></p>
</c:if>

<c:choose>
    <c:when test="${empty requestScope.moniteurs}">
        <p>Aucun moniteur trouvé.</p>
    </c:when>
    <c:otherwise>
        <table>
            <thead>
                <tr>
                    <th scope="col">Nom</th>
                    <th scope="col">Prénom</th>
                    <th scope="col">E-mail</th>
                    <th scope="col">Téléphone</th>
                    <th scope="col">Statut</th>
                    <c:if test="${admin}"><th scope="col">Actions</th></c:if>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="moniteur" items="${requestScope.moniteurs}">
                    <tr>
                        <td><c:out value="${moniteur.nom}"/></td>
                        <td><c:out value="${moniteur.prenom}"/></td>
                        <td><c:out value="${moniteur.email}" default="—"/></td>
                        <td><c:out value="${moniteur.telephone}" default="—"/></td>
                        <td>${moniteur.actif ? 'Actif' : 'Inactif'}</td>
                        <c:if test="${admin}">
                            <td>
                                <a href="${pageContext.request.contextPath}/app/moniteurs/modifier?id=${moniteur.id}">Modifier</a>
                                <form method="post"
                                      action="${pageContext.request.contextPath}/app/moniteurs/supprimer"
                                      onsubmit="return window.confirm('Supprimer ce moniteur ?');">
                                    <input type="hidden" name="id" value="${moniteur.id}">
                                    <button type="submit">Supprimer</button>
                                </form>
                            </td>
                        </c:if>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/vues/commun/pied.jspf" %>
