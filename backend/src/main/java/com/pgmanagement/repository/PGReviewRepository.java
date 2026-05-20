package com.pgmanagement.repository;

import com.pgmanagement.entity.PG;
import com.pgmanagement.entity.PGReview;
import com.pgmanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PGReviewRepository extends JpaRepository<PGReview, Long> {

    List<PGReview> findByPgOrderByCreatedAtDesc(PG pg);

    Optional<PGReview> findByPgAndTenant(PG pg, User tenant);

    long countByPg(PG pg);

    List<PGReview> findByTenantOrderByCreatedAtDesc(User tenant);
}
