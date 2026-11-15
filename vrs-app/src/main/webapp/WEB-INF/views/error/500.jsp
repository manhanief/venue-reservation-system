<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%@ page isErrorPage="true" %>
<c:set var="errCode" value="500" />
<c:set var="errIcon" value="bi-exclamation-octagon" />
<c:set var="errTitle" value="Something went wrong" />
<c:set var="errText" value="The system could not finish your request. Nothing was changed. Please try again in a moment." />
<%@ include file="/WEB-INF/jspf/error_layout.jspf" %>
