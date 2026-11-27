package com.aoserver.server;


import com.aoserver.utils.INIReader;
import com.aoserver.utils.Log;

import java.util.ArrayList;
import java.util.List;

public enum Motd {
    INSTANCE;

    private int maxLines;

    class MotdInfo {
        String text;
    }

    private List<MotdInfo> dataLines;

    Motd() {
        this.maxLines = 0;
        this.dataLines = new ArrayList<>();
    }

    public void loadMotd() {
        var fileMotd = new INIReader("data/dats/motd.ini");
        this.maxLines = Integer.parseInt(fileMotd.getOption("NumLines"));
        Log.debug("Loading MOTD with " + this.maxLines + " lines.");

        for (int i = 1; i <= this.maxLines; i++) {
            var line = new MotdInfo();
            line.text = fileMotd.getOption("Line" + i);
            Log.debug("Loaded MOTD line " + i + ": " + line.text);
            this.dataLines.add(line);
        }
    }


}
