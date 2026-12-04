package com.plateforme.backend.service;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.plateforme.backend.dto.LoginRequest;
import com.plateforme.backend.dto.LoginResponse;
import com.plateforme.backend.dto.RegisterRequest;
import com.plateforme.backend.dto.UserResponse;
import com.plateforme.backend.exception.ApiException;
import com.plateforme.backend.model.AccountStatus;
import com.plateforme.backend.model.Prof;
import com.plateforme.backend.model.Role;
import com.plateforme.backend.model.Student;
import com.plateforme.backend.model.User;
import com.plateforme.backend.repository.UserRepository;
import com.plateforme.backend.security.JwtService;

/**
 * Logique d'inscription et de connexion.
 * Au login, on renvoie un token JWT (voir JwtService) en plus de l'utilisateur.
 *
 * Regles d'inscription :
 *  - USER (par defaut) et STUDENT : compte ACTIVE tout de suite ;
 *  - PROFESSOR : compte cree en PENDING, un admin doit accepter la demande ;
 *  - ADMIN : refuse (400).
 */
@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
	}

	public UserResponse register(RegisterRequest request) {
		Role role = request.role() == null ? Role.USER : request.role();
		if (role == Role.ADMIN) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
					"Le rôle ADMIN ne peut pas être choisi à l'inscription.");
		}

		String email = request.email().trim().toLowerCase();
		if (userRepository.existsByEmail(email)) {
			throw emailAlreadyUsed();
		}

		String hashedPassword = passwordEncoder.encode(request.password());
		User user = switch (role) {
			case STUDENT -> new Student(request.firstName(), request.lastName(), email, hashedPassword);
			case PROFESSOR -> {
				Prof prof = new Prof(request.firstName(), request.lastName(), email, hashedPassword);
				prof.setStatus(AccountStatus.PENDING); // en attente de la decision d'un admin
				yield prof;
			}
			default -> new User(request.firstName(), request.lastName(), email, hashedPassword);
		};

		try {
			return UserResponse.from(userRepository.save(user));
		} catch (DuplicateKeyException e) {
			throw emailAlreadyUsed();
		}
	}

	public LoginResponse login(LoginRequest request) {
		String email = request.email().trim().toLowerCase();
		User user = userRepository.findByEmail(email)
				.filter(found -> passwordEncoder.matches(request.password(), found.getPassword()))
				// meme message si l'email ou le mot de passe est faux : on ne revele pas quels emails existent
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS",
						"Email ou mot de passe incorrect."));

		// Le mot de passe est correct, mais le compte doit aussi etre actif.
		if (user.getStatus() == AccountStatus.PENDING) {
			throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_PENDING",
					"Votre demande d'inscription est en attente de validation par un administrateur.");
		}
		if (user.getStatus() == AccountStatus.REJECTED) {
			throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_REJECTED",
					"Votre demande d'inscription a été refusée par un administrateur.");
		}
		// Tout est bon : on fabrique le token et on le renvoie avec l'utilisateur.
		return new LoginResponse(jwtService.createToken(user), UserResponse.from(user));
	}

	private ApiException emailAlreadyUsed() {
		return new ApiException(HttpStatus.CONFLICT, "EMAIL_ALREADY_USED", "Cet email est déjà utilisé.");
	}
}
