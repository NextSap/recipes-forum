package filter;

import be.lesdalton.api.dao.UserDao;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import jakarta.ws.rs.core.HttpHeaders;

@ApplicationScoped
public class AuthContextResolver {

    @Inject
    private UserDao userDao;

    public String resolveRequesterEmail(HttpHeaders headers) throws BackendException {
        String token = extractToken(headers);
        if (token == null) {
            throw new BackendException(ErrorCode.UNAUTHORIZED, "Authentification requise");
        }

        return userDao.findEmailByToken(token)
                .orElseThrow(() -> new BackendException(ErrorCode.UNAUTHORIZED, "Token invalide ou expiré"));
    }

    private String extractToken(HttpHeaders headers) {
        if (headers == null) {
            return null;
        }

        String customToken = headers.getHeaderString("X-Auth-Token");
        if (isUsableToken(customToken)) {
            return customToken.trim();
        }

        return null;
    }

    private boolean isUsableToken(String token) {
        if (token == null) {
            return false;
        }
        String trimmed = token.trim();
        return !trimmed.isEmpty()
                && !"null".equalsIgnoreCase(trimmed)
                && !"undefined".equalsIgnoreCase(trimmed);
    }
}