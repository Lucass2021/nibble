package com.lucasdias.nibble.services.email;

public interface EmailService {
    void sendLoginEmail(String recipient, String token, String code);
}
