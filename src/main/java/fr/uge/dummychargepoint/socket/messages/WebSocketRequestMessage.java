package fr.uge.dummychargepoint.socket.messages;

import java.util.Objects;

public record WebSocketRequestMessage(int callType,
                                      long messageId,
                                      WebSocketMessage.MessageTypeRequest messageName,
                                      String data) implements WebSocketMessage {

  public WebSocketRequestMessage {
    Objects.requireNonNull(messageName);
    Objects.requireNonNull(data);
  }

  @Override
  public boolean isRequest() {
    return true;
  }

  @Override
  public String toString() {
    return "[" + callType + ",\"" + messageId + "\",\""
      + messageName.getName() + "\"," + data + "]";
  }
}
