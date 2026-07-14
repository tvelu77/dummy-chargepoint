package fr.uge.dummychargepoint.exception;

public class IllegalStateTransitionException extends RuntimeException {
  public IllegalStateTransitionException(String message) {
    super(message);
  }
}
