package com.foodrescue.auth;

import com.foodrescue.common.exception.BusinessException;
import com.foodrescue.donors.DonorProfile;
import com.foodrescue.donors.DonorRepository;
import com.foodrescue.routing.VolunteerProfile;
import com.foodrescue.routing.VolunteerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

@org.springframework.stereotype.Service
public class AuthService {

    private final UserRepository userRepo;
    private final DonorRepository donorRepo;
    private final VolunteerRepository volunteerRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepo,
                          DonorRepository donorRepo,
                          VolunteerRepository volunteerRepo,
                          PasswordEncoder encoder,
                          JwtService jwtService) {
        this.userRepo = userRepo;
        this.donorRepo = donorRepo;
        this.volunteerRepo = volunteerRepo;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public ResponseEntity<AuthDto.AuthResponse> register(RegisterRequest req) {
        if (req.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new BusinessException("Password exceeds the supported byte length.");
        if (req.role() == Role.ADMIN) {
            throw new AccessDeniedException("Administrator registration is restricted.");
        }
        if (userRepo.existsByEmail(req.email().strip().toLowerCase(java.util.Locale.ROOT))) {
            throw new BusinessException("Email is already registered.");
        }
        User user = new User();
        user.setFullName(req.fullName());
        user.setEmail(req.email().strip().toLowerCase(java.util.Locale.ROOT));
        user.setPasswordHash(encoder.encode(req.password()));
        user.setRole(req.role());
        user.setPhone(req.phone());
        user.setLatitude(req.latitude());
        user.setLongitude(req.longitude());
        User saved = userRepo.save(user);

        if (req.role() == Role.DONOR) {
            DonorProfile dp = new DonorProfile();
            dp.setUser(saved);
            dp.setBusinessName(req.organizationName() != null && !req.organizationName().isBlank() ? req.organizationName() : req.fullName());
            dp.setLatitude(req.latitude());
            dp.setLongitude(req.longitude());
            donorRepo.save(dp);
        } else if (req.role() == Role.VOLUNTEER) {
            VolunteerProfile vp = new VolunteerProfile();
            vp.setUser(saved);
            vp.setAvailable(true);
            vp.setRating(5.0);
            vp.setOrdersToday(0);
            vp.setLatitude(req.latitude());
            vp.setLongitude(req.longitude());
            volunteerRepo.save(vp);
        }

        String token = jwtService.generateToken(saved);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthDto.AuthResponse(token, saved.getId(), saved.getFullName(), saved.getRole()));
    }

    public ResponseEntity<AuthDto.AuthResponse> login(LoginRequest req) {
        User user = userRepo.findByEmail(req.email().strip().toLowerCase(java.util.Locale.ROOT))
                .orElseThrow(() -> new BusinessException("Invalid email or password."));
        if (!user.isActive()) {
            throw new BusinessException("Account is suspended. Contact Admin.");
        }
        if (!encoder.matches(req.password(), user.getPasswordHash())) {
            throw new BusinessException("Invalid email or password.");
        }
        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(new AuthDto.AuthResponse(token, user.getId(), user.getFullName(), user.getRole()));
    }
}
