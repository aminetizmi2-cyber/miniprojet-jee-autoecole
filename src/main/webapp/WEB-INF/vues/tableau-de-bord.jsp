<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/WEB-INF/vues/commun/entete.jspf" %>
<%@ include file="/WEB-INF/vues/commun/menu.jspf" %>


<h1>Tableau de bord</h1>
<p>Connect&eacute; en tant que
    <c:out value="${sessionScope.utilisateurConnecte.identifiant}"/>
    (<c:out value="${sessionScope.utilisateurConnecte.role}"/>).
</p>

<%@ include file="/WEB-INF/vues/commun/pied.jspf" %>