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

package org.streampipes.processor.pe.jsonhelper;

import org.apache.streampipes.extensions.api.pe.IStreamPipesDataProcessor;
import org.apache.streampipes.extensions.api.pe.context.EventProcessorRuntimeContext;
import org.apache.streampipes.extensions.api.pe.param.IDataProcessorParameters;
import org.apache.streampipes.extensions.api.pe.routing.SpOutputCollector;

public abstract class AbstractJsonDataProcessor implements IStreamPipesDataProcessor {

    protected static final String EXTENSION_PREFIX = "$sp-dp-json-helper";
    protected static final String SEP_KEY = "level_separator";
    protected static final String PREFIX_ARRAYS_KEY = "prefix_arrays";

    protected String level_separator = "__";
    protected String suffix_arrays = "@@";

    @Override
    public void onPipelineStarted(IDataProcessorParameters params,
            SpOutputCollector collector,
            EventProcessorRuntimeContext runtimeContext) {
        this.level_separator = params.extractor().textParameter(SEP_KEY);
        this.suffix_arrays = params.extractor().textParameter(PREFIX_ARRAYS_KEY);
    }

    @Override
    public void onPipelineStopped() {

    }

    // ---------------------------------------------
    // SETTERS (used only in testing)
    // ---------------------------------------------

    protected void setLevel_separator(String separator) {
        this.level_separator = separator;
    }

    protected void setSuffix_arrays(String value) {
        this.suffix_arrays = value;
    }

    // ---------------------------------------------
    // GETTERS (useful in parameterized tests)
    // ---------------------------------------------

    protected String getLevel_separator() {
        return this.level_separator;
    }

    protected String getSuffix_arrays() {
        return this.suffix_arrays;
    }
}
