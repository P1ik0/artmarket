package com.artmarket;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class HashGeneratorTest {
    @Test
    void generateHash() {
        String hash = new BCryptPasswordEncoder().encode("password123");
        System.out.println("BCRYPT_HASH=" + hash);
    }
}
