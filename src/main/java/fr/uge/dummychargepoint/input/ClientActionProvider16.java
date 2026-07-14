package fr.uge.dummychargepoint.input;

import fr.uge.dummychargepoint.ocpp.ChargePointContext;
import fr.uge.dummychargepoint.ocpp.ChargePointState;
import fr.uge.dummychargepoint.ocpp.ocpp16.BootNotificationRequest;
import fr.uge.dummychargepoint.ocpp.ocpp16.FirmwareStatusNotificationRequest;
import fr.uge.dummychargepoint.ocpp.ocpp16.data.FirmwareStatus;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class ClientActionProvider16 implements ManualActionProvider {

  private static final Set<ChargePointState> BOOT_NOTIFICATION_STATES =
    EnumSet.of(ChargePointState.CONNECTED, ChargePointState.PENDING, ChargePointState.REJECTED);

  private final String vendor;
  private final String model;
  private final String serialNumber;
  private final String boxSerialNumber;
  private final String firmwareVersion;

  public ClientActionProvider16(String vendor, String model, String serialNumber,
                                String boxSerialNumber, String firmwareVersion) {
    this.vendor = vendor;
    this.model = model;
    this.serialNumber = serialNumber;
    this.boxSerialNumber = boxSerialNumber;
    this.firmwareVersion = firmwareVersion;
  }

  @Override
  public List<ManualAction> availableActions(ChargePointContext context) {
    var actions = new ArrayList<ManualAction>();

    if (BOOT_NOTIFICATION_STATES.contains(context.state())) {
      actions.add(ManualAction.noParam("Send BootNotification", this::buildBootNotification));
      return actions;
    }

    if (context.state() == ChargePointState.REGISTERED) {
      for (var status : FirmwareStatus.values()) {
        actions.add(ManualAction.noParam(
          "Send FirmwareStatusNotification (" + status + ")",
          () -> new FirmwareStatusNotificationRequest(status)));
      }
    }

    return actions;
  }

  private BootNotificationRequest buildBootNotification() {
    return new BootNotificationRequest(vendor, model, serialNumber, boxSerialNumber, firmwareVersion);
  }
}
