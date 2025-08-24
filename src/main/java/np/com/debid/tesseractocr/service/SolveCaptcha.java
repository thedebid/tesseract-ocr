package np.com.debid.tesseractocr.service;

import np.com.debid.tesseractocr.util.CaptchaSolver;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
public class SolveCaptcha {

    // Run this method once the application is ready
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        String captchaText = CaptchaSolver.solveCaptcha();
        System.out.println("CAPTCHA Solved: " + captchaText);
    }

}
