<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ include file="/WEB-INF/vues/commun/entete.jspf" %>
<%@ include file="/WEB-INF/vues/commun/menu.jspf" %>

<h1>${requestScope.modification ? 'Modifier un moniteur' : 'Ajouter un moniteur'}</h1>

<c:if test="${not empty requestScope.erreurs}">
    <p role="alert"><c:out value="${requestScope.erreurs}"/></p>
</c:if>

<c:set var="action" value="${requestScope.modification ? 'modifier' : 'creer'}"/>
<form method="post" action="${pageContext.request.contextPath}/app/moniteurs/${action}">
    <c:if test="${requestScope.modification}">
        <input type="hidden" name="id" value="${requestScope.moniteurSaisi.id}">
    </c:if>

    <p>
        <label for="nom">Nom</label><br>
        <input type="text" id="nom" name="nom" maxlength="100" required
               value="${fn:escapeXml(requestScope.moniteurSaisi.nom)}">
    </p>

    <p>
        <label for="prenom">Prénom</label><br>
        <input type="text" id="prenom" name="prenom" maxlength="100" required
               value="${fn:escapeXml(requestScope.moniteurSaisi.prenom)}">
    </p>

    <p>
        <label for="email">E-mail</label><br>
        <input type="email" id="email" name="email" maxlength="254"
               value="${fn:escapeXml(requestScope.moniteurSaisi.email)}">
    </p>

    <p>
        <label for="telephone">Téléphone</label><br>
        <input type="tel" id="telephone" name="telephone" maxlength="30"
               value="${fn:escapeXml(requestScope.moniteurSaisi.telephone)}">
    </p>

    <p>
        <label>
            <input type="checkbox" name="actif" value="true"
                   ${requestScope.moniteurSaisi.actif ? 'checked' : ''}>
            Actif
        </label>
    </p>

    <button type="submit">Enregistrer</button>
    <a href="${pageContext.request.contextPath}/app/moniteurs">Annuler</a>
</form>

<%@ include file="/WEB-INF/vues/commun/pied.jspf" %>
