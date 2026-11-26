package com.aoserver.network.nio;

import java.util.BitSet;

/**
 * Esta clase se encarga de gestionar el ID que va a ser utilizado para cada cliente que se conecte al servidor
 */
public class ClientIdManager {

    private final BitSet usedIds = new BitSet();

    public synchronized int allocate() {
        int id = usedIds.nextClearBit(0);
        usedIds.set(id);
        return id;
    }

    public synchronized void release(int id) {
        usedIds.clear(id);
    }

}
