<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.transactions eq null}"><c:redirect url="/viewAllTransactions"/></c:if>
<c:set var="pageTitle" value="Transaction history"/><c:set var="pageSubtitle" value="Review recorded debits, credits and transfers."/><c:set var="pageRole" value="Manager"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="credits" value="0"/><c:set var="debits" value="0"/>
<c:forEach var="t" items="${requestScope.transactions}"><c:choose><c:when test="${t.txnType eq 'Credit'}"><c:set var="credits" value="${credits + t.amount}"/></c:when><c:when test="${t.txnType eq 'Debit' or t.txnType eq 'Transfer'}"><c:set var="debits" value="${debits + t.amount}"/></c:when></c:choose>
</c:forEach>
<div class="stats"><div class="stat"><span>Matching records</span><strong>${fn:length(requestScope.transactions)}</strong></div><div class="stat"><span>Credits (recorded)</span><strong>₹ <fmt:formatNumber value="${credits}" minFractionDigits="2" maxFractionDigits="2"/></strong></div><div class="stat"><span>Debits / transfers (recorded)</span><strong>₹ <fmt:formatNumber value="${debits}" minFractionDigits="2" maxFractionDigits="2"/></strong></div></div>
<section class="panel ">
<form method="get" action="${pageContext.request.contextPath}/viewAllTransactions" class="search-form">
<div class="field"><label for="status">Account status</label><select id="status" name="status" required><option value="open"<c:if test="${param.status ne 'closed'}"> selected</c:if>>Open accounts</option><option value="closed"<c:if test="${param.status eq 'closed'}"> selected</c:if>>Closed accounts</option></select></div>
<div class="field"><label for="accountId">Account ID</label><input id="accountId" name="accountId" type="text" value="<c:out value="${param.accountId}"/>" inputmode="numeric" maxlength="10" pattern="[0-9]{1,10}" placeholder="Enter ID"></div>
<div class="actions"><button type="submit" class="btn primary">Search</button><a class="btn secondary" href="${pageContext.request.contextPath}/viewAllTransactions?action=showAll&amp;status=${param.status eq 'closed' ? 'closed' : 'open'}">Show all</a></div>
</form><c:choose><c:when test="${empty requestScope.transactions}"><div class="empty"><strong>No matching transactions</strong><p>Records will appear here when available.</p></div></c:when><c:otherwise>
<div class="table-wrap" tabindex="0" role="region" aria-label="matching transactions table">
<table>
<thead><tr><th scope="col">Transaction ID</th><th scope="col">Account ID</th><th scope="col">Type</th><th scope="col">Amount</th><th scope="col">Date / time</th><th scope="col">Status</th><th scope="col">Related account</th></tr>
</thead>
<tbody>
<c:forEach var="t" items="${requestScope.transactions}"><tr><td><c:out value="${t.txnId}"/></td><td><c:out value="${t.accountId}"/></td><td><span class="status ${t.txnType eq 'Active' or t.txnType eq 'Success' or t.txnType eq 'Credit' ? 'good' : (t.txnType eq 'Frozen' or t.txnType eq 'Pending' ? 'warn' : (t.txnType eq 'Closed' or t.txnType eq 'Debit' or t.txnType eq 'Transfer' ? 'muted' : 'neutral'))}"><c:out value="${t.txnType}" default="—"/></span></td><td>₹ <fmt:formatNumber value="${t.amount}" minFractionDigits="2" maxFractionDigits="2"/></td><td><c:out value="${t.txnDate}"/></td><td><span class="status ${t.status eq 'Active' or t.status eq 'Success' or t.status eq 'Credit' ? 'good' : (t.status eq 'Frozen' or t.status eq 'Pending' ? 'warn' : (t.status eq 'Closed' or t.status eq 'Debit' or t.status eq 'Transfer' ? 'muted' : 'neutral'))}"><c:out value="${t.status}" default="—"/></span></td><td><c:out value="${t.destinationAcc}" default="—"/></td></tr>
</c:forEach>
</tbody>
</table></div></c:otherwise></c:choose><p class="hint">Totals reflect the displayed transaction records, not necessarily settled cash flows.</p>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
