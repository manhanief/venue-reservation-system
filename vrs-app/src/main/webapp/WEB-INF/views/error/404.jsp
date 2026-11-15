<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%@ page isErrorPage="true" %>
<c:set var="errCode" value="404" />
<c:set var="errIcon" value="bi-signpost-split" />
<c:set var="errTitle" value="Page not found" />
<c:set var="errText" value="The page you asked for does not exist or has moved." />
<%@ include file="/WEB-INF/jspf/error_layout.jspf" %>
