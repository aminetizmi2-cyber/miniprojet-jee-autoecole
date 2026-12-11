<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/WEB-INF/vues/commun/entete.jspf" %>
<%@ include file="/WEB-INF/vues/commun/menu.jspf" %>


<h1>Tableau de bord</h1>
<p>Connect&eacute; en tant que
    <c:out value="${sessionScope.utilisateurConnecte.identifiant}"/>
    (<c:out value="${sessionScope.utilisateurConnecte.role}"/>).
</p>

<dl class="statistiques-dashboard">
    <div>
        <dt>Candidats</dt>
        <dd><c:out value="${requestScope.totalCandidats}"/></dd>
    </div>
    <div>
        <dt>Moniteurs actifs</dt>
        <dd><c:out value="${requestScope.totalMoniteursActifs}"/></dd>
    </div>
    <div>
        <dt>Séances planifiées</dt>
        <dd><c:out value="${requestScope.totalSeancesPlanifiees}"/></dd>
    </div>
</dl>

<%@ include file="/WEB-INF/vues/commun/pied.jspf" %>