<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.accountId eq null}"><c:redirect url="/viewAccounts"/></c:if>
<c:set var="pageTitle" value="Create fixed deposit"/><c:set var="pageSubtitle" value="Choose an amount and future maturity date."/><c:set var="pageRole" value="Customer"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="split">
<section class="panel "><p class="hint">Account ID: <strong><c:out value="${requestScope.accountId}"/></strong></p>
<form method="post" action="${pageContext.request.contextPath}/createFD" data-confirm="Create this fixed deposit and deduct the principal from your account?"><input type="hidden" name="accountId" value="<c:out value="${requestScope.accountId}"/>">
<div class="field"><label for="amount">Amount (₹)</label><input id="amount" name="amount" type="number" value="<c:out value="${param.amount}"/>" required min="1000" max="9999999999.99" step="0.01" inputmode="decimal"><small>Minimum fixed deposit: ₹1,000.</small></div>
<div class="field"><label for="maturity">Maturity date</label><input id="maturity" name="maturity" type="date" value="<c:out value="${param.maturity}"/>" required min="<%= java.time.LocalDate.now().plusDays(1) %>"></div><div class="estimate" id="fd-estimate" data-start="<%= java.time.LocalDate.now() %>" aria-live="polite">Enter amount and maturity date to see the estimate.</div>
<div class="actions"><button type="submit" class="btn primary">Create fixed deposit</button><a class="btn secondary" href="${pageContext.request.contextPath}/viewAccounts">Cancel</a></div>
</form>
</section>
<section class="panel "><h2>Interest rates</h2><p class="hint">Annual simple-interest estimates; tenure uses whole 30-day months, as in the backend.</p>
<table>
<thead><tr><th>Tenure</th><th>Rate p.a.</th></tr>
</thead>
<tbody><tr><td>Up to 6 months</td><td>5.0%</td></tr><tr><td>Up to 12 months</td><td>6.0%</td></tr><tr><td>Up to 24 months</td><td>7.0%</td></tr><tr><td>Up to 36 months</td><td>7.5%</td></tr><tr><td>Above 36 months</td><td>8.0%</td></tr>
</tbody>
</table><p class="hint">The current demonstration returns principal only when a deposit is broken. Interest is displayed as an estimate, not a guaranteed payout.</p>
</section></div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
