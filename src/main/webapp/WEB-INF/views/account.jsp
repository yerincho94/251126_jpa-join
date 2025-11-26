<%@ page import="java.util.List" %>
<%@ page import="kr.java.join.model.entity.UserAccount" %>
<%@ page import="kr.java.join.model.entity.UserProfile" %>
<%@ page import="kr.java.join.model.entity.Post" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>계정페이지</title>
</head>
<body>
    <%-- insert recommend form   --%>
    <form method="post" action="recommend">
        <input name="accountId" placeholder="유저ID"><br>
        <input name="postId" placeholder="게시글ID"><br>
        <button>추천</button>
    </form>

    <%-- post --%>
    <%
        List<Post> posts = (List<Post>) request.getAttribute("posts");
        for (Post p : posts) {
            UserAccount ua = p.getUserAccount();
            UserProfile up = ua.getProfile();
    %>
    <div>
        <hr>
        <p> 작성자 : <%= ua.getUsername() %> </p>
        <p> 작성자별명 : <%= up.getNickname() %> </p>
        <p> 내용 : <%= p.getContent() %></p>
    </div>
    <% } %>

    <%-- insert post form   --%>
    <form method="post" action="post">
        <input name="accountId" placeholder="유저ID"><br>
        <input name="content" placeholder="내용"><br>
        <button>작성</button>
    </form>

    <%-- findAll --%>
    <%
        List< UserAccount> accounts = (List<UserAccount>) request.getAttribute("accounts");
        for (UserAccount ua : accounts) {
            UserProfile up = ua.getProfile();
            UserAccount ua2 = up.getUserAccount(); // 1:1 연관관계 양방향
            UserProfile up2 = ua2.getProfile(); // 1:1 연관관계 양방향
    %>
        <div>
            <p>유저네임 : <%= ua.getUsername() %></p>
            <p>유저닉네임 : <%= up.getNickname() %></p>
        </div>
    <% } %>

    <%-- insert form --%>
    <form method="post">
        <input name="username" placeholder="유저이름"> <br>
        <input name="nickname" placeholder="유저별명"> <br>
        <button>등록</button>
    </form>
</body>
</html>
