package com.agendador.configuracao;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class WhatsAppConfiguracao {
    private final String accessToken;
    private final String phoneNumberId;
    private final String businessAccountId;
    private final String bookingTemplate;

    public WhatsAppConfiguracao(
            @Value("${whatsapp.access-token:}") String accessToken,
            @Value("${whatsapp.phone-number-id:}") String phoneNumberId,
            @Value("${whatsapp.business-account-id:}") String businessAccountId,
            @Value("${whatsapp.booking-template:novo_agendamento}") String bookingTemplate) {
        this.accessToken = accessToken;
        this.phoneNumberId = phoneNumberId;
        this.businessAccountId = businessAccountId;
        this.bookingTemplate = bookingTemplate;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getPhoneNumberId() {
        return phoneNumberId;
    }

    public String getBusinessAccountId() {
        return businessAccountId;
    }

    public String getBookingTemplate() {
        return bookingTemplate;
    }
}
