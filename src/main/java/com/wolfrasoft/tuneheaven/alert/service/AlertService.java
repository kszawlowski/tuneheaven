package com.wolfrasoft.tuneheaven.alert.service;

import com.wolfrasoft.tuneheaven.config.AppProperties;
import com.wolfrasoft.tuneheaven.alert.AlertEvents;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AlertService {
    
    @Autowired
    MailService mailService;

    @Autowired
    AppProperties appProperties;

    @Autowired
    MessageSource messageSrouce;

    public void sendLowActivityAlert(){
        Locale locale = LocaleContextHolder.getLocale();
        String messageTitle = this.messageSrouce.getMessage(
            "com.webwaver.tuneheaven.alert.under40yearsactivitylow.mail.title",
            null,
            locale
        );
        String messageBody = this.messageSrouce.getMessage(
            "com.webwaver.tuneheaven.alert.under40yearsactivitylow.mail.body",
            null,
            locale
        );
        appProperties.getLowVolumeWarningRecipents()
            .forEach((recipent) -> {
                mailService.sendMail(recipent, messageTitle, messageBody);
            });
    }

    public void sendLowYouthActivityAlert(){
        Locale locale = LocaleContextHolder.getLocale();
        String messageTitle = this.messageSrouce.getMessage(
            "com.webwaver.tuneheaven.alert.under25yearsactivitylow.mail.title",
            null,
            locale
        );
        String messageBody = this.messageSrouce.getMessage(
            "com.webwaver.tuneheaven.alert.under25yearsactivitylow.mail.body",
            null,
            locale
        );
        appProperties.getLowYouthVolumeWarningRecipents()
            .forEach((recipent) -> {
                mailService.sendMail(recipent, messageTitle, messageBody);
            });
    }

    public void notifyEvent(AlertEvents alertEvent){
        switch(alertEvent) {
            case UNDER_40_YEARS_ACTIVITY_LOW:
                this.sendLowActivityAlert();
                break;
            case UNDER_25_YEARS_ACTIVITY_LOW:
                this.sendLowYouthActivityAlert();
                break;
        }

    }
}
