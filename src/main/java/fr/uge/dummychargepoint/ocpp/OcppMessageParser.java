package fr.uge.dummychargepoint.ocpp;

import fr.uge.dummychargepoint.socket.messages.WebSocketMessage;

import java.util.Optional;

public interface OcppMessageParser {

  Optional<OcppMessage> parseRequestMessage(WebSocketMessage message);

  Optional<OcppMessage> parseResponseMessage(WebSocketMessage requestMessage,
                                             WebSocketMessage responseMessage);

  String transform(OcppMessage message);
}
