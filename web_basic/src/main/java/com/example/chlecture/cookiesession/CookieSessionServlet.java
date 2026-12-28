package com.example.chlecture.cookiesession;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;

@WebServlet(urlPatterns = {"/05_cookie_session/cookie", "/05_cookie_session/session"})
public class CookieSessionServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8"); // 파라미터를 읽기 전에 호출해야 한글이 깨지지 않는다
        String path = req.getServletPath();
        if(path.endsWith("cookie")) {
            String name = req.getParameter("cookieName");
            String action = req.getParameter("action");

            // 쿠키 이름에는 공백·한글·;·, 등을 쓸 수 없다. 그대로 new Cookie()에 넘기면 예외(500)가 나므로 먼저 거른다
            if (name == null || !name.matches("[A-Za-z0-9_-]+")) {
                resp.sendRedirect(req.getContextPath() + "/05_cookie_session/05_cookie_demo.jsp?error=name");
                return;
            }

            if ("delete".equals(action)) {
                // 삭제: maxAge=0 으로 덮어쓰면 브라우저가 해당 쿠키를 삭제함
                Cookie c = new Cookie(name, "");
                c.setPath(req.getContextPath());
                c.setMaxAge(0);
                resp.addCookie(c);
            } else {
                // 생성
                String value = req.getParameter("cookieValue");
                if (value == null) value = "";
                String maxAgeParam = req.getParameter("maxAge");
                // 쿠키 값에는 공백·세미콜론 등을 넣을 수 없다 → URL 인코딩해서 저장하고, 읽을 때 디코딩한다
                Cookie c = new Cookie(name, URLEncoder.encode(value, "UTF-8"));
                c.setPath(req.getContextPath());
                if (maxAgeParam != null && !maxAgeParam.trim().isEmpty()) {
                    c.setMaxAge(Integer.parseInt(maxAgeParam));
                }
                resp.addCookie(c);
            }
            resp.sendRedirect(req.getContextPath() + "/05_cookie_session/05_cookie_demo.jsp");
        } else if(path.endsWith("session")) {
            String sval = req.getParameter("sval");
            HttpSession session = req.getSession();
            session.setAttribute("sval", sval);
            resp.sendRedirect(req.getContextPath() + "/05_cookie_session/05_session_demo.jsp");
        }
    }
}
