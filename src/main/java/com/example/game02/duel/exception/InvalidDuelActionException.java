package com.example.game02.duel.exception;

public class InvalidDuelActionException extends DuelException {
  public InvalidDuelActionException(String message) {
    super(message);
  }

  public InvalidDuelActionException(String message, Throwable cause) {
    super(message, cause);
  }
}
