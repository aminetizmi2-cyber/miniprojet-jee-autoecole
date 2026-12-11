<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ include file="/WEB-INF/vues/commun/entete.jspf" %>

<section aria-labelledby="titre-connexion">
    <h1 id="titre-connexion">Connexion</h1>

    <c:if test="${not empty requestScope.erreurs}">
        <p role="alert"><c:out value="${requestScope.erreurs}"/></p>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/connexion">
        <p>
            <label for="identifiant">Identifiant</label><br>
            <input type="text" id="identifiant" name="identifiant"
                   value="${fn:escapeXml(requestScope.identifiantSaisi)}"
                   autocomplete="username" maxlength="60" required>
        </p>
        <p>
            <label for="motDePasse">Mot de passe</label><br>
            <input type="password" id="motDePasse" name="motDePasse"
                   autocomplete="current-password" required>
        </p>
        <button type="submit">Se connecter</button>
    </form>
</section>

<%@ include file="/WEB-INF/vues/commun/pied.jspf" %>