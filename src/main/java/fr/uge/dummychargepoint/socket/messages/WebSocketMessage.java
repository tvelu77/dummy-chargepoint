package fr.uge.dummychargepoint.socket.messages;

import fr.uge.dummychargepoint.ocpp.MessageType;
import fr.uge.dummychargepoint.ocpp.OcppMessage;
import fr.uge.dummychargepoint.ocpp.ocpp16.BootNotificationRequest;
import fr.uge.dummychargepoint.ocpp.ocpp16.ChangeConfigurationRequest;
import fr.uge.dummychargepoint.ocpp.ocpp16.FirmwareStatusNotificationRequest;
import fr.uge.dummychargepoint.ocpp.ocpp16.ResetRequest;
import fr.uge.dummychargepoint.ocpp.ocpp16.UpdateFirmwareRequest;

import java.util.Objects;
import java.util.Optional;

public interface WebSocketMessage {

  String data();

  default MessageTypeRequest messageName() {
    return null;
  }

  long messageId();

  boolean isRequest();

  enum MessageTypeRequest {
    BOOT_NOTIFICATION_REQUEST("BootNotification"),
    STATUS_FIRMWARE_REQUEST("FirmwareStatusNotification"),
    UPDATE_FIRMWARE_REQUEST("UpdateFirmware"),
    CHANGE_CONFIGURATION_REQUEST("ChangeConfiguration"),
    SET_VARIABLES_REQUEST("SetVariables"),
    RESET_REQUEST("Reset"),
    OTHER("Other");

    private final String name;

    MessageTypeRequest(String name) {
      this.name = Objects.requireNonNull(name);
    }

    public String getName() {
      return name;
    }

    public static MessageTypeRequest ocppMessageToEnum(OcppMessage ocppMessage) {
      Objects.requireNonNull(ocppMessage);
      return switch (ocppMessage) {
        case BootNotificationRequest ignored -> BOOT_NOTIFICATION_REQUEST;
        case ChangeConfigurationRequest ignored -> CHANGE_CONFIGURATION_REQUEST;
        case UpdateFirmwareRequest ignored -> UPDATE_FIRMWARE_REQUEST;
        case ResetRequest ignored -> RESET_REQUEST;
        case FirmwareStatusNotificationRequest ignored -> STATUS_FIRMWARE_REQUEST;
        default -> OTHER;
      };
    }

    /**
     * Converts the message name into an enum to make the process
     * message easier.
     *
     * @param messageName The message type received from the remote.
     * @return The correct enum if found, an OTHER by default.
     */
    public static MessageTypeRequest nameToEnum(String messageName) {
      Objects.requireNonNull(messageName);
      return switch (messageName) {
        case "BootNotification" -> BOOT_NOTIFICATION_REQUEST;
        case "FirmwareStatusNotification" -> STATUS_FIRMWARE_REQUEST;
        case "UpdateFirmware" -> UPDATE_FIRMWARE_REQUEST;
        case "ChangeConfiguration" -> CHANGE_CONFIGURATION_REQUEST;
        case "Reset" -> RESET_REQUEST;
        default -> OTHER;
      };
    }
  }

  /**
   * Parse string message received from the web socket.
   *
   * @param message Received message from the web socket connection.
   * @return An optional of {@link WebSocketMessage}.
   */
  static Optional<WebSocketMessage> parse(String message) {
    Objects.requireNonNull(message);
    // Split this line by 4 by default for a request type message.
    var array = message.substring(1, message.length() - 1).split(",", 4);
    var callType = Integer.parseInt(array[0]);
    return switch (MessageType.from(callType)) {
      case RESPONSE -> {
        try {
          // Split this line by 3, because a response has 3 parts (MessageType, MessageId, Data).
          array = message.substring(1, message.length() - 1).split(",", 3);
          var messageId = Long.parseLong(array[1].replace("\"", ""));
          yield Optional.of(new WebSocketResponseMessage(callType, messageId, array[2]));
        } catch (NumberFormatException n) {
          yield Optional.empty();
        }
      }
      case REQUEST -> {
        try {
          var messageId = Long.parseLong(array[1].replaceAll("\"", ""));
          var messageName = MessageTypeRequest
            .nameToEnum(array[2]
              .substring(1, array[2].length() - 1));
          yield Optional.of(
            new WebSocketRequestMessage(callType, messageId, messageName, array[3])
          );
        } catch (NumberFormatException n) {
          yield Optional.empty();
        }
      }
      case ERROR -> // TODO : Log, unknown type.
        Optional.empty();
    };
  }
}
