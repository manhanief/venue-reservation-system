<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%@ page isErrorPage="true" %>
<c:set var="errCode" value="404" />
<c:set var="errIcon" value="bi-signpost-split" />
<c:set var="errTitle" value="We cannot find that page" />
<c:set var="errText" value="The link may be old or mistyped. Use the button below to get back on track." />
<%@ include file="/WEB-INF/jspf/error_layout.jspf" %>
