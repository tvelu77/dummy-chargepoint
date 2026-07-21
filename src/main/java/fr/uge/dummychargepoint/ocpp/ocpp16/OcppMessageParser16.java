package fr.uge.dummychargepoint.ocpp.ocpp16;

import fr.uge.dummychargepoint.ocpp.OcppMessage;
import fr.uge.dummychargepoint.ocpp.OcppMessageParser;
import fr.uge.dummychargepoint.socket.messages.WebSocketMessage;
import fr.uge.dummychargepoint.utils.JsonParser;

import java.util.Objects;
import java.util.Optional;

public record OcppMessageParser16() implements OcppMessageParser {

  @Override
  public Optional<OcppMessage> parseRequestMessage(WebSocketMessage message) {
    Objects.requireNonNull(message);
    return switch (message.messageName()) {
      case BOOT_NOTIFICATION_REQUEST -> Optional.of(
        JsonParser.stringToObject(BootNotificationRequest.class,
          message.data()));
      case STATUS_FIRMWARE_REQUEST -> Optional.of(
        JsonParser.stringToObject(FirmwareStatusNotificationRequest.class,
          message.data()));
      default -> Optional.empty();
    };
  }

  @Override
  public Optional<OcppMessage> parseResponseMessage(WebSocketMessage requestMessage,
                                                    WebSocketMessage responseMessage) {
    Objects.requireNonNull(requestMessage);
    Objects.requireNonNull(responseMessage);
    return switch (requestMessage.messageName()) {
      case CHANGE_CONFIGURATION_REQUEST -> Optional.of(
        JsonParser.stringToObject(ChangeConfigurationResponse.class,
          responseMessage.data()));
      case RESET_REQUEST -> Optional.of(
        JsonParser.stringToObject(ResetResponse.class,
          responseMessage.data()));
      case UPDATE_FIRMWARE_REQUEST -> Optional.of(
        JsonParser.stringToObject(UpdateFirmwareResponse.class,
          "{}")); // Empty value because it is an acknowledgement
      default -> Optional.empty();
    };
  }

  @Override
  public String transform(OcppMessage message) {
    Objects.requireNonNull(message);
    return JsonParser.objectToJsonString(message);
  }
}
