package fr.uge.dummychargepoint.input;

import fr.uge.dummychargepoint.ocpp.OcppMessage;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public record ManualAction(String label, List<String> parameterPrompts,
                           Function<List<String>, OcppMessage> builder) {

  public static ManualAction noParam(String label, Supplier<OcppMessage> supplier) {
    return new ManualAction(label, List.of(), inputs -> supplier.get());
  }

  public OcppMessage build(List<String> inputs) {
    if (inputs.size() != parameterPrompts.size()) {
      throw new IllegalArgumentException("Attendu " + parameterPrompts.size() + " valeur(s), reçu " + inputs.size());
    }
    return builder.apply(inputs);
  }
}
