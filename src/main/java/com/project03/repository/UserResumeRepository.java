package com.project03.repository;

import com.project03.model.User;
import com.project03.model.UserResume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserResumeRepository extends JpaRepository<UserResume, Long> {

    Optional<UserResume> findByUser(User user);

    void deleteByUser(User user);
}
