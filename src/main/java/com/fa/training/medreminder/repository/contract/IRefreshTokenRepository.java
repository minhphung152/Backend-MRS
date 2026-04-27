package com.fa.training.medreminder.repository.contract;

import com.fa.training.medreminder.entity.RefreshToken;
import com.fa.training.medreminder.repository.IGenericRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface IRefreshTokenRepository extends IGenericRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    void deleteByToken(String token);

    @Modifying
    @Transactional
    @Query("DELETE FROM RefreshToken r WHERE r.account.id = :accountId")
    void deleteByAccountId(Long accountId);
}
