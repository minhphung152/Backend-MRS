package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.dal.contract.IAccountDal;
import com.fa.training.medreminder.dal.contract.IRefreshTokenDal;
import com.fa.training.medreminder.dto.auth.LoginRequest;
import com.fa.training.medreminder.dto.auth.LoginResponse;
import com.fa.training.medreminder.dto.auth.RefreshTokenRequest;
import com.fa.training.medreminder.dto.auth.RefreshTokenResponse;
import com.fa.training.medreminder.entity.Account;
import com.fa.training.medreminder.entity.RefreshToken;
import com.fa.training.medreminder.exception.ResourceNotFoundException;
import com.fa.training.medreminder.security.JwtService;
import com.fa.training.medreminder.service.contract.IAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private final IAccountDal accountDal;
    private final IRefreshTokenDal refreshTokenDal;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(// Xác thực username + password, so sánh password (BCrypt)
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        Account account = accountDal.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        refreshTokenDal.deleteByAccountId(account.getId());

        String accessToken = jwtService.generateToken(buildUserDetails(account));
        String refreshToken = createAndSaveRefreshToken(account);

        return LoginResponse.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtService.getJwtExpiration())
                .username(account.getUsername())
                .email(account.getEmail())
                .role(account.getRole().getName())
                .build();
    }

    @Override
    @Transactional
    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken storedToken = refreshTokenDal.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));

        if (storedToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenDal.deleteByToken(request.getRefreshToken());
            throw new BadCredentialsException("Refresh token has expired, please login again");
        }

        Account account = storedToken.getAccount();
        refreshTokenDal.deleteByToken(request.getRefreshToken());

        String newAccessToken = jwtService.generateToken(buildUserDetails(account));
        String newRefreshToken = createAndSaveRefreshToken(account);

        return RefreshTokenResponse.builder()
                .token(newAccessToken)
                .refreshToken(newRefreshToken)
                .expiresIn(jwtService.getJwtExpiration())
                .build();
    }

    @Override
    @Transactional
    public void logout(RefreshTokenRequest request) {
        refreshTokenDal.deleteByToken(request.getRefreshToken());
    }

    private String createAndSaveRefreshToken(Account account) {
        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .account(account)
                .expiryDate(LocalDateTime.now().plusSeconds(refreshTokenExpiration / 1000))
                .build();
        return refreshTokenDal.save(refreshToken).getToken();
    }

    private UserDetails buildUserDetails(Account account) {
        return new User(
                account.getUsername(),
                account.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + account.getRole().getName()))
        );
    }
}
