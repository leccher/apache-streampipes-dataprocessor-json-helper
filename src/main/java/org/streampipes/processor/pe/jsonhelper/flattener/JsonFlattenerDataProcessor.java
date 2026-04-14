/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package org.streampipes.processor.pe.jsonhelper.flattener;

import java.util.*;

import org.apache.streampipes.extensions.api.pe.config.IDataProcessorConfiguration;
import org.apache.streampipes.extensions.api.pe.routing.SpOutputCollector;
import org.apache.streampipes.model.DataProcessorType;
import org.apache.streampipes.model.extensions.ExtensionAssetType;
import org.apache.streampipes.model.runtime.Event;
import org.apache.streampipes.model.runtime.EventFactory;
import org.apache.streampipes.model.staticproperty.FreeTextStaticProperty;
import org.apache.streampipes.model.staticproperty.StaticPropertyGroup;
import org.apache.streampipes.sdk.builder.ProcessingElementBuilder;
import org.apache.streampipes.sdk.builder.StreamRequirementsBuilder;
import org.apache.streampipes.sdk.builder.processor.DataProcessorConfiguration;
import org.apache.streampipes.sdk.helpers.EpRequirements;
import org.apache.streampipes.sdk.helpers.Locales;
import org.apache.streampipes.sdk.helpers.OutputStrategies;
import org.streampipes.processor.pe.jsonhelper.AbstractJsonDataProcessor;

public class JsonFlattenerDataProcessor extends AbstractJsonDataProcessor {


    @Override
    public IDataProcessorConfiguration declareConfig() {
        StaticPropertyGroup group = new StaticPropertyGroup(
                "config",
                "JSON Flattener Config",
                "Configuration for JSON flattening",
                Arrays.asList(
                        new FreeTextStaticProperty(
                                SEP_KEY,
                                "Level separator",
                                "__"),
                        new FreeTextStaticProperty(
                                PREFIX_ARRAYS_KEY,
                                "Prefix for arrays",
                                "@@")));
        return DataProcessorConfiguration.create(
                JsonFlattenerDataProcessor::new,
                ProcessingElementBuilder.create("org.streampipes.processor.pe.jsonhelper.flattener", 0)
                        .withAssets(ExtensionAssetType.DOCUMENTATION, ExtensionAssetType.ICON)
                        .withLocales(Locales.EN)
                        .category(DataProcessorType.TRANSFORM)
                        .requiredStream(StreamRequirementsBuilder
                                .create()
                                .requiredProperty(EpRequirements.anyProperty())
                                .build())
                        .requiredStaticProperty(group)
                        .outputStrategy(OutputStrategies.custom())
                        .build());
    }

    

    @Override
    public void onEvent(Event event, SpOutputCollector collector) {
        Map<String, Object> flat = new LinkedHashMap<>();
        flatten("", event.getRaw(), flat);

        Event output = EventFactory.fromMap(flat);
        collector.collect(output);
    }

    protected void flatten(String prefix,
            Object value,
            Map<String, Object> out) {

        // -------- MAPPA --------
        if (value instanceof Map<?, ?> map) {
            for (var entry : map.entrySet()) {
                String key = entry.getKey().toString();
                Object val = entry.getValue();

                String fullKey = prefix.isEmpty()
                        ? key
                        : prefix + level_separator + key;

                flatten(fullKey, val, out);
            }
            return;
        }

        // -------- LISTA (ARRAY) --------
        if (value instanceof List<?> list) {

            String listPrefix = prefix + suffix_arrays;

            for (int i = 0; i < list.size(); i++) {
                Object element = list.get(i);
                String fullKey = listPrefix + level_separator + i;
                flatten(fullKey, element, out);
            }
            return;
        }

        // -------- VALORE --------
        out.put(prefix, value);
    }
}
