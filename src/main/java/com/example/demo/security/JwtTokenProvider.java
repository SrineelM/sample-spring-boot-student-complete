package com.example.demo.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

/**
 * ============================================================================
 * JWT TOKEN PROVIDER - Stateless Authentication
 * ============================================================================
 *
 * JWT (JSON Web Token) is a stateless token format for authentication.
 * Instead of storing session in server, credentials are encoded in token.
 * Client includes token in Authorization header for each request.
 *
 * JWT Structure: header.payload.signature
 * - header: Token type (JWT) and hashing algorithm (HS256)
 * - payload: Claims (data) like userId, username, roles, expiration
 * - signature: HMAC-SHA256(base64(header) + "." + base64(payload), secret)
 *
 * Flow:
 * 1. User logs in with username/password
 * 2. Server verifies credentials; if valid, generates JWT
 * 3. Client stores JWT (localStorage, sessionStorage, or httpOnly cookie)
 * 4. Client sends JWT in Authorization header: "Bearer <token>"
 * 5. Server verifies signature; if valid, trusts claims (no DB lookup)
 * 6. On expiration, client requests new token (refresh token flow)
 *
 * ============================================================================
 * JWT vs SESSION-BASED AUTHENTICATION
 * ============================================================================
 *
 * JWT:
 * + Stateless: No server-side session storage needed
 * + Scalable: Works with multiple servers (no session affinity)
 * + Mobile-friendly: Tokens work with mobile apps
 * + CORS-friendly: Tokens in header, no cookie domain issues
 * - More data per request (token larger than session ID)
 * - Token revocation difficult (no server state to revoke)
 * - Key rotation complex (old tokens still valid until expiry)
 *
 * Session:
 * + Small data per request (just session ID)
 * + Easy to revoke (delete from server)
 * + Traditional, well-understood
 * - Stateful: Server must store sessions
 * - Doesn't scale across servers (session affinity/replication needed)
 * - CORS issues with cookies
 *
 * CHOOSE:
 * - JWT: Microservices, mobile apps, stateless APIs, multi-server deployment
 * - Session: Monolithic, traditional web apps, server consolidation acceptable
 * - Hybrid: JWT for API + Session for web (common in modern apps)
 *
 * ============================================================================
 * SECURITY CONSIDERATIONS
 * ============================================================================
 *
 * Secret Management:
 * - Never commit secret to source control
 * - Use environment variables or vault (HashiCorp Vault, AWS Secrets Manager)
 * - Rotate secrets periodically
 * - For prod, use strong secret (256+ bits); weak secret = brute-forceable
 *
 * Token Expiration:
 * - Access tokens: Short-lived (15 minutes) to limit damage of leaked token
 * - Refresh tokens: Long-lived (7 days) to avoid re-authentication
 * - After expiration, user must log in again or use refresh token
 *
 * Token Revocation:
 * - JWT can't be revoked before expiration (stateless nature)
 * - Workaround: Token blacklist in Redis (defeats stateless advantage)
 * - Alternative: Short expiration + refresh token rotation
 *
 * HTTPS Required:
 * - ALWAYS use HTTPS in production
 * - Without HTTPS, token exposed to man-in-the-middle attacks
 *
 * Signature Verification:
 * - Always verify signature (prevents token tampering)
 * - Verify expiration (prevents use of old tokens)
 *
 * ============================================================================
 * INTERVIEW QUESTIONS & ANSWERS
 * ============================================================================
 *
 * Q1: Can you modify JWT token payload?
 * A: You CAN modify (it's just base64-encoded), but signature becomes invalid.
 *    Server MUST verify signature to detect tampering.
 *    Unverified token = useless; attacker must also know secret to re-sign.
 *
 * Q2: What if JWT secret is compromised?
 * A: Attacker can forge any token (sign with stolen secret).
 *    All tokens signed with that secret become untrustworthy.
 *    Rotate secret immediately; invalidate old tokens (hard without blacklist).
 *
 * Q3: How to prevent token reuse attacks?
 * A: Refresh token rotation: After refreshing, old refresh token becomes invalid.
 *    Use nonce in token; reject if nonce seen before.
 *    Or: Short expiration + frequent refresh (every request).
 *
 * Q4: What happens if token expires?
 * A: Server rejects it with 401 Unauthorized.
 *    Client can use refresh token to get new token (if refresh token valid).
 *    Or redirect user to login.
 *
 * Q5: Where to store JWT on client?
 * A: Options:
 *    - localStorage: Vulnerable to XSS (JavaScript can steal)
 *    - sessionStorage: Persists only during session; less XSS risk
 *    - httpOnly cookie: Not accessible to JavaScript; immune to XSS (but CSRF concern)
 *    Best: httpOnly, secure, sameSite=Strict cookie + CSRF token
 *
 * Q6: How does JWT handle permissions (roles)?
 * A: Include roles array in JWT payload.
 *    Example: {"sub":"alice","roles":["ROLE_USER","ROLE_ADMIN"],"exp":1234567890}
 *    Server reads roles from token (no DB lookup needed).
 *    Note: If permissions change, user doesn't see until token refresh.
 *
 * ============================================================================
 * PERFORMANCE IMPACT
 * ============================================================================
 *
 * Signature generation: Negligible (<1ms for HS256)
 * Signature verification: Negligible
 * Token size: Usually 200-500 bytes (vs 20 bytes for session ID)
 * Network overhead: Minimal; sent in header anyway
 *
 * Optimization:
 * - Use HS256 (HMAC) instead of RS256 (RSA); faster
 * - Cache secret key (don't recreate for every token)
 * - Consider token caching for repeated requests (advanced)
 *
 * ============================================================================
 */
@Component
public class JwtTokenProvider {
    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);
    
    @Value("${jwt.secret:demo-demo-demo-demo-demo-demo-demo-demo}")
    private String jwtSecret;
    
    @Value("${jwt.expiration:3600000}")  // 1 hour
    private long jwtExpirationMs;

    /**
     * Get SecretKey for HMAC-SHA256 signature
     * Uses HS256 algorithm for speed and simplicity
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    /**
     * Generate JWT token with claims
     * 
     * @param username Subject (typically user ID or username)
     * @param claims Additional claims (roles, permissions, etc.)
     * @return Signed JWT token
     */
    public String generateToken(String username, Map<String, Object> claims) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setSubject(username)
                .addClaims(claims)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + jwtExpirationMs))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extract username from token
     * 
     * @param token JWT token
     * @return Username (subject) or null if token invalid
     */
    public String getUsernameFromToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
        } catch (JwtException | IllegalArgumentException e) {
            log.error("Cannot parse JWT token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Validate JWT token signature and expiration
     * 
     * @param token JWT token
     * @return true if valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT token is unsupported: {}", e.getMessage());
        } catch (JwtException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }

    /**
     * Extract all claims from token
     */
    public Claims getClaimsFromToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (JwtException e) {
            log.error("Cannot extract claims: {}", e.getMessage());
            return null;
        }
    }
}
