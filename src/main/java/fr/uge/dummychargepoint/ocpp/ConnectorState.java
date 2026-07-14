package fr.uge.dummychargepoint.ocpp;

public enum ConnectorState {
  AVAILABLE,
  PREPARING,
  CHARGING,
  SUSPENDED_EVSE,
  SUSPENDED_EV,
  FINISHING,
  RESERVED,
  UNAVAILABLE,
  FAULTED
}
