package com.fa.training.medreminder.dal.implementation;

import com.fa.training.medreminder.dal.contract.IRefreshTokenDal;
import com.fa.training.medreminder.entity.RefreshToken;
import com.fa.training.medreminder.repository.contract.IRefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RefreshTokenDalImpl implements IRefreshTokenDal {

    private final IRefreshTokenRepository refreshTokenRepository;

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    @Override
    @Transactional
    public void deleteByToken(String token) {
        refreshTokenRepository.deleteByToken(token);
    }

    @Override
    @Transactional
    public void deleteByAccountId(Long accountId) {
        refreshTokenRepository.deleteByAccountId(accountId);
    }
}
