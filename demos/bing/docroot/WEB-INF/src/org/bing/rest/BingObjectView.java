/*
 * Copyright 2011-2017 Joonas Keturi
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.bing.rest;

import org.vaadin.common.Support;
import org.vaadin.objectview.ObjectView;
import org.vaadin.objectview.ObjectViewEnumerations;

public class BingObjectView extends ObjectView {
    private final static long serialVersionUID = 0L;

    private String applicationId = null;

    public BingObjectView() {
        this.applicationId = getProperties().getProperty(BingObjectView.class.getName() + ".applicationId");
    }

    public Object getObject() {
        return new Bing(this);
    }

    public String getApplicationId() {
        return this.applicationId;
    }
}
