package com.example.game02.duel.exception;

public class DuelException extends RuntimeException {
  public DuelException(String message) {
    super(message);
  }

  public DuelException(String message, Throwable cause) {
    super(message, cause);
  }
}
