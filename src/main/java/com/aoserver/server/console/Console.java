
package com.aoserver.server.console;

import com.aoserver.AOServer;
import com.aoserver.utils.Log;

import java.util.Scanner;

public class Console extends Thread {

    private boolean running;
    private final Scanner input;
    private String command;

    public Console(Scanner input) {
        this.input = input;
        this.command = "";
        this.running = true;
    }

    @Override
    public void run() {
        // We don't stop while AO Server is running.
        while (running && input.hasNextLine()) {
            this.command = input.nextLine().toUpperCase();

            if (command.startsWith("/")) {
                switch (command) {
                    case "/STOP":
                        Log.warn("Command /stop - Processing...");
                        Log.warn("Disconnecting all users...");

                        AOServer.closeServer();
                        running = false;
                        break;

                    case "/BAN":
                        // Nothing to do...
                        break;

                    default:
                        Log.warn("The command doesn't exist.");
                }
            } else {
                Log.warn("The command doesn't exist.");
            }
        }
    }

    public boolean isRunning() {
        return running;
    }
}
