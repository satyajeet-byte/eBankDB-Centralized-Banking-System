<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.accounts eq null}"><c:redirect url="/viewAccounts"/></c:if>
<c:set var="pageTitle" value="My accounts"/><c:set var="pageSubtitle" value="Review your available balances and account operations."/><c:set var="pageRole" value="Customer"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:if test="${param.success eq 'deposit'}"><div class="alert success" role="status">Funds added successfully.</div></c:if><c:set var="totalBalance" value="0"/><c:set var="activeCount" value="0"/>
<c:forEach var="a" items="${requestScope.accounts}"><c:set var="totalBalance" value="${totalBalance + a.balance}"/><c:if test="${a.status eq 'Active'}"><c:set var="activeCount" value="${activeCount + 1}"/></c:if>
</c:forEach>
<div class="stats"><div class="stat"><span>Open accounts</span><strong>${fn:length(requestScope.accounts)}</strong></div><div class="stat"><span>Total balance</span><strong>₹ <fmt:formatNumber value="${totalBalance}" minFractionDigits="2" maxFractionDigits="2"/></strong></div><div class="stat"><span>Active accounts</span><strong>${activeCount}</strong></div></div>
<section class="panel ">
<div class="section-head"><h2>Account list</h2><a class="btn primary" href="${pageContext.request.contextPath}/createAccount">Open account</a></div><c:choose><c:when test="${empty requestScope.accounts}"><div class="empty"><strong>No accounts yet</strong><p>Records will appear here when available.</p></div></c:when><c:otherwise>
<div class="table-wrap" tabindex="0" role="region" aria-label="accounts yet table">
<table>
<thead><tr><th scope="col">Account ID</th><th scope="col">Balance</th><th scope="col">Type</th><th scope="col">Status</th><th scope="col">Actions</th></tr>
</thead>
<tbody>
<c:forEach var="a" items="${requestScope.accounts}"><tr><td><c:out value="${a.accountId}"/></td><td>₹ <fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></td><td><c:out value="${a.accountType}"/></td><td><span class="status ${a.status eq 'Active' or a.status eq 'Success' or a.status eq 'Credit' ? 'good' : (a.status eq 'Frozen' or a.status eq 'Pending' ? 'warn' : (a.status eq 'Closed' or a.status eq 'Debit' or a.status eq 'Transfer' ? 'muted' : 'neutral'))}"><c:out value="${a.status}" default="—"/></span></td><td>
<div class="actions"><a class="btn small" href="${pageContext.request.contextPath}/viewTransactions?accountId=${a.accountId}">History</a><c:if test="${a.status eq 'Active'}"><a class="btn small" href="${pageContext.request.contextPath}/addFunds?accountId=${a.accountId}">Add funds</a><a class="btn small" href="${pageContext.request.contextPath}/createFD?accountId=${a.accountId}">Create FD</a></c:if></div></td></tr>
</c:forEach>
</tbody>
</table></div></c:otherwise></c:choose>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
