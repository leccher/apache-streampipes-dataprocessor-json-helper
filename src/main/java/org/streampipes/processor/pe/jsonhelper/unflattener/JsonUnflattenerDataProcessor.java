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

package org.streampipes.processor.pe.jsonhelper.unflattener;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.streampipes.processor.pe.jsonhelper.AbstractJsonDataProcessor;

public class JsonUnflattenerDataProcessor extends AbstractJsonDataProcessor {


  private static final Logger logger = LoggerFactory.getLogger(JsonUnflattenerDataProcessor.class);

  @Override
  public IDataProcessorConfiguration declareConfig() {
    StaticPropertyGroup group = new StaticPropertyGroup(
        "config",
        "JSON Unflattener Config",
        "Configuration for JSON unflattening",
        Arrays.asList(
            new FreeTextStaticProperty(
                SEP_KEY,
                "Level separator",
                "__"),
            new FreeTextStaticProperty(
                PREFIX_ARRAYS_KEY,
                "Prefix arrays",
                "@@")));
    return DataProcessorConfiguration.create(
        JsonUnflattenerDataProcessor::new,
        ProcessingElementBuilder.create("org.streampipes.processor.pe.jsonhelper.unflattener", 0)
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

    Map<String, Object> raw = event.getRaw();
    Object read_value = raw.get(EXTENSION_PREFIX + "-" + SEP_KEY);
    if (read_value != null) {
      level_separator = read_value.toString();
      logger.debug("Read separator from event: '{}'", level_separator);
      raw.remove(EXTENSION_PREFIX + "-" + SEP_KEY);
    }
    read_value = raw.get(EXTENSION_PREFIX + "-" + PREFIX_ARRAYS_KEY);
    if (read_value != null) {
      suffix_arrays = read_value.toString();
      logger.debug("Read postfix from event: '{}'", suffix_arrays);
      raw.remove(EXTENSION_PREFIX + "-" + PREFIX_ARRAYS_KEY);
    }

    Map<String, Object> rebuilt = unflatten(raw);

    collector.collect(EventFactory.fromMap(rebuilt));
  }

  /**
   * This method rebuild structure of flattened map, interpreting keys as paths.
   * It assumes the input has already been validated and that
   * 
   * all root-level paths are consistent with Stream Pipes Event model.
   * 
   * If no admitted struture are passed it rises a PathContextException with
   * detailed information about the first inconsistency found.
   * 
   * @param flat
   * @return rebuilded structure as Map<String,Object> (to comply with SP event
   *         model)
   */
  protected Map<String, Object> unflatten(Map<String, Object> flat) {
    /*
    boolean anyArrayRoot = flat.keySet().stream().anyMatch(k -> k.startsWith(suffix_arrays));

    if (anyArrayRoot) {
      throw new PathContextException(
          "UNFLATTEN",
          "Not compliant to Apche StreamPipes event model: root-level array paths are not allowed (found path: "
              + flat.keySet().stream().filter(k -> k.startsWith(suffix_arrays)).findFirst().orElse("<none>") + ")");
    }
    */

    Map<String, Object> root = new LinkedHashMap<>();

    for (var entry : flat.entrySet()) {
      insert(root, entry.getKey(), entry.getValue());
    }

    return root;
  }

  private void insert(Object root, String flatKey, Object value) {

    String[] parts = flatKey.split(Pattern.quote(level_separator));
    Object node = root;

    String currentPath = "";

    for (int i = 0; i < parts.length; i++) {
      boolean last = (i == parts.length - 1);
      String part = parts[i];

      currentPath = currentPath.isEmpty()
          ? part
          : currentPath + level_separator + part;

      boolean isArrayNode = part.endsWith(suffix_arrays);
      String cleanPart = isArrayNode
          ? part.substring(0,part.length()-suffix_arrays.length())
          : part;

      if (last) {
        putLeaf(node, cleanPart, value, currentPath, root);
        return;
      }

      node = getOrCreateChild(
          node,
          cleanPart,
          isArrayNode,
          currentPath,
          root);
    }
  }

  @SuppressWarnings("unchecked")
  private Object getOrCreateChild(Object current,
      String key,
      boolean isArrayNode,
      String fullPath,
      Object rootSnapshot) {

    if (current instanceof List<?> list) {
      int index;
      try {
        index = Integer.parseInt(key);
      } catch (NumberFormatException e) {
        throw PathContextException.builder()
            .phase("UNFLATTEN")
            .path(fullPath)
            .segment(key)
            .reason("Expected numeric array index")
            .cause(e)
            .snapshot(safeSnapshot(rootSnapshot, 3))
            .build();
      }

      List<Object> l = (List<Object>) list;
      while (l.size() <= index) {
        l.add(null);
      }

      if (l.get(index) == null) {
        l.set(index, new LinkedHashMap<>());
      }

      return l.get(index);
    }

    if (!(current instanceof Map)) {
      throw PathContextException.builder()
          .phase("UNFLATTEN")
          .path(fullPath)
          .segment(key)
          .reason("Expected object but found scalar")
          .snapshot(safeSnapshot(rootSnapshot, 3))
          .build();
    }

    Map<String, Object> map = (Map<String, Object>) current;

    return map.computeIfAbsent(
        key,
        k -> isArrayNode ? new ArrayList<>() : new LinkedHashMap<>());
  }

  @SuppressWarnings("unchecked")
  private void putLeaf(Object current,
      String key,
      Object value,
      String fullPath,
      Object rootSnapshot) {

    if (current instanceof List<?> list) {
      int index;
      try {
        index = Integer.parseInt(key);
      } catch (NumberFormatException e) {
        throw PathContextException.builder()
            .phase("UNFLATTEN")
            .path(fullPath)
            .segment(key)
            .reason("Invalid array index for leaf")
            .cause(e)
            .snapshot(safeSnapshot(rootSnapshot, 3))
            .build();
      }

      List<Object> l = (List<Object>) list;
      while (l.size() <= index) {
        l.add(null);
      }
      l.set(index, value);
      return;
    }

    if (!(current instanceof Map)) {
      throw PathContextException.builder()
          .phase("UNFLATTEN")
          .path(fullPath)
          .segment(key)
          .reason("Cannot assign leaf to non-object node")
          .snapshot(safeSnapshot(rootSnapshot, 3))
          .build();
    }

    ((Map<String, Object>) current).put(key, value);
  }

  protected String safeSnapshot(Object node, int maxDepth) {
    if (maxDepth <= 0 || node == null)
      return "...";

    if (node instanceof Map<?, ?> map) {
      return map.entrySet().stream()
          .limit(5)
          .map(e -> e.getKey() + ":" + safeSnapshot(e.getValue(), maxDepth - 1))
          .collect(Collectors.joining(", ", "{", "}"));
    }

    if (node instanceof List<?> list) {
      return list.stream()
          .limit(5)
          .map(e -> safeSnapshot(e, maxDepth - 1))
          .collect(Collectors.joining(", ", "[", "]"));
    }

    return String.valueOf(node);
  }
}
