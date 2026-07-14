package fr.uge.dummychargepoint.ocpp;

import fr.uge.dummychargepoint.exception.IllegalStateTransitionException;
import fr.uge.dummychargepoint.ocpp.ocpp16.data.RegistrationStatus;

import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ChargePointContext {
  private static final Map<ChargePointState, Set<ChargePointState>> VALID_STATE_TRANSITIONS = Map.of(
    ChargePointState.DISCONNECTED, EnumSet.of(ChargePointState.CONNECTED),
    ChargePointState.CONNECTED, EnumSet.of(ChargePointState.PENDING, ChargePointState.REJECTED, ChargePointState.REGISTERED),
    ChargePointState.PENDING, EnumSet.of(ChargePointState.PENDING, ChargePointState.REJECTED, ChargePointState.REGISTERED),
    ChargePointState.REJECTED, EnumSet.of(ChargePointState.PENDING, ChargePointState.REJECTED),
    ChargePointState.REGISTERED, EnumSet.noneOf(ChargePointState.class)
  );

  private static final Set<ConnectorState> TRANSVERSAL_CONNECTOR_STATES =
    EnumSet.of(ConnectorState.UNAVAILABLE, ConnectorState.FAULTED);

  private static final Map<ConnectorState, Set<ConnectorState>> VALID_CONNECTOR_TRANSITIONS = Map.of(
    ConnectorState.AVAILABLE, EnumSet.of(ConnectorState.PREPARING, ConnectorState.RESERVED),
    ConnectorState.PREPARING, EnumSet.of(ConnectorState.AVAILABLE, ConnectorState.CHARGING),
    ConnectorState.CHARGING, EnumSet.of(ConnectorState.SUSPENDED_EVSE, ConnectorState.SUSPENDED_EV, ConnectorState.FINISHING),
    ConnectorState.SUSPENDED_EVSE, EnumSet.of(ConnectorState.CHARGING, ConnectorState.FINISHING),
    ConnectorState.SUSPENDED_EV, EnumSet.of(ConnectorState.CHARGING, ConnectorState.FINISHING),
    ConnectorState.FINISHING, EnumSet.of(ConnectorState.AVAILABLE),
    ConnectorState.RESERVED, EnumSet.of(ConnectorState.AVAILABLE, ConnectorState.PREPARING),
    ConnectorState.UNAVAILABLE, EnumSet.of(ConnectorState.AVAILABLE),
    ConnectorState.FAULTED, EnumSet.of(ConnectorState.AVAILABLE)
  );

  private ChargePointState state = ChargePointState.DISCONNECTED;
  private final Map<Integer, ConnectorState> connectors = new ConcurrentHashMap<>();

  public synchronized void onConnected() {
    transitionState(ChargePointState.CONNECTED);
  }

  public synchronized void onDisconnected() {
    state = ChargePointState.DISCONNECTED; // transversal, toujours permis
  }

  public synchronized void onBootNotificationResponse(RegistrationStatus status) {
    var target = switch (status) {
      case ACCEPTED -> ChargePointState.REGISTERED;
      case PENDING -> ChargePointState.PENDING;
      case REJECTED -> ChargePointState.REJECTED;
    };
    transitionState(target);
  }

  public synchronized ChargePointState state() {
    return state;
  }

  public synchronized void onConnectorStatus(int connectorId, ConnectorState newState) {
    Objects.requireNonNull(newState);
    var current = connectors.get(connectorId);

    if (current == null || TRANSVERSAL_CONNECTOR_STATES.contains(newState)) {
      connectors.put(connectorId, newState);
      return;
    }

    var allowed = VALID_CONNECTOR_TRANSITIONS.getOrDefault(current, Set.of());
    if (!allowed.contains(newState)) {
      throw new IllegalStateTransitionException(
        "Transition ConnectorState invalide sur connecteur " + connectorId + ": " + current + " -> " + newState);
    }
    connectors.put(connectorId, newState);
  }

  public synchronized ConnectorState connectorState(int connectorId) {
    return connectors.getOrDefault(connectorId, ConnectorState.AVAILABLE);
  }

  private void transitionState(ChargePointState target) {
    var allowed = VALID_STATE_TRANSITIONS.getOrDefault(state, Set.of());
    if (!allowed.contains(target)) {
      throw new IllegalStateTransitionException("Transition ChargePointState invalide: " + state + " -> " + target);
    }
    state = target;
  }
}
