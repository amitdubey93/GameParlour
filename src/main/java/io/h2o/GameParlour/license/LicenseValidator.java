package io.h2o.GameParlour.license;

import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.WinReg;
import io.h2o.GameParlour.dto.RenewalCode;
import lombok.extern.slf4j.Slf4j;
// import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Base64;


@Slf4j
@Service
public class LicenseValidator {

    private final ApplicationContext context;

    // @Autowired
    // private LicenseInfoRepository licenseInfoRepository;

    private static final String REG_PATH = "Software\\GameParlourApp";
    private static final String INFO = "info";
    private static final String HASH = "hash";

    public LicenseValidator(ApplicationContext context) {
        this.context = context;
    }

    public boolean isLicenseValid(){
//        LicenseInfo license = licenseInfoRepository.findById(1L).orElse(null);
//        System.err.println("license info::  "+license);

//        if(license == null || license.getInfo().isEmpty()){
//            //licenseInfoRepository.save(new LicenseInfo(1L, encodeInfo()));
//            return false;
//        }
        if(!Advapi32Util.registryValueExists(WinReg.HKEY_CURRENT_USER, REG_PATH, INFO) && !Advapi32Util.registryValueExists(WinReg.HKEY_CURRENT_USER, REG_PATH, HASH)) return false;

        String loadInfo = Advapi32Util.registryGetStringValue(
                WinReg.HKEY_CURRENT_USER, REG_PATH, INFO);
        String loadHash = Advapi32Util.registryGetStringValue(
                WinReg.HKEY_CURRENT_USER, REG_PATH, HASH);

        if(checkIfInfoAndHashIntact(loadInfo, loadHash)){
            //System.out.println("call from isLicenseValid :: System keys have been tampered!!!");
            log.debug("call from isLicenseValid :: System keys have been tampered!!! ::: checkIfInfoAndHashIntact");
            return false;
        }

        String decodedInfo = new String(Base64.getDecoder().decode(loadInfo));

        String[] parts = decodedInfo.split("\\+");

        if(parts.length != 3){
            return false;
        }
        //for second check onwards
        if(parts[2].equals("1")){
            return true;
        }

        LocalDate today = LocalDate.now();
        LocalDate validTill = LocalDate.parse(parts[1]);

        System.err.println("today :: "+today);
        System.err.println("validTill :: "+validTill);
        boolean isValid = !today.isAfter(validTill);
        System.err.println("isValid :: "+isValid);
        return isValid;
    }

    public boolean checkRenewalCode(RenewalCode renewalCode, Model model) throws NoSuchAlgorithmException {

        //generate new hash from loaded info as logic and compare to decoded renewal code
        //check if keys present
        if (Advapi32Util.registryValueExists(WinReg.HKEY_CURRENT_USER, REG_PATH, INFO) &&
                Advapi32Util.registryValueExists(WinReg.HKEY_CURRENT_USER, REG_PATH, HASH)) {

            String loadInfo = Advapi32Util.registryGetStringValue(
                    WinReg.HKEY_CURRENT_USER, REG_PATH, INFO);
            String loadHash = Advapi32Util.registryGetStringValue(
                    WinReg.HKEY_CURRENT_USER, REG_PATH, HASH);

            if(checkIfInfoAndHashIntact(loadInfo, loadHash)){
                model.addAttribute("msg", "System keys have been tampered!!!");
                //System.out.println("call from checkRenewalCode..System keys have been tampered!!!");
                log.debug("call from checkRenewalCode :: System keys have been tampered!!! ::: checkIfInfoAndHashIntact");
                return false;
            }

            String decodedInfo = new String(Base64.getDecoder().decode(loadInfo));
            String[] parts = decodedInfo.split("\\+");
            String expiryDate = parts[1];
            if(parts.length != 3){
                return false;
            }
//            //for second check onwards
//            if(parts[2].equals("1")){
//                return true;
//            }
            if(renewalCode.getRenewalCode().equals(String.valueOf(expiryDate.hashCode()))){

                //System.out.println("➡️ Renewal Successfully.!");
                log.debug("Renewal Successfully..!!");
                saveUpdatedKeys();

                new Thread(() -> {
                    try {
                        Thread.sleep(1000); // Give time for response to be sent
                        SpringApplication.exit(context, () -> 0);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();
                return true;
            }
            else {
                model.addAttribute("msg", "Invalid Renewal Code.!");
                System.out.println("Invalid Renewal Code.!");
                log.debug("Invalid Renewal Code.!");
                return false;
            }
        }
        else {
            model.addAttribute("msg", "System keys not found!!!");
            System.out.println("System keys not found!!!");
            log.debug("System keys not found!!!");
            return false;
        }
//        licenseInfoRepository.save(new LicenseInfo(1L, encodeInfo2()));


    }

    public String decodeInfo(String code) {
        String decoded = new String(Base64.getDecoder().decode(code));
        System.err.println(decoded);
        return decoded;
    }

    public String encodeInfo() {
//        String raw = "currentDate+expiryDate+RenewCount";
        String raw = LocalDate.now()+"+"+LocalDate.now().plusDays(-1)+"+"+"0";
        return Base64.getEncoder().encodeToString(raw.getBytes());
//        return String.valueOf(raw.hashCode());
    }
    public String encodeInfo2() {
//        String raw = "currentDate+expiryDate+RenewCount";
        String raw = LocalDate.now()+"+"+LocalDate.now().plusDays(7)+"+"+"1";
        return Base64.getEncoder().encodeToString(raw.getBytes());
    }

    public String generateSha256Hash(String input) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(input.getBytes());
        System.err.println("hash:: "+ Arrays.toString(hash));
        System.err.println(Base64.getEncoder().encodeToString(hash));
        return Base64.getEncoder().encodeToString(hash); // Encoding to Base64 for readability
    }

    public boolean checkIfInfoAndHashIntact(String info, String hash){
//        String hashInfo = generateSha256Hash(info);
        String hashInfo = String.valueOf(info.hashCode());
//        System.err.println("info.! "+info);
//        System.err.println("hashInfo.! "+hashInfo);
//        System.err.println("hash.! "+hash);
        return !hashInfo.equals(hash);
    }

    public void saveUpdatedKeys(){
        Advapi32Util.registrySetStringValue(WinReg.HKEY_CURRENT_USER, REG_PATH, INFO, encodeInfo2());
        Advapi32Util.registrySetStringValue(WinReg.HKEY_CURRENT_USER, REG_PATH, HASH, String.valueOf(encodeInfo2().hashCode()));
        System.err.println("Updated keys saved.!!");
        log.debug("Updated keys saved.!!");
    }


}