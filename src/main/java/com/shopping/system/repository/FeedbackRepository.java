// Owner: HeenuReet | Feedback | JpaRepository for feedback retrieval by user, product, or date
package com.shopping.system.repository;

import com.shopping.system.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    @Query("SELECT f FROM Feedback f JOIN FETCH f.user LEFT JOIN FETCH f.product WHERE f.user.id = :userId ORDER BY f.feedbackDate DESC")
    List<Feedback> findByUserId(@Param("userId") Long userId);

    List<Feedback> findByProductId(Long productId);

    @Query("SELECT f FROM Feedback f JOIN FETCH f.user LEFT JOIN FETCH f.product ORDER BY f.feedbackDate DESC")
    List<Feedback> findAllWithAssociations();
}
