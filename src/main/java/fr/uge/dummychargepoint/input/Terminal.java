package fr.uge.dummychargepoint.input;

import fr.uge.dummychargepoint.socket.MessageSender;

import java.util.Objects;
import java.util.Scanner;
import java.util.logging.Logger;

public class Terminal {

  private final MessageSender messageSender;

  public Terminal(MessageSender messageSender) {
    this.messageSender = Objects.requireNonNull(messageSender);
  }

  public void run() {
    try (var scanner = new Scanner(System.in)) {
      while (scanner.hasNextLine() && !Thread.interrupted()) {
        var message = scanner.nextLine();
        messageSender.sendMessage(message);
      }
    }
  }
}
