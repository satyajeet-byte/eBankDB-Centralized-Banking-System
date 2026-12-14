<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.transactions eq null}"><c:redirect url="/transactionSummary"/></c:if>
<c:set var="pageTitle" value="Transaction summary"/><c:set var="pageSubtitle" value="Review transaction counts and amounts grouped by account and type."/><c:set var="pageRole" value="Employee"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel ">
<form method="get" action="${pageContext.request.contextPath}/transactionSummary" class="search-form">
<div class="field"><label for="accountId">Account ID</label><input id="accountId" name="accountId" type="text" value="<c:out value="${param.accountId}"/>" inputmode="numeric" maxlength="10" pattern="[0-9]{1,10}" placeholder="Enter ID"></div>
<div class="actions"><button type="submit" class="btn primary">Search</button><a class="btn secondary" href="${pageContext.request.contextPath}/transactionSummary?action=showAll">Show all</a></div>
</form><c:choose><c:when test="${empty requestScope.transactions}"><div class="empty"><strong>No matching transaction summaries</strong><p>Records will appear here when available.</p></div></c:when><c:otherwise>
<div class="table-wrap" tabindex="0" role="region" aria-label="matching transaction summaries table">
<table>
<thead><tr><th scope="col">Account ID</th><th scope="col">Transaction type</th><th scope="col">Total transactions</th><th scope="col">Total amount</th></tr>
</thead>
<tbody>
<c:forEach var="t" items="${requestScope.transactions}"><tr><td><c:out value="${t.accountId}"/></td><td><span class="status ${t.txnType eq 'Active' or t.txnType eq 'Success' or t.txnType eq 'Credit' ? 'good' : (t.txnType eq 'Frozen' or t.txnType eq 'Pending' ? 'warn' : (t.txnType eq 'Closed' or t.txnType eq 'Debit' or t.txnType eq 'Transfer' ? 'muted' : 'neutral'))}"><c:out value="${t.txnType}" default="—"/></span></td><td><c:out value="${t.transactionCount}"/></td><td>₹ <fmt:formatNumber value="${t.amount}" minFractionDigits="2" maxFractionDigits="2"/></td></tr>
</c:forEach>
</tbody>
</table></div></c:otherwise></c:choose>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
