<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.fds eq null}"><c:redirect url="/viewFDs"/></c:if>
<c:set var="pageTitle" value="Fixed deposits"/><c:set var="pageSubtitle" value="Review active and historical deposits and their estimated maturity values."/><c:set var="pageRole" value="Customer"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="totalInvested" value="0"/><c:set var="activeCount" value="0"/>
<c:forEach var="fd" items="${requestScope.fds}"><c:if test="${fd.status eq 'Active'}"><c:set var="totalInvested" value="${totalInvested + fd.depositAmt}"/><c:set var="activeCount" value="${activeCount + 1}"/></c:if>
</c:forEach>
<div class="stats"><div class="stat"><span>Active principal</span><strong>₹ <fmt:formatNumber value="${totalInvested}" minFractionDigits="2" maxFractionDigits="2"/></strong></div><div class="stat"><span>Active deposits</span><strong>${activeCount}</strong></div><div class="stat"><span>All records</span><strong>${fn:length(requestScope.fds)}</strong></div></div>
<section class="panel ">
<div class="section-head"><h2>Deposit history</h2><a class="btn primary" href="${pageContext.request.contextPath}/viewAccounts">Create from an account</a></div><c:choose><c:when test="${empty requestScope.fds}"><div class="empty"><strong>No fixed deposits yet</strong><p>Records will appear here when available.</p></div></c:when><c:otherwise>
<div class="table-wrap" tabindex="0" role="region" aria-label="fixed deposits yet table">
<table>
<thead><tr><th scope="col">FD ID</th><th scope="col">Account</th><th scope="col">Principal</th><th scope="col">Rate p.a.</th><th scope="col">Start date</th><th scope="col">Maturity</th><th scope="col">Est. maturity value</th><th scope="col">Status</th><th scope="col">Action</th></tr>
</thead>
<tbody>
<c:forEach var="fd" items="${requestScope.fds}"><tr><td><c:out value="${fd.fdId}"/></td><td><c:out value="${fd.accountId}"/></td><td>₹ <fmt:formatNumber value="${fd.depositAmt}" minFractionDigits="2" maxFractionDigits="2"/></td><td><c:out value="${fd.interestRate}"/>%</td><td><c:out value="${fd.startDate}"/></td><td><c:out value="${fd.maturityDate}"/></td><td>₹ <fmt:formatNumber value="${fd.maturityAmt}" minFractionDigits="2" maxFractionDigits="2"/></td><td><span class="status ${fd.status eq 'Active' or fd.status eq 'Success' or fd.status eq 'Credit' ? 'good' : (fd.status eq 'Frozen' or fd.status eq 'Pending' ? 'warn' : (fd.status eq 'Closed' or fd.status eq 'Debit' or fd.status eq 'Transfer' ? 'muted' : 'neutral'))}"><c:out value="${fd.status}" default="—"/></span></td><td><c:choose><c:when test="${fd.status eq 'Active'}">
<form method="post" action="${pageContext.request.contextPath}/breakFD" class="inline-form" data-confirm="Break this fixed deposit? The current demo credits principal only."><input type="hidden" name="fdId" value="${fd.fdId}"><button type="submit" class="btn danger small">Break FD</button>
</form></c:when><c:otherwise>—</c:otherwise></c:choose></td></tr>
</c:forEach>
</tbody>
</table></div></c:otherwise></c:choose><p class="hint">Breaking a deposit returns its principal under the current backend policy.</p>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
