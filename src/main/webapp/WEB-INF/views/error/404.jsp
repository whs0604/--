<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="未找到"/>
<%@ include file="../common/header.jsp" %>
<div class="container text-center py-5"><div class="display-1">404</div><h2>没有找到这个页面</h2><a class="btn btn-primary" href="${pageContext.request.contextPath}/">返回首页</a></div>
<%@ include file="../common/footer.jsp" %>
