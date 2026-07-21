package fr.uge.dummychargepoint.socket.messages;

import java.util.Objects;

public record WebSocketResponseMessage(int callType, long messageId, String data)
  implements WebSocketMessage {

  public WebSocketResponseMessage {
    Objects.requireNonNull(data);
  }

  @Override
  public boolean isRequest() {
    return false;
  }

  @Override
  public String toString() {
    return "[" + callType + ",\"" + messageId + "\"," + data + "]";
  }
}
