package fr.uge.dummychargepoint.input;

import fr.uge.dummychargepoint.ocpp.ChargePointContext;
import fr.uge.dummychargepoint.ocpp.ChargePointState;
import fr.uge.dummychargepoint.ocpp.ocpp16.ChangeConfigurationRequest;
import fr.uge.dummychargepoint.ocpp.ocpp16.ResetRequest;
import fr.uge.dummychargepoint.ocpp.ocpp16.UpdateFirmwareRequest;
import fr.uge.dummychargepoint.ocpp.ocpp16.data.ResetType;

import java.util.ArrayList;
import java.util.List;

public class ServerActionProvider16 implements ManualActionProvider {

  @Override
  public List<ManualAction> availableActions(ChargePointContext context) {
    var actions = new ArrayList<ManualAction>();

    if (context.state() != ChargePointState.REGISTERED) {
      return actions;
    }

    actions.add(new ManualAction(
      "Send ChangeConfiguration",
      List.of("Configuration label", "Value"),
      inputs -> new ChangeConfigurationRequest(inputs.getFirst(), inputs.get(1))));

    for (var type : ResetType.values()) {
      actions.add(ManualAction.noParam(
        "Send Reset (" + type + ")",
        () -> new ResetRequest(type)));
    }

    actions.add(new ManualAction(
      "Send UpdateFirmware",
      List.of("Firmware URL", "Fetching date"),
      inputs -> new UpdateFirmwareRequest(inputs.getFirst(), inputs.get(1))));

    return actions;
  }
}
