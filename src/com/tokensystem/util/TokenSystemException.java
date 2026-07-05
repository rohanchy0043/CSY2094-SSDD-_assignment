package com.tokensystem.util;

public class TokenSystemException extends Exception {
    public TokenSystemException(String message) { super(message); }
    public TokenSystemException(String message, Throwable cause) { super(message, cause); }
}