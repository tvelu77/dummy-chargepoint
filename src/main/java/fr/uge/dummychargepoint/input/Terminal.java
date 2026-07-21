package fr.uge.dummychargepoint.input;

import fr.uge.dummychargepoint.ocpp.ocpp16.BootNotificationRequest;
import fr.uge.dummychargepoint.ocpp.ocpp16.ChangeConfigurationRequest;
import fr.uge.dummychargepoint.ocpp.ocpp16.ResetRequest;
import fr.uge.dummychargepoint.ocpp.ocpp16.data.ResetType;
import fr.uge.dummychargepoint.socket.MessageSender;
import fr.uge.dummychargepoint.utils.JsonParser;

import java.util.List;
import java.util.Objects;
import java.util.Scanner;
import java.util.function.Consumer;

public class Terminal {

  private final MessageSender messageSender;

  public Terminal(MessageSender messageSender) {
    this.messageSender = Objects.requireNonNull(messageSender);
  }

  public void run() {
    try (var scanner = new Scanner(System.in)) {
      while (!Thread.interrupted()) {
        List<Consumer<Scanner>> actions = List.of(
          s -> sendBootNotification(),
          this::sendChangeConfiguration,
          s -> sendReset(ResetType.HARD)
        );
        List<String> labels = List.of(
          "Send BootNotification",
          "Send ChangeConfiguration",
          "Send Reset (Hard)"
        );

        for (var i = 0; i < labels.size(); i++) {
          System.out.println((i + 1) + ". " + labels.get(i));
        }
        System.out.print("Choice: ");

        if (!scanner.hasNextLine()) break;
        var choice = Integer.parseInt(scanner.nextLine().trim()) - 1;

        if (choice >= 0 && choice < actions.size()) {
          actions.get(choice).accept(scanner);
        } else {
          System.out.println("Invalid choice.");
        }
      }
    }
  }

  private void sendBootNotification() {
    var request = new BootNotificationRequest("Vendor", "Model", null, null, "1.0");
    var json = JsonParser.objectToJsonString(request);
    messageSender.sendMessage(json);
  }

  private void sendChangeConfiguration(Scanner scanner) {
    System.out.print("Key: ");
    var key = scanner.nextLine();
    System.out.print("Value: ");
    var value = scanner.nextLine();

    var request = new ChangeConfigurationRequest(key, value);
    var json = JsonParser.objectToJsonString(request);
    messageSender.sendMessage(json);
  }

  private void sendReset(ResetType type) {
    var request = new ResetRequest(type);
    var json = JsonParser.objectToJsonString(request);
    messageSender.sendMessage(json);
  }
}
