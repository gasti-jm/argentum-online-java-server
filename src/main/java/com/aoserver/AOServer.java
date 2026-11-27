
package com.aoserver;

import com.aoserver.network.nio.NioServer;
import com.aoserver.server.Motd;
import com.aoserver.server.console.Console;
import com.aoserver.utils.Log;

import java.io.IOException;
import java.util.Scanner;

public class AOServer {
    // For test and launch options.
    public static boolean SERVER_DEBUG = false;
    private static NioServer nioServer;
    private Console console;
    public static final Motd serverMotd = Motd.INSTANCE;

    public AOServer() {
        this.console = new Console(new Scanner(System.in));
    }

    public void start() {
        Log.info("===========================================================================");
        Log.info("= Argentum Online - Java Server");
        Log.info("= Version: 13.0x Alkon");
        Log.info("= Running on {} / v{} [{}]",
                System.getProperty("os.name"),
                System.getProperty("os.version"),
                System.getProperty("os.arch"));
        Log.info("= Java version: {}", System.getProperty("java.version"));
        Log.info("===========================================================================\n");

        initComponents();
        initSocket();
    }

    /**
     * Initializing NIO server and own console.
     */
    private void initSocket() {
        nioServer = new NioServer();
        console.start();

        try {
            nioServer.start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Trying to read all data server files.
     */
    private void initComponents() {
        Log.info("Initializing data server...");

        Log.info("Loading MOTD...");
        serverMotd.loadMotd();
    }

    public void setConsole(Console console) {
        this.console = console;
    }

    /**
     * Close NIO server.
     */
    public static void closeServer() {
        if (nioServer != null) {
            nioServer.close();
        }
    }
}
