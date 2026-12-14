<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.beneficiaries eq null}"><c:redirect url="/viewBeneficiaries"/></c:if>
<c:set var="pageTitle" value="Beneficiaries"/><c:set var="pageSubtitle" value="Manage your saved recipients for internal transfers."/><c:set var="pageRole" value="Customer"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel ">
<div class="section-head"><h2>Saved beneficiaries</h2><a class="btn primary" href="${pageContext.request.contextPath}/customer/addBeneficiary.jsp">Add beneficiary</a></div><c:choose><c:when test="${empty requestScope.beneficiaries}"><div class="empty"><strong>No beneficiaries yet</strong><p>Records will appear here when available.</p></div></c:when><c:otherwise>
<div class="table-wrap" tabindex="0" role="region" aria-label="beneficiaries yet table">
<table>
<thead><tr><th scope="col">ID</th><th scope="col">Name</th><th scope="col">Account ID</th><th scope="col">Added</th><th scope="col">Action</th></tr>
</thead>
<tbody>
<c:forEach var="b" items="${requestScope.beneficiaries}"><tr><td><c:out value="${b.beneficiaryId}"/></td><td><c:out value="${b.beneficiaryName}"/></td><td><c:out value="${b.beneficiaryAccNum}"/></td><td><c:out value="${b.date}"/></td><td>
<form method="post" action="${pageContext.request.contextPath}/deleteBeneficiary" class="inline-form" data-confirm="Remove this beneficiary?"><input type="hidden" name="id" value="${b.beneficiaryId}"><button type="submit" class="btn danger small">Remove</button>
</form></td></tr>
</c:forEach>
</tbody>
</table></div></c:otherwise></c:choose>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
