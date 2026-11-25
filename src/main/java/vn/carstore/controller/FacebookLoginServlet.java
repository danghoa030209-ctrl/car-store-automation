package vn.carstore.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.carstore.config.FacebookConfig;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

@WebServlet("/auth/facebook")
public class FacebookLoginServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!FacebookConfig.configured()) {
            resp.sendRedirect(req.getContextPath()+"/login?facebook=not-configured"); return;
        }
        byte[] bytes = new byte[24]; new SecureRandom().nextBytes(bytes);
        String state = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        req.getSession().setAttribute("facebookOAuthState", state);
        String url = "https://www.facebook.com/v22.0/dialog/oauth?client_id=" + enc(FacebookConfig.appId())
                + "&redirect_uri=" + enc(FacebookConfig.redirectUri()) + "&state=" + enc(state)
                + "&scope=public_profile&response_type=code";
        resp.sendRedirect(url);
    }
    static String enc(String value) { return URLEncoder.encode(value, StandardCharsets.UTF_8); }
}
