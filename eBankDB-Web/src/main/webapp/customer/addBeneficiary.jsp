<%@ include file="/WEB-INF/jspf/tags.jspf" %>

<c:set var="pageTitle" value="Add beneficiary"/><c:set var="pageSubtitle" value="Enter the internal account ID and the exact account holder name."/><c:set var="pageRole" value="Customer"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel form-panel">
<form method="post" action="${pageContext.request.contextPath}/addBeneficiary">
<div class="field"><label for="name">Account holder name</label><input id="name" name="name" type="text" value="<c:out value="${param.name}"/>" required maxlength="100" autocomplete="off"></div>
<div class="field"><label for="accountNumber">Internal account ID</label><input id="accountNumber" name="accountNumber" type="text" value="<c:out value="${param.accountNumber}"/>" required inputmode="numeric" pattern="[0-9]{1,10}" maxlength="10"></div>
<div class="actions"><button type="submit" class="btn primary">Add beneficiary</button><a class="btn secondary" href="${pageContext.request.contextPath}/viewBeneficiaries">Cancel</a></div>
</form>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
