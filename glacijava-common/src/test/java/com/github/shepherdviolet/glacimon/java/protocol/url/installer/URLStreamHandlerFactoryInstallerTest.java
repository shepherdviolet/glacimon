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

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JDK17 兼容性回归: 不再反射 java.net.URL 内部字段, 公开 API 路径与诊断信息符合预期
 */
public class URLStreamHandlerFactoryInstallerTest {

    @Test
    public void isProtocolInstalled() {
        assertTrue(URLStreamHandlerFactoryInstaller.isProtocolInstalled("http"));
        assertTrue(URLStreamHandlerFactoryInstaller.isProtocolInstalled("https"));
        assertFalse(URLStreamHandlerFactoryInstaller.isProtocolInstalled("glacimon-unknown-" + System.nanoTime()));
    }

    @Test
    public void nullFactoryRejectedWithClearMessage() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> URLStreamHandlerFactoryInstaller.setURLStreamHandlerFactory(null));
        assertTrue(e.getMessage().contains("null"));
    }

}
