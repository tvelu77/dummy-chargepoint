package fr.uge.dummychargepoint.ocpp;

public interface OcppMessageSender {

  void sendMessage(OcppMessage ocppMessage);
}
