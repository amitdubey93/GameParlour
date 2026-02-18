package io.h2o.GameParlour.repository;

import io.h2o.GameParlour.model.GameSystem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface GameSystemRepository extends JpaRepository<GameSystem, Long> {

    @Modifying
    @Query("UPDATE GameSystem SET isAvailable = :isAvailable, lastStartTime = :lastStartTime, currentCustomer = :currentCustomer where id= :id")
    public int updateGameSystem(Long id, boolean isAvailable, LocalDateTime lastStartTime, String currentCustomer);

    @Modifying
    @Query("UPDATE GameSystem SET isAvailable = :isAvailable, lastStartTime = :lastStartTime, currentCustomer = :currentCustomer where id= :id")
    public int updateGameSystem2(Long id, boolean isAvailable, LocalDateTime lastStartTime, String currentCustomer);
}
