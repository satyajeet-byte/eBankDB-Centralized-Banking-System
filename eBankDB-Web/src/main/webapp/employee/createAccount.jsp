<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.customers eq null}"><c:redirect url="/customersWithoutAccounts"/></c:if>
<c:set var="pageTitle" value="Open customer account"/><c:set var="pageSubtitle" value="Choose a customer who has not yet opened an account."/><c:set var="pageRole" value="Employee"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel "><c:choose><c:when test="${empty requestScope.customers}"><div class="empty"><strong>No customers without accounts</strong><p>Records will appear here when available.</p></div></c:when><c:otherwise>
<div class="table-wrap" tabindex="0" role="region" aria-label="customers without accounts table">
<table>
<thead><tr><th scope="col">Customer ID</th><th scope="col">Name</th><th scope="col">Action</th></tr>
</thead>
<tbody>
<c:forEach var="cst" items="${requestScope.customers}"><tr><td><c:out value="${cst.customerId}"/></td><td><c:out value="${cst.name}"/></td><td><a class="btn primary small" href="${pageContext.request.contextPath}/employeeCreateAccount?customerId=${cst.customerId}">Create account</a></td></tr>
</c:forEach>
</tbody>
</table></div></c:otherwise></c:choose>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
