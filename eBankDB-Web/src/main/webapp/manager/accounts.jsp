<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.accounts eq null}"><c:redirect url="/managerAccounts"/></c:if>
<c:set var="pageTitle" value="Manage accounts"/><c:set var="pageSubtitle" value="Search accounts and update eligible account statuses."/><c:set var="pageRole" value="Manager"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel ">
<form method="get" action="${pageContext.request.contextPath}/managerAccounts" class="search-form">
<div class="field"><label for="accountId">Account ID</label><input id="accountId" name="accountId" type="text" value="<c:out value="${param.accountId}"/>" inputmode="numeric" maxlength="10" pattern="[0-9]{1,10}" placeholder="Enter ID"></div>
<div class="actions"><button type="submit" class="btn primary">Search</button><a class="btn secondary" href="${pageContext.request.contextPath}/managerAccounts?action=showAll">Show all</a></div>
</form><c:choose><c:when test="${empty requestScope.accounts}"><div class="empty"><strong>No matching accounts</strong><p>Records will appear here when available.</p></div></c:when><c:otherwise>
<div class="table-wrap" tabindex="0" role="region" aria-label="matching accounts table">
<table>
<thead><tr><th scope="col">Account ID</th><th scope="col">Customer ID</th><th scope="col">Balance</th><th scope="col">Type</th><th scope="col">Status</th><th scope="col">Actions</th></tr>
</thead>
<tbody>
<c:forEach var="a" items="${requestScope.accounts}"><tr><td><c:out value="${a.accountId}"/></td><td><c:out value="${a.customerId}"/></td><td>₹ <fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></td><td><c:out value="${a.accountType}"/></td><td><span class="status ${a.status eq 'Active' or a.status eq 'Success' or a.status eq 'Credit' ? 'good' : (a.status eq 'Frozen' or a.status eq 'Pending' ? 'warn' : (a.status eq 'Closed' or a.status eq 'Debit' or a.status eq 'Transfer' ? 'muted' : 'neutral'))}"><c:out value="${a.status}" default="—"/></span></td><td>
<div class="actions"><c:choose><c:when test="${a.status eq 'Active'}">
<form method="post" action="${pageContext.request.contextPath}/managerAccountAction" class="inline-form" data-confirm="Freeze this account?"><input type="hidden" name="accountId" value="${a.accountId}"><input type="hidden" name="action" value="freeze"><input type="hidden" name="currentSearchId" value="<c:out value="${requestScope.error eq 'invalidId' or param.action eq 'showAll' ? '' : param.accountId}"/>"><button type="submit" class="btn secondary small">Freeze</button>
</form></c:when><c:when test="${a.status eq 'Frozen'}">
<form method="post" action="${pageContext.request.contextPath}/managerAccountAction" class="inline-form" data-confirm="Activate this account?"><input type="hidden" name="accountId" value="${a.accountId}"><input type="hidden" name="action" value="activate"><input type="hidden" name="currentSearchId" value="<c:out value="${requestScope.error eq 'invalidId' or param.action eq 'showAll' ? '' : param.accountId}"/>"><button type="submit" class="btn primary small">Activate</button>
</form></c:when></c:choose><c:if test="${a.status ne 'Closed'}">
<form method="post" action="${pageContext.request.contextPath}/managerAccountAction" class="inline-form" data-confirm="Close this account?"><input type="hidden" name="accountId" value="${a.accountId}"><input type="hidden" name="action" value="close"><input type="hidden" name="currentSearchId" value="<c:out value="${requestScope.error eq 'invalidId' or param.action eq 'showAll' ? '' : param.accountId}"/>"><button type="submit" class="btn danger small">Close</button>
</form></c:if><c:if test="${a.status eq 'Closed'}">—</c:if></div></td></tr>
</c:forEach>
</tbody>
</table></div></c:otherwise></c:choose><p class="hint">Closing requires zero balance and no active fixed deposits. Closed accounts cannot be reactivated.</p>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
