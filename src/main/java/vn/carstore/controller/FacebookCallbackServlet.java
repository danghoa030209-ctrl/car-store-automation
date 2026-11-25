package vn.carstore.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.carstore.config.FacebookConfig;
import vn.carstore.dao.CustomerAccountDao;
import vn.carstore.model.CustomerSession;

import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.sql.SQLException;
import java.util.regex.*;

@WebServlet("/auth/facebook/callback")
public class FacebookCallbackServlet extends HttpServlet {
    private final CustomerAccountDao accounts = new CustomerAccountDao();
    private final HttpClient http = HttpClient.newHttpClient();

    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String expected = (String) req.getSession().getAttribute("facebookOAuthState");
        req.getSession().removeAttribute("facebookOAuthState");
        if (expected == null || !expected.equals(req.getParameter("state")) || req.getParameter("code") == null) {
            resp.sendRedirect(req.getContextPath()+"/login?facebook=cancelled"); return;
        }
        try {
            String tokenUrl = "https://graph.facebook.com/v22.0/oauth/access_token?client_id="+FacebookLoginServlet.enc(FacebookConfig.appId())
                    +"&redirect_uri="+FacebookLoginServlet.enc(FacebookConfig.redirectUri())
                    +"&client_secret="+FacebookLoginServlet.enc(FacebookConfig.appSecret())
                    +"&code="+FacebookLoginServlet.enc(req.getParameter("code"));
            String tokenJson = get(tokenUrl); String token = field(tokenJson, "access_token");
            String profileJson = get("https://graph.facebook.com/v22.0/me?fields=id,name&access_token="+FacebookLoginServlet.enc(token));
            CustomerSession user = accounts.loginWithFacebook(field(profileJson,"id"), null, field(profileJson,"name"));
            HttpSession old=req.getSession(false); if(old!=null)old.invalidate(); HttpSession session=req.getSession(true);
            session.setAttribute("customerUser",user); session.setMaxInactiveInterval(30*60);
            resp.sendRedirect(req.getContextPath()+"/home");
        } catch (SQLException | InterruptedException | IllegalStateException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            throw new ServletException("Không thể đăng nhập Facebook: "+e.getMessage(),e);
        }
    }
    private String get(String url) throws IOException, InterruptedException {
        HttpResponse<String> response=http.send(HttpRequest.newBuilder(URI.create(url)).GET().build(),HttpResponse.BodyHandlers.ofString());
        if(response.statusCode()!=200)throw new IllegalStateException("Facebook trả về lỗi "+response.statusCode()); return response.body();
    }
    private String field(String json,String name){Matcher m=Pattern.compile("\\\""+Pattern.quote(name)+"\\\"\\s*:\\s*\\\"((?:\\\\.|[^\\\"])*)\\\"").matcher(json);if(!m.find())throw new IllegalStateException("Thiếu trường "+name);return m.group(1).replace("\\u0026","&").replace("\\/","/").replace("\\\"","\"");}
}
