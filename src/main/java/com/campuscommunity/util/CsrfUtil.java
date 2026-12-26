
package com.campuscommunity.util;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

public final class CsrfUtil {

    public static final String CSRF_TOKEN = "csrfToken";

    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfUtil() {
    }

    // Generate or retrieve the session's CSRF token.
    public static String getToken(HttpServletRequest request) {

        HttpSession session = request.getSession(true);

        synchronized (session) {

            String token = (String) session.getAttribute(CSRF_TOKEN);

            if (token == null) {

                byte[] randomBytes = new byte[32];

                RANDOM.nextBytes(randomBytes);

                token = Base64.getUrlEncoder()
                        .withoutPadding()
                        .encodeToString(randomBytes);

                session.setAttribute(CSRF_TOKEN, token);
            }

            return token;
        }
    }

    // Validate the token submitted with a request.
    public static boolean isValid(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return false;
        }

        String expectedToken =
                (String) session.getAttribute(CSRF_TOKEN);

        String submittedToken =
                request.getParameter(CSRF_TOKEN);

        if (expectedToken == null || submittedToken == null) {
            return false;
        }

        return MessageDigest.isEqual(
                expectedToken.getBytes(StandardCharsets.UTF_8),
                submittedToken.getBytes(StandardCharsets.UTF_8));
    }
}
