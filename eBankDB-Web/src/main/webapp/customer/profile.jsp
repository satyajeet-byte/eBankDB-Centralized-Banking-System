<%@ include file="/WEB-INF/jspf/tags.jspf" %>

<c:set var="pageTitle" value="Complete your profile"/><c:set var="pageSubtitle" value="Provide your details to activate your customer workspace."/><c:set var="pageRole" value="Customer"/><c:set var="authPage" value="false"/><c:set var="onboarding" value="true"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="panel form-panel">
<form method="post" action="${pageContext.request.contextPath}/saveCustomerProfile">
<div class="field"><label for="name">Full name</label><input id="name" name="name" type="text" value="<c:out value="${not empty param.name ? param.name : sessionScope.customer.name}"/>" required maxlength="100" autocomplete="name"></div>
<div class="field"><label for="email">Email address</label><input id="email" name="email" type="email" value="<c:out value="${not empty param.email ? param.email : sessionScope.customer.email}"/>" required maxlength="100" autocomplete="email"></div>
<div class="field"><label for="phone">Phone number</label><input id="phone" name="phone" type="tel" value="<c:out value="${not empty param.phone ? param.phone : sessionScope.customer.phone}"/>" required pattern="[0-9]{10}" maxlength="10" inputmode="numeric" autocomplete="tel"><small>Enter exactly 10 digits.</small></div>
<div class="field"><label for="address">Address</label><textarea id="address" name="address" required maxlength="200" autocomplete="street-address"><c:out value="${not empty param.address ? param.address : sessionScope.customer.address}"/></textarea></div>
<div class="field"><label for="dob">Date of birth</label><input id="dob" name="dob" type="date" value="<c:out value="${not empty param.dob ? param.dob : sessionScope.customer.dob}"/>" required max="<%= java.time.LocalDate.now().minusYears(18) %>"><small>Customers must be at least 18 years old.</small></div>
<div class="actions"><button type="submit" class="btn primary">Save profile</button></div>
</form>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
