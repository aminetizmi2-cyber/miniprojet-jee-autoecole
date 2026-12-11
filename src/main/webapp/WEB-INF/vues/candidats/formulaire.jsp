<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="base" value="${pageContext.request.contextPath}/app/candidats"/>
<c:set var="modification" value="${candidat.id gt 0}"/>
<%@ include file="/WEB-INF/vues/commun/entete.jspf" %>
<%@ include file="/WEB-INF/vues/commun/menu.jspf" %>
<style>
    .cand-formulaire { max-width: 36rem; padding: 1.2rem; background: white; border: 1px solid #d7dfe8; border-radius: 6px; }
    .cand-champ { margin-bottom: 1rem; }
    .cand-champ label { display: block; margin-bottom: .3rem; font-weight: 600; }
    .cand-champ input, .cand-champ select { width: 100%; box-sizing: border-box; padding: .5rem .6rem; border: 1px solid #b9c5d3; border-radius: 4px; font-size: 1rem; }
    .cand-erreur { display: block; margin-top: .25rem; color: #a93232; font-size: .9rem; }
    .cand-boutons { display: flex; gap: .6rem; }
    .cand-bouton { display: inline-block; padding: .5rem 1rem; border: 0; border-radius: 4px; background: #14344d; color: white; text-decoration: none; cursor: pointer; font-size: 1rem; }
    .cand-bouton-clair { background: #e4eaf1; color: #182b3b; }
    .cand-alerte { padding: .7rem 1rem; margin: 1rem 0; border-left: 4px solid #a93232; background: #fbe9e9; }
</style>

<h1><c:choose><c:when test="${modification}">Modifier le candidat</c:when><c:otherwise>Nouveau candidat</c:otherwise></c:choose></h1>

<c:if test="${not empty erreurs.general}">
    <div class="cand-alerte"><c:out value="${erreurs.general}"/></div>
</c:if>

<form class="cand-formulaire" method="post" action="${base}/${modification ? 'modifier' : 'creer'}">
    <c:if test="${modification}">
        <input type="hidden" name="id" value="${candidat.id}">
    </c:if>

    <div class="cand-champ">
        <label for="nom">Nom</label>
        <input type="text" id="nom" name="nom" value="<c:out value='${candidat.nom}'/>">
        <c:if test="${not empty erreurs.nom}"><span class="cand-erreur"><c:out value="${erreurs.nom}"/></span></c:if>
    </div>

    <div class="cand-champ">
        <label for="prenom">Prénom</label>
        <input type="text" id="prenom" name="prenom" value="<c:out value='${candidat.prenom}'/>">
        <c:if test="${not empty erreurs.prenom}"><span class="cand-erreur"><c:out value="${erreurs.prenom}"/></span></c:if>
    </div>

    <div class="cand-champ">
        <label for="cin">CIN</label>
        <input type="text" id="cin" name="cin" value="<c:out value='${candidat.cin}'/>">
        <c:if test="${not empty erreurs.cin}"><span class="cand-erreur"><c:out value="${erreurs.cin}"/></span></c:if>
    </div>

    <div class="cand-champ">
        <label for="email">Email</label>
        <input type="text" id="email" name="email" value="<c:out value='${candidat.email}'/>">
        <c:if test="${not empty erreurs.email}"><span class="cand-erreur"><c:out value="${erreurs.email}"/></span></c:if>
    </div>

    <div class="cand-champ">
        <label for="telephone">Téléphone</label>
        <input type="text" id="telephone" name="telephone" value="<c:out value='${candidat.telephone}'/>">
        <c:if test="${not empty erreurs.telephone}"><span class="cand-erreur"><c:out value="${erreurs.telephone}"/></span></c:if>
    </div>

    <div class="cand-champ">
        <label for="dateInscription">Date d'inscription</label>
        <input type="date" id="dateInscription" name="dateInscription" value="<c:out value='${candidat.dateInscription}'/>">
        <c:if test="${not empty erreurs.dateInscription}"><span class="cand-erreur"><c:out value="${erreurs.dateInscription}"/></span></c:if>
    </div>

    <div class="cand-champ">
        <label for="statut">Statut</label>
        <select id="statut" name="statut">
            <option value="ACTIF" ${candidat.statut == 'ACTIF' ? 'selected' : ''}>Actif</option>
            <option value="INACTIF" ${candidat.statut == 'INACTIF' ? 'selected' : ''}>Inactif</option>
        </select>
        <c:if test="${not empty erreurs.statut}"><span class="cand-erreur"><c:out value="${erreurs.statut}"/></span></c:if>
    </div>

    <div class="cand-champ">
        <label for="nbLeconsForfait">Nombre de leçons du forfait</label>
        <input type="number" id="nbLeconsForfait" name="nbLeconsForfait" step="1" value="<c:out value='${candidat.nbLeconsForfait}'/>">
        <c:if test="${not empty erreurs.nbLeconsForfait}"><span class="cand-erreur"><c:out value="${erreurs.nbLeconsForfait}"/></span></c:if>
    </div>

    <div class="cand-boutons">
        <button class="cand-bouton" type="submit">Enregistrer</button>
        <a class="cand-bouton cand-bouton-clair" href="${base}/">Annuler</a>
    </div>
</form>
<%@ include file="/WEB-INF/vues/commun/pied.jspf" %>
