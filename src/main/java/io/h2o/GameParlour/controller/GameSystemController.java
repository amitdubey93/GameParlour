package io.h2o.GameParlour.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.h2o.GameParlour.dto.DateWiseSalesAmount;
import io.h2o.GameParlour.dto.RenewalCode;
import io.h2o.GameParlour.dto.SalesAmount;
import io.h2o.GameParlour.dto.SalesReport;
import io.h2o.GameParlour.license.LicenseValidator;
import io.h2o.GameParlour.model.GameSession;
import io.h2o.GameParlour.model.GameSystem;
import io.h2o.GameParlour.service.GameSessionService;
import io.h2o.GameParlour.service.GameSystemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Controller
public class GameSystemController {


    @Autowired
    private GameSystemService gameSystemService;

    @Autowired
    private GameSessionService gameSessionService;

    @Autowired
    private LicenseValidator licenseValidator;

    @Autowired
    private ObjectMapper Obj;

    private final Map<String, String> systemTypeMap = new LinkedHashMap<String, String>()
    {{
        put("pc", "Computer");
        put("xbox", "Xbox");
        put("ps", "Play Station");
        put("arcade", "Arcade Box Coin");
        put("arcade2", "Arcade Box Time");
    }};

    @GetMapping("/")
    public String home() {
        if(licenseValidator.isLicenseValid()){
            return "redirect:/entry";
        }else{
            return "redirect:/renew";
        }
    }

    @GetMapping("/renew")
    public String home(Model model) {
        model.addAttribute("renewal", new RenewalCode());
        return "renew";
    }

    @PostMapping("/renew")
    public String renewLicense(RenewalCode renewalCode, Model model) throws NoSuchAlgorithmException {
        System.err.println(renewalCode);
        if(licenseValidator.checkRenewalCode(renewalCode, model)){
            model.addAttribute("renewal", new RenewalCode());
            model.addAttribute("msg", "License Renewed Successfully. Please Restart The Application.");
            //System.err.println("License Renewed Successfully. Please login again.");
            log.debug("License Renewed Successfully. Please login again.");
            return "renew";
        }
        else {
            model.addAttribute("renewal", new RenewalCode());
            //model.addAttribute("msg", "Something went wrong.!");
            //System.err.println("Something went wrong.!");
            log.debug("Something went wrong.!");
            return "renew";
        }
        //return "redirect:/renew";
    }

    @GetMapping("/systems")
    public String viewGameSystems(Model model) {
        List<GameSystem> systemList = gameSystemService.findAll();
        systemList.forEach(gs -> gs.setTypeName(systemTypeMap.get(gs.getType())));

        model.addAttribute("systemTypeMap", systemTypeMap);
        model.addAttribute("system", new GameSystem());
        model.addAttribute("systemList", systemList);

        log.debug("Get System Call..!!");
        return "systems";
    }
    @GetMapping("/systems/{id}")
    public String getGameSystems(@PathVariable Long id, Model model) {
        GameSystem gameSystemFound = gameSystemService.findById(id);
//        System.err.println("gameSystemFound : "+gameSystemFound);
//        System.err.println("gameSystemFound.getType() : "+gameSystemFound.getType());
        List<GameSystem> systemList = gameSystemService.findAll();
        systemList.forEach(gs -> gs.setTypeName(systemTypeMap.get(gs.getType())));
        model.addAttribute("systemTypeMap", systemTypeMap);
        model.addAttribute("system", gameSystemFound);
        model.addAttribute("systemList", systemList);

        log.debug("Get system with id : "+id);
        return "systems";
    }

    @PostMapping("/systems")
    public String addGameSystem(GameSystem gameSystem, Model model) {
        GameSystem savedGameSystem = gameSystemService.saveGameSystem(gameSystem);
        List<GameSystem> systemList = gameSystemService.findAll();
        systemList.forEach(gs -> gs.setTypeName(systemTypeMap.get(gs.getType())));
        model.addAttribute("systemTypeMap", systemTypeMap);
        System.out.println("Saved Game System: " + savedGameSystem);
        model.addAttribute("system", new GameSystem());
        model.addAttribute("systemList", systemList);
        model.addAttribute("msg", "System added successfully with ID:: "+savedGameSystem.getId());
        log.debug("New System Created with Id : "+ savedGameSystem.getId()+" || New System Name : "+savedGameSystem.getSystemName()+" Type : "+savedGameSystem.getType());
        return "systems";
    }
    @GetMapping("/entry")
    public String getEntrys(Model model) throws JsonProcessingException {

        List<GameSystem> systems = gameSystemService.findAll();
        List<GameSession> sessions = gameSessionService.findAllLast7Days();
        List<String> playerNames = sessions.stream().map(GameSession::getCustomerName).toList().stream().distinct().toList();

        Map<Long, String> systemMap = gameSystemService.findAll().stream().collect(Collectors
                .toMap(GameSystem::getId,GameSystem::getSystemName));

        sessions.forEach(gameSession -> gameSession.setGameSystemName(systemMap.get(gameSession.getGameSystemId())));
        String playerNamesJsonStr = Obj.writeValueAsString(playerNames);
        //Collections.reverse(sessions);
        model.addAttribute("systemList", systems);
        model.addAttribute("playerNames", playerNamesJsonStr);
        model.addAttribute("sessionList", sessions);

        log.debug("Get Entry Call..!!");

//        System.err.println("systemList:: "+gameSystemService.findAll());
        return "entry";
    }



    @GetMapping("/dateWiseReport")
    public String dateWiseReport(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate reportDate, Model model) throws JsonProcessingException {
        if(reportDate == null){
            reportDate = LocalDate.now();
        }


        List<SalesReport> dateWiseReport = gameSessionService.getDateWiseSalesReport(reportDate);
        List<GameSession> dateWiseGameSessions = gameSessionService.getAllDateWiseGameSessions(reportDate);

        Map<Long, String> systemMap = gameSystemService.findAll().stream().collect(Collectors
                .toMap(GameSystem::getId,GameSystem::getSystemName));

        dateWiseGameSessions.forEach(gameSession -> gameSession.setGameSystemName(systemMap.get(gameSession.getGameSystemId())));

        String systemWiseDailySalesReportJsonStr = Obj.writeValueAsString(dateWiseReport);
        model.addAttribute("reportDate", reportDate);
        model.addAttribute("dateWiseReport", dateWiseReport);
        model.addAttribute("systemWiseDailySalesReportJsonStr", systemWiseDailySalesReportJsonStr);
        model.addAttribute("dateWiseGameSessions", dateWiseGameSessions);

        log.debug("dateWiseReport Called for Report Date : "+reportDate);

        return "dateWiseReport";
    }
    @GetMapping("/monthWiseReport")
    public String monthWiseReport(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate reportDate, Model model) throws JsonProcessingException {
        if(reportDate == null){
            reportDate = LocalDate.now();
        }
//        ObjectMapper Obj = new ObjectMapper();
        List<SalesReport> monthWiseReport = gameSessionService.getMonthWiseSalesReport(reportDate);
        List<DateWiseSalesAmount> dateWiseMonthlySalesReport = gameSessionService.getDateWiseMonthlySalesReport(reportDate);
        String dateWiseMonthlySalesReportJsonStr = Obj.writeValueAsString(dateWiseMonthlySalesReport);
        String systemWiseMonthlySalesReportJsonStr = Obj.writeValueAsString(monthWiseReport);
        model.addAttribute("reportDate", reportDate);
        model.addAttribute("monthWiseReport", monthWiseReport);
        model.addAttribute("systemWiseMonthlySalesReportJsonStr", systemWiseMonthlySalesReportJsonStr);
        model.addAttribute("dateWiseMonthlySalesReportJsonStr", dateWiseMonthlySalesReportJsonStr);
        model.addAttribute("dateWiseMonthlySalesReport", dateWiseMonthlySalesReport);

        log.debug("monthWiseReport Called for Report Date : "+reportDate);
        System.err.println(dateWiseMonthlySalesReport);
        return "monthWiseReport";
    }

    @GetMapping("/dashboard")
    public String viewCharts(Model model) throws JsonProcessingException {
//        ObjectMapper Obj = new ObjectMapper();

        List<SalesAmount> dailySalesAmounts = gameSessionService.getDailySalesAmounts();
        List<SalesAmount> monthlySalesAmounts = gameSessionService.getMonthlySalesAmounts();

        String dailySalesAmountsJsonStr = Obj.writeValueAsString(dailySalesAmounts);
        String monthlySalesAmountsJsonStr = Obj.writeValueAsString(monthlySalesAmounts);
        System.err.println(dailySalesAmountsJsonStr);
        System.err.println(monthlySalesAmountsJsonStr);
        model.addAttribute("dailySalesAmountsJsonStr", dailySalesAmountsJsonStr);
        model.addAttribute("monthlySalesAmountsJsonStr", monthlySalesAmountsJsonStr);

        log.debug("dashboard get Called..!!");
        return "dashboard";
    }

    @PostMapping("/session/{id}")
    private String deleteSession(@PathVariable Long id){
        gameSessionService.deleteSession(id);
        System.err.println("session deleted with id ::"+id);

        log.debug("session deleted with id :: "+id);
        return "redirect:/entry";
    }

}
