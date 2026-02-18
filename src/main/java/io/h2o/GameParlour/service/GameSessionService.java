package io.h2o.GameParlour.service;

import io.h2o.GameParlour.dto.DateWiseSalesAmount;
import io.h2o.GameParlour.dto.SalesAmount;
import io.h2o.GameParlour.dto.SalesReport;
import io.h2o.GameParlour.model.GameSession;
import io.h2o.GameParlour.model.GameSystem;
import io.h2o.GameParlour.repository.GameSessionRepository;
import io.h2o.GameParlour.repository.GameSystemRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class GameSessionService {

    @Autowired
    private GameSessionRepository gameSessionRepository;

    @Autowired
    private GameSystemRepository gameSystemRepository;

    public void deleteSession(Long id){
        gameSessionRepository.deleteById(id);
    }
    @Transactional
    public void startSession(Long id, String customerName, String createdBy) {
        gameSessionRepository.save(new GameSession(id, LocalDateTime.now(), customerName, createdBy));
        gameSystemRepository.updateGameSystem(id, false, LocalDateTime.now(), customerName);
        //System.out.println("Starting game session with ID: " + id);
    }

    @Transactional
    public void endSession(Long id, String duration, double amount, String paymentType, int coinsUsed) {
        // Fetch the active game session for the given game system ID

//        GameSession gameSession = gameSessionRepository.findByGameSystemIdAndEndTimeIsNull(id);
//        if (gameSession == null) {
//            System.out.println("No active game session found for Game System ID: " + id);
//            return;
//        }
//        LocalDateTime startTime = gameSession.getStartTime();
//        LocalDateTime endTime = LocalDateTime.now();
//
//        // Get Duration object
//        Duration duration = Duration.between(startTime, endTime);
//
//    // Extract different units
//        long totalSeconds = duration.getSeconds();
//        long totalMinutes = duration.toMinutes();
//        long totalHours = duration.toHours();
//        long totalDays = duration.toDays();
//
//        // Get individual components
//        long hours = duration.toHours();
//        long minutes = duration.toMinutes() % 60;
//        long seconds = duration.getSeconds() % 60;
//
//        System.out.println("Total duration: " + hours + "h " + minutes + "m " + seconds + "s");

        gameSessionRepository.updateGameSession(id, LocalDateTime.now(), duration, amount, paymentType, coinsUsed);
        gameSystemRepository.updateGameSystem2(id, true, null, null);
    }

    public List<GameSession> findAllLast7Days() {
        return gameSessionRepository.findAllLast7Days();
    }


    public List<SalesReport> getDateWiseSalesReport(LocalDate reportDate) {
        return gameSessionRepository.getDateWiseSalesReport(reportDate);
    }

    public List<GameSession> getAllDateWiseGameSessions(LocalDate reportDate) {
        return gameSessionRepository.getAllDateWiseGameSessions(reportDate);
    }

    public List<SalesReport> getMonthWiseSalesReport(LocalDate reportDate) {
        return gameSessionRepository.getMonthWiseSalesReport(reportDate);
    }
    public List<DateWiseSalesAmount> getDateWiseMonthlySalesReport(LocalDate reportDate) {
        return gameSessionRepository.getDateWiseMonthlySalesReport(reportDate);
    }

    public List<SalesAmount> getDailySalesAmounts() {
        return gameSessionRepository.getDailySalesAmounts();
    }

    public List<SalesAmount> getMonthlySalesAmounts() {
        return gameSessionRepository.getMonthlySalesAmounts();
    }
}
