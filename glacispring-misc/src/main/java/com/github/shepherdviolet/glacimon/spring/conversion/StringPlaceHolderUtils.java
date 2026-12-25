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

import com.github.shepherdviolet.glacimon.spring.conversion.PlaceholderReplacementUtils;

import java.util.Map;

/**
 * 字符串占位符处理工具, 依赖spring-core
 *
 * @author shepherdviolet
 */
public class StringPlaceHolderUtils {

    /**
     * 处理字符串中的标准占位符, 例如: no-${id:0} -> no-1.
     * 原先使用 Spring 的 PropertyPlaceholderHelper, 因 Spring Framework 7 移除其旧构造器
     * (按 Spring 5.3 编译的字节码在 Spring 7 上会抛 NoSuchMethodError), 改为使用内置纯 Java 实现,
     * 语义与原实现保持一致.
     * @param string 待处理的字符串
     * @param properties 参数, 用参数中的值替换字符串中的占位符
     * @return 处理后的字符串, 遇到无法处理的占位符时, 会保留原样返回
     */
    public static String replaceStandardly(String string, Map<String, String> properties){
        return PlaceholderReplacementUtils.replacePlaceholders(string, "${", "}", ":", true,
                new PlaceholderReplacementUtils.PlaceholderResolver() {
                    @Override
                    public String resolvePlaceholder(String placeholderName) {
                        return properties.get(placeholderName);
                    }
                });
    }

}
