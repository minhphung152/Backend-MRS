package com.fa.training.medreminder.dal.contract;

import com.fa.training.medreminder.entity.RefreshToken;

import java.util.Optional;

public interface IRefreshTokenDal {

    RefreshToken save(RefreshToken refreshToken);

    Optional<RefreshToken> findByToken(String token);

    void deleteByToken(String token);

    void deleteByAccountId(Long accountId);
}
