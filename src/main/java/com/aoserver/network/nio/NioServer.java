package com.aoserver.network.nio;

import com.aoserver.utils.Log;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class NioServer implements Runnable {

    private static final int PORT = 7666;

    private ServerSocketChannel serverChannel;
    private Selector selector;

    private final ClientIdManager idManager = new ClientIdManager();
    private final Map<Integer, NioClient> clients = new HashMap<>();

    private volatile boolean running;

    public void start() throws IOException {

        selector = Selector.open();

        serverChannel = ServerSocketChannel.open();
        serverChannel.configureBlocking(false);

        serverChannel.bind(new InetSocketAddress(PORT));

        serverChannel.register(
                selector,
                SelectionKey.OP_ACCEPT
        );

        running = true;

        Log.info("NIO Server started on port {}", PORT);

        run();
    }

    @Override
    public void run()  {
        try {
            while (running) {

                selector.select();

                if (!running) {
                    break;
                }

                Iterator<SelectionKey> iterator =
                        selector.selectedKeys().iterator();

                while (iterator.hasNext()) {

                    SelectionKey key = iterator.next();
                    iterator.remove();

                    if (!key.isValid()) {
                        continue;
                    }

                    try {
                        if (key.isAcceptable()) {
                            acceptConnection();
                        }

                        if (key.isReadable()) {
                            NioClient client = (NioClient) key.attachment();
                            client.read();
                        }

                        if (key.isValid() && key.isWritable()) {
                            NioClient client = (NioClient) key.attachment();
                            client.write();
                        }

                    } catch (IOException e) {
                        NioClient client = (NioClient) key.attachment();

                        if (client != null) {
                            disconnectClient(client);
                        }
                    }
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            shutdown();
        }
    }

    private void shutdown() {

        Log.warn("Shutting down NIO server...");

        for (NioClient client : new ArrayList<>(clients.values())) {
            disconnectClient(client);
        }

        try {
            if (serverChannel != null) {
                serverChannel.close();
            }

            if (selector != null && selector.isOpen()) {
                selector.close();
            }

        } catch (IOException e) {
            Log.err("Error closing NIO server: {}", e.getMessage());
        }

        Log.info("NIO Server closed.");
    }

    private void acceptConnection() throws IOException {
        SocketChannel clientChannel = serverChannel.accept();

        if (clientChannel == null) {
            return;
        }

        clientChannel.configureBlocking(false);

        int id = idManager.allocate();

        NioClient client = new NioClient(id, clientChannel);

        SelectionKey clientKey = clientChannel.register(
                selector,
                SelectionKey.OP_READ,
                client
        );

        client.setKey(clientKey);

        clients.put(id, client);

        Log.info("Cliente conectado. ID: {}", id);
    }

    public void close() {
        running = false;

        if (selector != null) {
            selector.wakeup();
        }
    }

    private void disconnectClient(NioClient client) {
        int id = client.getId();

        // Evita liberar dos veces el mismo ID.
        if (clients.remove(id, client)) {
            idManager.release(id);

            client.disconnect();
        }
    }
}