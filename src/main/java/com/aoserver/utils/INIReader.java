package com.aoserver.utils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class INIReader {
    private String filePath;
    private BufferedReader reader;
    private Map<String, String> options = new HashMap<>();

    public INIReader(String filePath) {
        this.filePath = filePath;

        try {
            reader = new BufferedReader(new FileReader(filePath));

            if (reader == null) {
                throw new IOException("The file " + filePath + " could not be opened.");
            }

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("=");
                if (parts.length == 2) {
                    String option = parts[0].trim();
                    String value = parts[1].trim();
                    options.put(option, value);
                }
            }
        } catch (IOException e) {
            Log.err("The " + filePath + " file was not found or could not be read.");;
        } finally {
            try {
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e) {
                Log.err("Error closing the file {0}.", filePath);
            }
        }
    }


    /**
     * Escribe una opcion con su valor asociado en un objeto {@code BufferedWriter}.
     *
     * @param writer objeto {@code BufferedWriter} que sera utilizado para escribir
     *               la opcion
     * @param option nombre de la opcion
     * @param value  valor de la opcion
     */
    private void write(BufferedWriter writer, String option, Object value) throws IOException {
        writer.write(option + " = " + value);
        writer.newLine();
    }

    /**
     * Devuelve el valor de una opcion especifica leida desde un archivo INI, y luego la transformamos en un tipo de dato.
     * @param option
     * @return valor de la opcion especifica leida desde un archivo INI, o {@code null} si la opcion no existe.
     */
    public String getOption(String option) {
        return options.get(option);
    }

}
