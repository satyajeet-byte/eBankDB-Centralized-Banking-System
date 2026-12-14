<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.data eq null}"><c:redirect url="/employeeCustomerView"/></c:if>
<c:set var="pageTitle" value="Customer directory"/><c:set var="pageSubtitle" value="Search customer details and linked accounts."/><c:set var="pageRole" value="Employee"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel ">
<form method="get" action="${pageContext.request.contextPath}/employeeCustomerView" class="search-form">
<div class="field"><label for="customerId">Customer ID</label><input id="customerId" name="customerId" type="text" value="<c:out value="${param.customerId}"/>" inputmode="numeric" maxlength="10" pattern="[0-9]{1,10}" placeholder="Enter ID"></div>
<div class="actions"><button type="submit" class="btn primary">Search</button><a class="btn secondary" href="${pageContext.request.contextPath}/employeeCustomerView?action=showAll">Show all</a></div>
</form><c:choose><c:when test="${empty requestScope.data}"><div class="empty"><strong>No matching customers</strong><p>Records will appear here when available.</p></div></c:when><c:otherwise>
<div class="table-wrap" tabindex="0" role="region" aria-label="matching customers table">
<table>
<thead><tr><th scope="col">Customer ID</th><th scope="col">Name</th><th scope="col">Email</th><th scope="col">Phone</th><th scope="col">Account ID</th><th scope="col">Type</th><th scope="col">Balance</th><th scope="col">Status</th><th scope="col">Branch</th></tr>
</thead>
<tbody>
<c:forEach var="r" items="${requestScope.data}"><tr><td><c:out value="${r.customer_id}"/></td><td><c:out value="${r.customer_name}"/></td><td><c:out value="${r.email}"/></td><td><c:out value="${r.phone}"/></td><td><c:out value="${r.account_id}" default="—"/></td><td><c:out value="${r.account_type}" default="—"/></td><td><c:choose><c:when test="${r.balance ne null}">₹ <fmt:formatNumber value="${r.balance}" minFractionDigits="2" maxFractionDigits="2"/></c:when><c:otherwise>—</c:otherwise></c:choose></td><td><span class="status ${r.account_status eq 'Active' or r.account_status eq 'Success' or r.account_status eq 'Credit' ? 'good' : (r.account_status eq 'Frozen' or r.account_status eq 'Pending' ? 'warn' : (r.account_status eq 'Closed' or r.account_status eq 'Debit' or r.account_status eq 'Transfer' ? 'muted' : 'neutral'))}"><c:out value="${r.account_status}" default="—"/></span></td><td><c:out value="${r.branch_name}" default="—"/></td></tr>
</c:forEach>
</tbody>
</table></div></c:otherwise></c:choose>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
