<%@ include file="/WEB-INF/jspf/tags.jspf" %>
<c:if test="${requestScope.accounts eq null}"><c:redirect url="/transfer"/></c:if>
<c:set var="pageTitle" value="Transfer money"/><c:set var="pageSubtitle" value="Send money between eligible internal accounts."/><c:set var="pageRole" value="Customer"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="false"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel form-panel">
<form method="post" action="${pageContext.request.contextPath}/transfer" data-confirm="Confirm this transfer? Check the account IDs and amount.">
<div class="field"><label for="fromAccount">From account</label><select id="fromAccount" name="fromAccount" required><option value="">Choose an account</option>
<c:forEach var="a" items="${requestScope.accounts}"><c:if test="${a.status eq 'Active'}"><option value="${a.accountId}"<c:if test="${requestScope.fromAccount eq fn:trim(a.accountId)}"> selected</c:if>>#<c:out value="${a.accountId}"/> · ₹ <fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></option></c:if>
</c:forEach></select></div>
<div class="field"><label for="recipientPicker">Quick select recipient</label><select id="recipientPicker" name="recipientPicker" data-recipient-picker><option value="">Choose a saved recipient or your own account</option><optgroup label="My active accounts">
<c:forEach var="a" items="${requestScope.accounts}"><c:if test="${a.status eq 'Active'}"><option value="${a.accountId}">My account #<c:out value="${a.accountId}"/></option></c:if>
</c:forEach></optgroup><optgroup label="Beneficiaries">
<c:forEach var="b" items="${requestScope.beneficiaries}"><option value="<c:out value="${b.beneficiaryAccNum}"/>"><c:out value="${b.beneficiaryName}"/> · #<c:out value="${b.beneficiaryAccNum}"/></option>
</c:forEach></optgroup></select></div>
<div class="field"><label for="toAccount">Destination account ID</label><input id="toAccount" name="toAccount" type="text" value="<c:out value="${requestScope.toAccount}"/>" required inputmode="numeric" maxlength="10" pattern="[0-9]{1,10}"><small>Enter your own account ID or a registered beneficiary. The sender and destination must differ.</small></div>
<div class="field"><label for="amount">Amount (₹)</label><input id="amount" name="amount" type="number" value="<c:out value="${requestScope.amount}"/>" required min="0.01" max="9999999999.99" step="0.01" inputmode="decimal"><small>Enter a plain decimal amount with up to two decimal places.</small></div>
<div class="actions"><button type="submit" class="btn primary">Transfer money</button><a class="btn secondary" href="${pageContext.request.contextPath}/viewAccounts">Cancel</a></div>
</form>
</section><p class="hint">Need a new recipient? <a class="btn small" href="${pageContext.request.contextPath}/viewBeneficiaries">Manage beneficiaries</a></p>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
