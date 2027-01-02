package com.dnsfilter.backend.exception;

public class InvalidDomainException extends RuntimeException {

    public InvalidDomainException(String domain) {
        super("Not a valid domain name: " + domain);
    }
}
