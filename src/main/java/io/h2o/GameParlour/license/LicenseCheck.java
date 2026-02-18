package io.h2o.GameParlour.license;

import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.WinReg;
import io.h2o.GameParlour.security.User;
import io.h2o.GameParlour.security.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;

@Slf4j
@Component
public class LicenseCheck {

    @Autowired
    private LicenseValidator licenseValidator;
    @Autowired
    private UserRepository userRepository;

    private static final String REG_PATH = "Software\\GameParlourApp";
    private static final String INFO = "info";
    private static final String HASH = "hash";

    @EventListener(ApplicationReadyEvent.class)
    public void checkLicense() throws InterruptedException, IOException, NoSuchAlgorithmException {

        Thread.sleep(1500);

        if (Advapi32Util.registryValueExists(
                WinReg.HKEY_CURRENT_USER, REG_PATH, INFO) &&
                Advapi32Util.registryValueExists(
                        WinReg.HKEY_CURRENT_USER, REG_PATH, HASH)
        ) {
            log.debug("➡️ App has already run before (second run or later).");
//            System.err.println("registry info:: "+Advapi32Util.registryGetStringValue(
//                    WinReg.HKEY_CURRENT_USER, REG_PATH, INFO));
        }
        else {

            log.debug("✅ First run detected!");

            Advapi32Util.registryCreateKey(WinReg.HKEY_CURRENT_USER, REG_PATH);
            Advapi32Util.registrySetStringValue(
                    WinReg.HKEY_CURRENT_USER, REG_PATH, INFO, licenseValidator.encodeInfo());
            Advapi32Util.registrySetStringValue(
                    WinReg.HKEY_CURRENT_USER, REG_PATH, HASH, String.valueOf(licenseValidator.encodeInfo().hashCode()));

            userRepository.save(new User("Admin", new BCryptPasswordEncoder().encode("Admin@108"), "ROLE_ADMIN"));
            userRepository.save(new User("ManagerA", new BCryptPasswordEncoder().encode("Manage@555"), "ROLE_USER"));
            userRepository.save(new User("ManagerB", new BCryptPasswordEncoder().encode("Manage@666"), "ROLE_USER"));
        }
    }
}
