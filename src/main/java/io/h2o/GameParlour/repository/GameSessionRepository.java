package io.h2o.GameParlour.repository;

import io.h2o.GameParlour.dto.DateWiseSalesAmount;
import io.h2o.GameParlour.dto.SalesAmount;
import io.h2o.GameParlour.dto.SalesReport;
import io.h2o.GameParlour.model.GameSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface GameSessionRepository extends JpaRepository<GameSession, Long> {
    @Modifying
    @Query("UPDATE GameSession SET endTime = :endTime, duration = :duration, totalAmount= :amount, paymentType= :paymentType, coinsUsed= :coinsUsed where gameSystemId = :id and endTime is null")
    public int updateGameSession(Long id, LocalDateTime endTime, String duration, double amount, String paymentType, int coinsUsed);

    //public GameSession findByGameSystemIdAndEndTimeIsNull(Long id);

    @Query(value = "select * from game_sessions where date(start_time) between curdate() - interval 6 day and curdate() order by id desc", nativeQuery = true)
    public List<GameSession> findAllLast7Days();


    @Query(name = "getDateWiseSalesReport", nativeQuery = true)
    public List<SalesReport> getDateWiseSalesReport(LocalDate reportDate);
    @Query(value = "select * from game_sessions where date(start_time) = date(:reportDate)", nativeQuery = true)
    public List<GameSession> getAllDateWiseGameSessions(LocalDate reportDate);

    @Query(name = "getMonthWiseSalesReport", nativeQuery = true)
    public List<SalesReport> getMonthWiseSalesReport(LocalDate reportDate);
    @Query(name = "getDateWiseMonthlySalesReport", nativeQuery = true)
    public List<DateWiseSalesAmount> getDateWiseMonthlySalesReport(LocalDate reportDate);

    @Query(name = "getDailySalesAmounts", nativeQuery = true)
    public List<SalesAmount> getDailySalesAmounts();

    @Query(name = "getMonthlySalesAmounts", nativeQuery = true)
    public List<SalesAmount> getMonthlySalesAmounts();


}
