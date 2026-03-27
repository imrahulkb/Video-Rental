package com.rentvideo.repository;

import com.rentvideo.entity.Rental;
import com.rentvideo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {
    List<Rental> findByUserAndIsActiveTrue(User user);
    Optional<Rental> findByIdAndUser(Long id, User user);
}
