package org.streampipes.processor.pe.jsonhelper.flattener;

import java.util.*;


public class JsonFlattenerDataProcessorTestWrapper extends JsonFlattenerDataProcessor {

    public JsonFlattenerDataProcessorTestWrapper() {
        super();
        setLevel_separator("__");
        setSuffix_arrays("@@");
    }

    public void testFlatten(String prefix, Object value, Map<String, Object> out) {
        flatten(prefix, value, out);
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