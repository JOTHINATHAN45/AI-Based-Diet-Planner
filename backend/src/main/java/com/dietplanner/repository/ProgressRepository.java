package com.dietplanner.repository;

import com.dietplanner.model.Progress;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgressRepository extends MongoRepository<Progress, String> {
    List<Progress> findByUserIdOrderByDateAsc(String userId);
    Optional<Progress> findByUserIdAndDate(String userId, String date);
}
