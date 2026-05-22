package com.zjj.transfer;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BcryptHashTest {
    @Test
    void printHash() {
        System.out.println(new BCryptPasswordEncoder().encode("123456"));
    }
}
