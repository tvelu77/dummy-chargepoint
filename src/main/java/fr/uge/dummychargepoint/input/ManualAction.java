package fr.uge.dummychargepoint.input;

import fr.uge.dummychargepoint.ocpp.OcppMessage;

import java.util.function.Supplier;

public record ManualAction(String label, Supplier<OcppMessage> builder) {

  public OcppMessage build() {
    return builder.get();
  }
}
