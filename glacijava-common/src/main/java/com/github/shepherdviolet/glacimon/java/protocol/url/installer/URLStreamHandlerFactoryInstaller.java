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

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLStreamHandler;
import java.net.URLStreamHandlerFactory;
import java.util.Hashtable;

/**
 * The installer is a general purpose class to install an own
 * {@link URLStreamHandlerFactory} in any environment.
 *
 * @author  http://svn.apache.org/repos/asf/commons/sandbox/jnet/trunk/src/main/java/org/apache/commons/jnet
 *
 * Enhanced:
 * 1.Set synchronized
 * 2.Clear handlers when install
 *
 * @author shepherdviolet
 * @deprecated JDK 17+ 默认强封装下, 本类的"覆盖已设置 factory"能力不能直接使用.
 * 首次调用 {@link URL#setURLStreamHandlerFactory(URLStreamHandlerFactory)} 无需额外参数;
 * 若 JVM 中已经设置过 factory, 原实现会反射修改 {@code java.net.URL} 的
 * factory/handlers/streamHandlerLock 静态字段并链接旧 factory, 该反射在 JDK 17+ 会抛出
 * {@code InaccessibleObjectException}(module java.base does not "opens java.net" to unnamed module).
 * 如确需恢复原完整能力, 请为 JVM 添加启动参数:
 * <pre>--add-opens java.base/java.net=ALL-UNNAMED</pre>
 * 添加后原功能可正常工作. 但该方案依赖 JDK 内部字段名, 后续 JDK 版本可能失效.
 * 新代码请勿使用, 建议改用标准 URL 协议处理器注册方式或避免全局替换 URLStreamHandlerFactory.
 */
@Deprecated
public class URLStreamHandlerFactoryInstaller {

    /**
     * Set the url stream handler factory.
     *
     * @param factory factory
     * @deprecated JDK 17+ 若需覆盖 JVM 中已设置的 factory, 需添加 JVM 参数
     * {@code --add-opens java.base/java.net=ALL-UNNAMED}.
     */
    @Deprecated
    @SuppressWarnings({"unchecked", "SynchronizationOnLocalVariableOrMethodParameter"})
    public static void setURLStreamHandlerFactory(URLStreamHandlerFactory factory) {
        if (factory == null) {
            throw new IllegalArgumentException("URLStreamHandlerFactory is null");
        }

        try {

            // if we can set the factory, its the first!

            URL.setURLStreamHandlerFactory(factory);

        } catch (Error err) {

            // let's use reflection to get the field holding the factory
            try {
                final Field[] fields = URL.class.getDeclaredFields();
                Field factoryField = null;
                Field handlersField = null;
                Field streamHandlerLockField = null;

                // get required fields
                for (final Field current : fields) {
                    // JDK11 needs to determine whether the field is not final
                    if (Modifier.isStatic(current.getModifiers()) && !Modifier.isFinal(current.getModifiers()) && current.getType().equals(URLStreamHandlerFactory.class)) {
                        factoryField = current;
                        factoryField.setAccessible(true);
                    } else if (Modifier.isStatic(current.getModifiers()) && current.getType().equals(Hashtable.class)) {
                        handlersField = current;
                        handlersField.setAccessible(true);
                    } else if (Modifier.isStatic(current.getModifiers()) && current.getType().equals(Object.class)) {
                        streamHandlerLockField = current;
                        streamHandlerLockField.setAccessible(true);
                    }
                }

                // check
                if ( factoryField == null ) {
                    throw new RuntimeException("Unable to detect static field in the URL class for the URLStreamHandlerFactory (factory). Please report this error together with your exact environment to the Apache Excalibur project.");
                }
                if ( handlersField == null ) {
                    throw new RuntimeException("Unable to detect static field in the URL class for the Hashtable<String,URLStreamHandler> (handlers). Please report this error together with your exact environment to the Apache Excalibur project.");
                }
                if ( streamHandlerLockField == null ) {
                    throw new RuntimeException("Unable to detect static field in the URL class for the Object (streamHandlerLock). Please report this error together with your exact environment to the Apache Excalibur project.");
                }

                // get synchronized lock
                Object streamHandlerLock;
                try {
                    streamHandlerLock = streamHandlerLockField.get(null);
                } catch (Throwable e) {
                    throw new RuntimeException("Unable to set url stream handler factory " + factory + ", get streamHandlerLockField failed", e);
                }
                if (streamHandlerLock == null) {
                    throw new RuntimeException("Unable to set url stream handler factory " + factory + ", get streamHandlerLockField returns null");
                }

                synchronized (streamHandlerLock) {

                    try {
                        URLStreamHandlerFactory oldFactory = (URLStreamHandlerFactory) factoryField.get(null);
                        if (factory instanceof ParentAwareURLStreamHandlerFactory) {
                            ((ParentAwareURLStreamHandlerFactory) factory).setParentFactory(oldFactory);
                        }
                        factoryField.set(null, factory);
                    } catch (Throwable e) {
                        throw new RuntimeException("Unable to set url stream handler factory " + factory + ", replace factory failed", e);
                    }

                    try {
                        Hashtable<String,URLStreamHandler> handlers = (Hashtable<String, URLStreamHandler>) handlersField.get(null);
                        handlers.clear();
                    } catch (Throwable e) {
                        throw new RuntimeException("Unable to set url stream handler factory " + factory + ", clear handlers (cache) failed", e);
                    }

                }
            } catch (RuntimeException e) {
                // JDK17+: reflective fallback into java.net.URL requires --add-opens java.base/java.net=ALL-UNNAMED
                throw new RuntimeException("Unable to install URLStreamHandlerFactory (a factory may have already been installed " +
                        "in this JVM). On JDK 17+ the reflective fallback requires JVM option: " +
                        "--add-opens java.base/java.net=ALL-UNNAMED. Origin cause: " + e.getMessage(), e);
            }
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
