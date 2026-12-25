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

import java.util.HashSet;
import java.util.Set;

/**
 * <p>占位符替换工具(纯 Java, 不依赖 Spring)</p>
 *
 * <p>背景: 原先 SequenceFormatter / StringPlaceHolderUtils 直接使用
 * {@code org.springframework.util.PropertyPlaceholderHelper}. Spring Framework 7 移除了
 * {@code PropertyPlaceholderHelper(String, String, String, boolean)} 构造器(改为 5 参构造,
 * 且旧 4 参构造字节码在 Spring 7 上运行会抛 NoSuchMethodError), 导致按 Spring 5.3 编译的代码
 * 无法在 Spring 7 运行. 为了同时兼容 Spring 5.3 - 7.x(以及脱离 Spring 使用), 这里内置一份
 * 等价的轻量实现, 语义对齐原 Spring {@code PropertyPlaceholderHelper}:</p>
 *
 * <ul>
 *     <li>支持占位符前缀/后缀, 值分隔符(如 {@code :} 默认值), 嵌套占位符;</li>
 *     <li>支持递归解析占位符名称、默认值及解析结果中的占位符;</li>
 *     <li>{@code ignoreUnresolvablePlaceholders=true} 时无法解析的占位符原样保留,
 *     为 false 时抛 {@link IllegalArgumentException};</li>
 *     <li>检测循环引用(直接递归替换时的常见问题).</li>
 * </ul>
 */
public final class PlaceholderReplacementUtils {

    public interface PlaceholderResolver {

        /**
         * @param placeholderName 占位符名称(不含前缀/后缀, 已解析其内部嵌套占位符)
         * @return 替换值, null 表示无法解析
         */
        String resolvePlaceholder(String placeholderName);

    }

    private PlaceholderReplacementUtils() {
    }

    public static String replacePlaceholders(
            String value,
            String placeholderPrefix,
            String placeholderSuffix,
            String valueSeparator,
            boolean ignoreUnresolvablePlaceholders,
            PlaceholderResolver placeholderResolver) {
        if (value == null) {
            return null;
        }
        if (placeholderPrefix == null || placeholderPrefix.isEmpty()) {
            throw new IllegalArgumentException("placeholderPrefix must not be null or empty");
        }
        if (placeholderSuffix == null || placeholderSuffix.isEmpty()) {
            throw new IllegalArgumentException("placeholderSuffix must not be null or empty");
        }
        if (placeholderResolver == null) {
            throw new IllegalArgumentException("placeholderResolver must not be null");
        }
        return parseStringValue(value, placeholderPrefix, placeholderSuffix, valueSeparator,
                ignoreUnresolvablePlaceholders, placeholderResolver, new HashSet<String>());
    }

    private static String parseStringValue(
            String value,
            String placeholderPrefix,
            String placeholderSuffix,
            String valueSeparator,
            boolean ignoreUnresolvablePlaceholders,
            PlaceholderResolver placeholderResolver,
            Set<String> visitingPlaceholders) {
        if (value == null) {
            return null;
        }

        StringBuilder result = new StringBuilder(value);
        int startIndex = result.indexOf(placeholderPrefix);

        while (startIndex != -1) {
            int endIndex = findPlaceholderEndIndex(result, startIndex, placeholderPrefix, placeholderSuffix);
            if (endIndex == -1) {
                // no matching suffix, keep the rest as-is
                break;
            }

            String originalPlaceholder = result.substring(startIndex + placeholderPrefix.length(), endIndex);

            // resolve nested placeholders inside the placeholder expression, e.g. ${${key}} -> ${mykey}
            String placeholder = parseStringValue(originalPlaceholder, placeholderPrefix, placeholderSuffix,
                    valueSeparator, ignoreUnresolvablePlaceholders, placeholderResolver, visitingPlaceholders);

            String propVal;
            if (valueSeparator != null && valueSeparator.length() > 0 && placeholder.contains(valueSeparator)) {
                int separatorIndex = placeholder.indexOf(valueSeparator);
                String actualPlaceholder = placeholder.substring(0, separatorIndex);
                String defaultValue = placeholder.substring(separatorIndex + valueSeparator.length());
                propVal = resolveAndParse(actualPlaceholder, defaultValue, placeholderPrefix, placeholderSuffix,
                        valueSeparator, ignoreUnresolvablePlaceholders, placeholderResolver,
                        visitingPlaceholders, originalPlaceholder);
            } else {
                propVal = resolveAndParse(placeholder, null, placeholderPrefix, placeholderSuffix,
                        valueSeparator, ignoreUnresolvablePlaceholders, placeholderResolver,
                        visitingPlaceholders, originalPlaceholder);
            }

            if (propVal != null) {
                result.replace(startIndex, endIndex + placeholderSuffix.length(), propVal);
                startIndex = result.indexOf(placeholderPrefix, startIndex + propVal.length());
            } else {
                if (!ignoreUnresolvablePlaceholders) {
                    throw new IllegalArgumentException("Could not resolve placeholder '" + originalPlaceholder +
                            "' in value \"" + value + "\"");
                }
                // keep original placeholder untouched, continue searching after it
                startIndex = result.indexOf(placeholderPrefix, endIndex + placeholderSuffix.length());
            }
        }

        return result.toString();
    }

    /**
     * Resolves the placeholder and recursively parses placeholders in the resolved value (or default value).
     * The placeholder name stays in visitingPlaceholders during the whole recursive parse so that
     * circular references such as a=${a} are detected.
     */
    private static String resolveAndParse(
            String placeholderName,
            String defaultValue,
            String placeholderPrefix,
            String placeholderSuffix,
            String valueSeparator,
            boolean ignoreUnresolvablePlaceholders,
            PlaceholderResolver placeholderResolver,
            Set<String> visitingPlaceholders,
            String originalPlaceholder) {
        if (!visitingPlaceholders.add(placeholderName)) {
            throw new IllegalArgumentException("Circular placeholder reference '" + placeholderName +
                    "' in value \"" + originalPlaceholder + "\"");
        }
        try {
            String propVal = placeholderResolver.resolvePlaceholder(placeholderName);
            if (propVal == null) {
                if (defaultValue == null) {
                    return null;
                }
                // resolve placeholders inside default value, e.g. ${id:${def}}
                return parseStringValue(defaultValue, placeholderPrefix, placeholderSuffix,
                        valueSeparator, ignoreUnresolvablePlaceholders, placeholderResolver, visitingPlaceholders);
            }
            // resolved value may contain placeholders itself, e.g. id=${other}
            return parseStringValue(propVal, placeholderPrefix, placeholderSuffix,
                    valueSeparator, ignoreUnresolvablePlaceholders, placeholderResolver, visitingPlaceholders);
        } finally {
            visitingPlaceholders.remove(placeholderName);
        }
    }

    /**
     * Finds the end index of the placeholder starting at placeholderStartIndex.
     * Nested prefixes are counted so that ${id:${def}} is treated as one placeholder.
     */
    private static int findPlaceholderEndIndex(
            CharSequence buf,
            int placeholderStartIndex,
            String placeholderPrefix,
            String placeholderSuffix) {
        int index = placeholderStartIndex + placeholderPrefix.length();
        int nesting = 0;
        int length = buf.length();
        while (index < length) {
            if (startsWith(buf, placeholderSuffix, index)) {
                if (nesting == 0) {
                    return index;
                }
                nesting--;
                index += placeholderSuffix.length();
            } else if (startsWith(buf, placeholderPrefix, index)) {
                nesting++;
                index += placeholderPrefix.length();
            } else {
                index++;
            }
        }
        return -1;
    }

    private static boolean startsWith(CharSequence buf, String str, int index) {
        int strLength = str.length();
        if (index + strLength > buf.length()) {
            return false;
        }
        for (int i = 0; i < strLength; i++) {
            if (buf.charAt(index + i) != str.charAt(i)) {
                return false;
            }
        }
        return true;
    }

}
