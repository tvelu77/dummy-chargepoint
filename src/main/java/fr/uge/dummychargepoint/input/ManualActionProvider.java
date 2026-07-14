package fr.uge.dummychargepoint.input;

import fr.uge.dummychargepoint.ocpp.ChargePointContext;

import java.util.List;

public interface ManualActionProvider {

  List<ManualAction> availableActions(ChargePointContext context);
}
