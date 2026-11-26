
package com.aoserver.network.nio;

import com.aoserver.network.PacketBuffer;
import com.aoserver.network.Protocol;
import com.aoserver.utils.Log;

import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;
import java.util.ArrayDeque;
import java.util.Queue;

public class NioClient {

    private final int id;
    private final SocketChannel channel;
    private final Protocol protocol;

    private SelectionKey key;

    // Buffer utilizado para recibir bytes.
    private final ByteBuffer readBuffer = ByteBuffer.allocate(10240);

    // Cola de buffers pendientes de escritura.
    private final Queue<ByteBuffer> writeQueue = new ArrayDeque<>();

    private boolean connected = true;

    public NioClient(int id, SocketChannel channel) {
        this.id = id;
        this.channel = channel;
        this.protocol = new Protocol();
    }

    public void setKey(SelectionKey key) {
        this.key = key;
    }

    public int getId() {
        return id;
    }

    public void read() throws IOException {
        int bytesRead = channel.read(readBuffer);

        if (bytesRead == -1) {
            throw new EOFException("Client disconnected");
        }

        if (bytesRead == 0) {
            return;
        }

        // Preparar el buffer para lectura.
        readBuffer.flip();

        byte[] receivedData = new byte[readBuffer.remaining()];
        readBuffer.get(receivedData);

        // Dejar el buffer preparado para recibir más datos.
        readBuffer.compact();

        // Entregar los datos al protocolo.
        protocol.putDataBuffer(receivedData);
        protocol.handleIncomingData();

        // Comprobar si hay datos para enviar.
        send();
    }

    private void send() {
        PacketBuffer outgoingData = protocol.getOutgoingData();

        if (outgoingData.getLength() <= 0) {
            return;
        }

        byte[] data = outgoingData.readBytes();

        writeQueue.add(ByteBuffer.wrap(data));

        // Solicitar al selector que notifique cuando se pueda escribir.
        key.interestOps(key.interestOps() | SelectionKey.OP_WRITE);
    }

    public void write() throws IOException {

        while (!writeQueue.isEmpty()) {

            ByteBuffer buffer = writeQueue.peek();

            channel.write(buffer);

            // Si todavía quedan bytes, esperar al próximo evento OP_WRITE.
            if (buffer.hasRemaining()) {
                return;
            }

            writeQueue.poll();
        }

        // Ya no hay datos pendientes.
        key.interestOps(key.interestOps() & ~SelectionKey.OP_WRITE);
    }

    public void disconnect() {

        if (!connected) {
            return;
        }

        connected = false;

        Log.debug("Client #{} disconnected.", id);

        if (key != null) {
            key.cancel();
        }

        try {
            channel.close();
        } catch (IOException e) {
            Log.err("Failed to close client #{}: {}", id, e.getMessage());
        }
    }

    public boolean isConnected() {
        return connected;
    }
}
