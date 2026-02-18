package io.h2o.GameParlour.controller;


import io.h2o.GameParlour.service.GameSessionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class GameSessionController {

    @Autowired
    private GameSessionService gameSessionService;

    @GetMapping("/startSession/{id}/{customerName}")
    public String startGameSession(@PathVariable Long id, @PathVariable String customerName, @AuthenticationPrincipal UserDetails userDetails) {
        gameSessionService.startSession(id, customerName, userDetails.getUsername());
//        gameSystemService.updateGameSystem(id,false);
        //System.err.println(id+" || "+customerName);

        log.debug("Session Started for System ID : "+id+"|| for Player : "+customerName+"|| by User : "+userDetails.getUsername());
        return "success"; // Redirect to dashboard or appropriate page after starting session
    }

    @GetMapping("/endSession/{id}/{duration}/{amount}/{paymentType}/{coinsUsed}")
    public String endGameSession(@PathVariable Long id, @PathVariable String duration, @PathVariable double amount, @PathVariable String paymentType, @PathVariable int coinsUsed) {
        gameSessionService.endSession(id, duration, amount, paymentType, coinsUsed);
        log.debug("Session Ended for System ID : "+id+"|| Duration : "+duration+"|| Amount : "+amount);
        return "Please Collect 10 rupee from customer";
    }
}
