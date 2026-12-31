package sh.andrews.smartpark.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sh.andrews.smartpark.model.AccessTokenModel;

@Repository
public interface AccessTokenRepository extends JpaRepository<AccessTokenModel, Integer> {
    Optional<AccessTokenModel> findByAccessToken(UUID accessToken);
}
