/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.ofbiz.base.util.collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ListResourceBundle;
import java.util.ResourceBundle;

import org.junit.jupiter.api.Test;

public class ResourceBundleMapWrapperTests {

    private static final class TestBundle extends ListResourceBundle {
        private final Object[][] contents;

        TestBundle(ResourceBundle parent, Object[][] contents) {
            this.contents = contents;
            setParent(parent);
        }

        @Override
        protected Object[][] getContents() {
            return contents;
        }
    }

    @Test
    public void internalWrapperContainsKeyChecksParentBundles() {
        ResourceBundle parent = new TestBundle(null, new Object[][] {{"ParentLabel", "parent"}});
        ResourceBundleMapWrapper.InternalRbmWrapper wrapper =
                new ResourceBundleMapWrapper.InternalRbmWrapper(new TestBundle(parent, new Object[][] {{"ChildLabel", "child"}}));
        assertTrue(wrapper.containsKey("ChildLabel"));
        assertTrue(wrapper.containsKey("ParentLabel"));
        assertFalse(wrapper.containsKey("MissingLabel"));
        assertFalse(wrapper.containsKey(null));
    }

    @Test
    public void stackedLookupFallsThroughMissingBundles() {
        ResourceBundleMapWrapper labels = new ResourceBundleMapWrapper(new TestBundle(null, new Object[][] {{"FirstLabel", "first"}}));
        labels.addBottomResourceBundle(new TestBundle(null, new Object[][] {{"CommonNA", "N/A"}}));
        assertTrue(labels.containsKey("CommonNA"));
        assertEquals("N/A", labels.get("CommonNA"));
        assertEquals("first", labels.get("FirstLabel"));
        assertFalse(labels.containsKey("MissingLabel"));
        assertEquals("MissingLabel", labels.get("MissingLabel"));
    }
}
