package fr.uge.dummychargepoint.ocpp;

import fr.uge.dummychargepoint.exception.IllegalStateTransitionException;
import fr.uge.dummychargepoint.ocpp.ocpp16.data.RegistrationStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ChargePointContextTest {

  @Test
  void should_start_disconnected() {
    // given
    var ctx = new ChargePointContext();

    // when + then
    assertThat(ctx.state()).isEqualTo(ChargePointState.DISCONNECTED);
  }

  @Test
  void should_transition_to_connected_on_connect() {
    // given
    var ctx = new ChargePointContext();

    // when
    ctx.onConnected();

    // then
    assertThat(ctx.state()).isEqualTo(ChargePointState.CONNECTED);
  }

  @Test
  void should_reject_double_connect() {
    // given
    var ctx = new ChargePointContext();

    // when + then
    ctx.onConnected();
    assertThatThrownBy(ctx::onConnected).isInstanceOf(IllegalStateTransitionException.class);
  }

  @Test
  void should_register_on_accepted_boot() {
    // given
    var ctx = new ChargePointContext();

    // when
    ctx.onConnected();
    ctx.onBootNotificationResponse(RegistrationStatus.ACCEPTED);

    // then
    assertThat(ctx.state()).isEqualTo(ChargePointState.REGISTERED);
  }

  @Test
  void should_allow_retry_from_pending() {
    // given
    var ctx = new ChargePointContext();

    // when
    ctx.onConnected();
    ctx.onBootNotificationResponse(RegistrationStatus.PENDING);
    ctx.onBootNotificationResponse(RegistrationStatus.ACCEPTED);

    // then
    assertThat(ctx.state()).isEqualTo(ChargePointState.REGISTERED);
  }

  @Test
  void should_reject_boot_response_before_connect() {
    // given
    var ctx = new ChargePointContext();

    // when + then
    assertThatThrownBy(() -> ctx.onBootNotificationResponse(RegistrationStatus.ACCEPTED))
      .isInstanceOf(IllegalStateTransitionException.class);
  }

  @Test
  void should_follow_nominal_connector_cycle() {
    // given
    var ctx = new ChargePointContext();

    // when
    ctx.onConnectorStatus(1, ConnectorState.AVAILABLE);
    ctx.onConnectorStatus(1, ConnectorState.PREPARING);
    ctx.onConnectorStatus(1, ConnectorState.CHARGING);
    ctx.onConnectorStatus(1, ConnectorState.FINISHING);
    ctx.onConnectorStatus(1, ConnectorState.AVAILABLE);

    // then
    assertThat(ctx.connectorState(1)).isEqualTo(ConnectorState.AVAILABLE);
  }

  @Test
  void should_reject_illegal_connector_jump() {
    // given
    var ctx = new ChargePointContext();

    // when + then
    ctx.onConnectorStatus(1, ConnectorState.AVAILABLE);
    assertThatThrownBy(() -> ctx.onConnectorStatus(1, ConnectorState.CHARGING))
      .isInstanceOf(IllegalStateTransitionException.class);
  }

  @Test
  void should_allow_faulted_from_any_state() {
    // given
    var ctx = new ChargePointContext();

    // when
    ctx.onConnectorStatus(1, ConnectorState.AVAILABLE);
    ctx.onConnectorStatus(1, ConnectorState.PREPARING);
    ctx.onConnectorStatus(1, ConnectorState.CHARGING);
    ctx.onConnectorStatus(1, ConnectorState.FAULTED);

    // then
    assertThat(ctx.connectorState(1)).isEqualTo(ConnectorState.FAULTED);
  }
}