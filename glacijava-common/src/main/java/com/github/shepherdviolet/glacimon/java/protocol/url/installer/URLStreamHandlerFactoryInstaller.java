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

package com.github.shepherdviolet.glacimon.java.protocol.url.installer;

import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLStreamHandlerFactory;

/**
 * The installer is a general purpose class to install an own
 * {@link URLStreamHandlerFactory} in any environment.
 *
 * <p>[JDK17 compatibility note - 2026-12-25]</p>
 * <p>原实现会在 URL.setURLStreamHandlerFactory(factory) 失败(通常是 JVM 中已经设置过 factory)时,
 * 反射修改 java.net.URL 的 factory/handlers/streamHandlerLock 静态字段, 让 ParentAwareURLStreamHandlerFactory
 * 链接旧的 factory. 该回退路径在 JDK 17+ 默认强封装下会抛出 InaccessibleObjectException
 * (module java.base does not "opens java.net" to unnamed module), 且依赖 JDK 内部字段名.
 * 现改为只使用公开 API: URL.setURLStreamHandlerFactory(factory). 一个 JVM 生命周期内只能成功设置一次,
 * 若已被其他框架(如 Tomcat/自定义协议框架)占用则会失败并给出明确诊断信息, 不再静默降级.
 * 如需恢复原有"覆盖已设置 factory 并链接旧 factory"的能力, 只能由使用方添加 JVM 参数
 * --add-opens java.base/java.net=ALL-UNNAMED 并自行实现反射逻辑.</p>
 *
 * @author  http://svn.apache.org/repos/asf/commons/sandbox/jnet/trunk/src/main/java/org/apache/commons/jnet
 *
 * Enhanced:
 * 1.Set synchronized
 * 2.Clear handlers when install
 *
 * @author shepherdviolet
 */
public class URLStreamHandlerFactoryInstaller {

    /**
     * Set the url stream handler factory.
     *
     * <p>Each JVM allows URL.setURLStreamHandlerFactory to be called at most once.
     * If a factory has already been installed, an IllegalStateException with a diagnostic
     * message is thrown (JDK17+ strong encapsulation makes the old reflective fallback
     * unavailable).</p>
     *
     * @param factory factory
     */
    public static void setURLStreamHandlerFactory(URLStreamHandlerFactory factory) {
        if (factory == null) {
            throw new IllegalArgumentException("URLStreamHandlerFactory is null");
        }
        try {
            URL.setURLStreamHandlerFactory(factory);
        } catch (Error err) {
            // JDK17+: cannot reflect into java.net.URL without --add-opens java.base/java.net=ALL-UNNAMED
            throw new IllegalStateException(
                    "Unable to install URLStreamHandlerFactory via URL.setURLStreamHandlerFactory, " +
                            "a factory may have already been installed in this JVM. " +
                            "(JDK17+ strong encapsulation disables the old reflective fallback; " +
                            "if you really need to override it, add JVM option " +
                            "--add-opens java.base/java.net=ALL-UNNAMED and implement the fallback yourself.) " +
                            "factory=" + factory,
                    err);
        }
    }

    /**
     * Determine if the protocol is installed
     * @param protocol protocol name
     * @return true: installed false: not installed
     */
    public static boolean isProtocolInstalled(String protocol) {
        try {
            new URL(protocol + ":test");
        } catch (MalformedURLException e) {
            if (e.getMessage() != null && e.getMessage().startsWith("unknown protocol")) {
                return false;
            }
        }
        return true;
    }

}
