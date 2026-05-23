package com.wolfrasoft.tuneheaven.alert.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    public void sendMail(String recipent, String title, String messageBody){
        log.info("Sending mail with title '"+title+"' to: "+recipent);
    }

}
