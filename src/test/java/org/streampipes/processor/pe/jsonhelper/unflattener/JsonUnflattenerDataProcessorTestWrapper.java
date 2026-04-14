package org.streampipes.processor.pe.jsonhelper.unflattener;

import java.util.*;

public class JsonUnflattenerDataProcessorTestWrapper extends JsonUnflattenerDataProcessor {

    
    public JsonUnflattenerDataProcessorTestWrapper() {
        super();
        setLevel_separator("__");
        setSuffix_arrays("@@");
    }

    /**
     * Metodo CORRETTO per testare l’unflattener.
     * Riceve direttamente una MAPPA FLAT e restituisce la MAPPA RICOSTRUITA.
     */
    public Map<String,Object> testUnflatten(Map<String,Object> flat) {

        Map<String,Object> filtered = new LinkedHashMap<>();

        for (var entry : flat.entrySet()) {
            filtered.put(entry.getKey(), entry.getValue());
        }

        // 2. Ricostruisci il JSON annidato
        Map<String,Object> rebuilt = unflatten(filtered);

        return rebuilt;
    }

    // ---------------------------------------------
    // SETTERS (used only in testing)
    // ---------------------------------------------

    public void setLevel_separator(String separator) {
        super.setLevel_separator(separator);
    }

    public void setSuffix_arrays(String postfix) {
        super.setSuffix_arrays(postfix);
    }

    // ---------------------------------------------
    // GETTERS (useful in parameterized tests)
    // ---------------------------------------------

    public String getLevel_separator() {
        return super.getLevel_separator();
    }

    public String getSuffix_arrays() {
        return super.getSuffix_arrays();
    }

}