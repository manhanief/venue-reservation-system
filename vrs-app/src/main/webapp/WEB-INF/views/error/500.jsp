<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%@ page isErrorPage="true" %>
<c:set var="errCode" value="500" />
<c:set var="errIcon" value="bi-exclamation-octagon" />
<c:set var="errTitle" value="Sorry, something went wrong" />
<c:set var="errText" value="We could not finish that. Nothing was changed, so please try again in a moment." />
<%@ include file="/WEB-INF/jspf/error_layout.jspf" %>
