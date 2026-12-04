package com.plateforme.backend.security;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.plateforme.backend.exception.ApiException;
import com.plateforme.backend.model.Role;
import com.plateforme.backend.model.User;

import tools.jackson.databind.json.JsonMapper;

/**
 * Cree et verifie les tokens JWT "a la main", sans librairie externe.
 *
 * Un JWT = 3 morceaux en Base64URL separes par des points :
 *   en-tete   {"alg":"HS256","typ":"JWT"}
 *   contenu   {"sub":"<id user>","role":"STUDENT","iat":1700000000,"exp":1700086400}
 *   signature HMAC-SHA256(en-tete + "." + contenu, cle secrete)
 *
 * Seul le serveur connait la cle secrete : si quelqu'un modifie le contenu
 * (ex. remplace STUDENT par ADMIN), la signature ne correspond plus et on refuse.
 */
@Service
public class JwtService {

	private static final String ALGORITHM = "HmacSHA256";
	private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
	private static final Base64.Decoder DECODER = Base64.getUrlDecoder();
	/** L'en-tete est toujours le meme, on le calcule une seule fois. */
	private static final String HEADER = ENCODER.encodeToString(
			"{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));

	private final byte[] secret;
	private final long expirationSeconds;
	/** Outil JSON de Jackson (deja inclus avec Spring Web), pour ecrire et lire le contenu. */
	private final JsonMapper jsonMapper = JsonMapper.builder().build();

	public JwtService(@Value("${app.jwt.secret}") String secret,
			@Value("${app.jwt.expiration-seconds:86400}") long expirationSeconds) {
		if (secret.length() < 32) {
			// HS256 demande une cle d'au moins 256 bits (32 caracteres)
			throw new IllegalStateException("app.jwt.secret doit contenir au moins 32 caractères.");
		}
		this.secret = secret.getBytes(StandardCharsets.UTF_8);
		this.expirationSeconds = expirationSeconds;
	}

	/** Appele au login : fabrique le token de cet utilisateur. */
	public String createToken(User user) {
		long now = Instant.now().getEpochSecond();
		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("sub", user.getId()); // "subject" : a qui appartient le token
		payload.put("role", user.getRole().name());
		payload.put("iat", now); // "issued at" : date de creation
		payload.put("exp", now + expirationSeconds); // date d'expiration

		String content = ENCODER.encodeToString(jsonMapper.writeValueAsBytes(payload));
		String unsigned = HEADER + "." + content;
		return unsigned + "." + sign(unsigned);
	}

	/**
	 * Appele a chaque requete protegee : verifie le token et renvoie l'utilisateur connecte.
	 * Lance une ApiException 401 si le token est faux, modifie ou expire.
	 */
	public AuthUser verify(String token) {
		String[] parts = token.split("\\.");
		if (parts.length != 3 || !parts[0].equals(HEADER)) {
			throw invalidToken();
		}

		// 1. La signature : on la recalcule et on compare (comparaison a temps constant).
		String expected = sign(parts[0] + "." + parts[1]);
		if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
				parts[2].getBytes(StandardCharsets.UTF_8))) {
			throw invalidToken();
		}

		// 2. Le contenu : on relit le JSON.
		String userId;
		Role role;
		long expiresAt;
		try {
			Map<?, ?> payload = jsonMapper.readValue(DECODER.decode(parts[1]), Map.class);
			userId = (String) payload.get("sub");
			role = Role.valueOf((String) payload.get("role"));
			expiresAt = ((Number) payload.get("exp")).longValue();
		} catch (RuntimeException e) {
			throw invalidToken(); // JSON illisible, champ manquant, role inconnu...
		}

		// 3. La date d'expiration.
		if (Instant.now().getEpochSecond() >= expiresAt) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "TOKEN_EXPIRED",
					"Votre session a expiré, reconnectez-vous.");
		}
		return new AuthUser(userId, role);
	}

	private String sign(String data) {
		try {
			Mac mac = Mac.getInstance(ALGORITHM);
			mac.init(new SecretKeySpec(secret, ALGORITHM));
			return ENCODER.encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException | InvalidKeyException e) {
			throw new IllegalStateException("Impossible de signer le token", e);
		}
	}

	private ApiException invalidToken() {
		return new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_TOKEN", "Token invalide.");
	}
}
