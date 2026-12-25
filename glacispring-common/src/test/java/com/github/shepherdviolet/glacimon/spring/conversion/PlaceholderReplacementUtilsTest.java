/*
 * Copyright (C) 2022-2022 S.Violet
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Project GitHub: https://github.com/shepherdviolet/glacimon
 * Email: shepherdviolet@163.com
 */

package com.github.shepherdviolet.glacimon.spring.conversion;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证脱离 Spring PropertyPlaceholderHelper 后的内置实现, 语义需与 Spring 5.3/7 的占位符解析保持一致
 */
public class PlaceholderReplacementUtilsTest {

    private static String replace(String value, boolean ignoreUnresolvable, Map<String, String> props) {
        return PlaceholderReplacementUtils.replacePlaceholders(value, "${", "}", ":", ignoreUnresolvable, props::get);
    }

    @Test
    public void basicAndDefaultValue() {
        Map<String, String> props = new HashMap<>();
        props.put("id", "001");
        assertEquals("prefix-001", replace("prefix-${id}", true, props));
        // 有值时优先取参数值, 无值时回退默认值(与 Spring PropertyPlaceholderHelper 一致)
        assertEquals("prefix-001", replace("prefix-${id:000}", true, props));
        assertEquals("prefix-000", replace("prefix-${missing:000}", true, props));
        assertEquals("prefix-${missing}", replace("prefix-${missing}", true, props));
    }

    @Test
    public void nestedPlaceholders() {
        Map<String, String> props = new HashMap<>();
        props.put("def", "999");
        props.put("key", "mykey");
        props.put("mykey", "123");

        assertEquals("prefix-999", replace("prefix-${id:${def}}", true, props));
        assertEquals("prefix-123", replace("prefix-${${key}}", true, props));
        assertEquals("prefix-fallback", replace("prefix-${missing:${missing2:fallback}}", true, props));

        // resolved value itself contains placeholders
        props.put("id", "id-${def}");
        assertEquals("prefix-id-999", replace("prefix-${id}", true, props));
    }

    @Test
    public void unresolvablePlaceholder() {
        Map<String, String> props = new HashMap<>();
        assertEquals("a-${x}-b", replace("a-${x}-b", true, props));
        assertThrows(IllegalArgumentException.class, () -> replace("a-${x}-b", false, props));
    }

    @Test
    public void circularReferenceDetected() {
        Map<String, String> props = new HashMap<>();
        props.put("a", "${a}");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> replace("${a}", true, props));
        assertTrue(e.getMessage().contains("Circular placeholder reference"));
    }

    @Test
    public void emptyPlaceholder() {
        Map<String, String> props = new HashMap<>();
        props.put("", "empty");
        assertEquals("a-empty-b", replace("a-${}-b", true, props));
    }

}
