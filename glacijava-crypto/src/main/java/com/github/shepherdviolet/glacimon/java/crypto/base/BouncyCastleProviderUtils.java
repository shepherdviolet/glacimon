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

package com.github.shepherdviolet.glacimon.java.crypto.base;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.security.Security;

public class BouncyCastleProviderUtils {

    /**
     * Allow modification of BC's name under special circumstances, e.g. sm-crypto-allinone
     *
     * <p>[JDK17 compatibility note - 2026-12-25]</p>
     * <p>原实现在 PROVIDER_NAME 与 BouncyCastleProvider 默认名不同时, 反射修改
     * java.security.Provider#name 来实现自定义 provider 名. JDK 17+ 默认强封装下该反射会抛出
     * InaccessibleObjectException(module java.base does not "opens java.security" to unnamed module),
     * 只有添加 JVM 参数 --add-opens java.base/java.security=ALL-UNNAMED 才能工作.
     * 这里移除该反射分支: 默认名称路径不受影响; 若确实需要自定义名称, 请使用方自行添加上述
     * --add-opens 参数并实现改名逻辑(或使用 BC 官方支持的方式).</p>
     */
    @SuppressWarnings({"FieldCanBeLocal", "FieldMayBeFinal"})
    private static String PROVIDER_NAME = BouncyCastleProvider.PROVIDER_NAME;

    public synchronized static void installProvider(){
        if (Security.getProvider(PROVIDER_NAME) == null) {
            if (PROVIDER_NAME.equals(BouncyCastleProvider.PROVIDER_NAME)) {
                // add provider normally
                Security.addProvider(new BouncyCastleProvider());
            } else {
                // JDK17+: reflecting Provider#name is not allowed without --add-opens java.base/java.security=ALL-UNNAMED
                throw new UnsupportedOperationException(
                        "BouncyCastleProviderUtils | Custom BouncyCastleProvider name '" + PROVIDER_NAME +
                                "' is not supported on JDK17+ without --add-opens java.base/java.security=ALL-UNNAMED");
            }
        }
    }

    public static String getProviderName() {
        return PROVIDER_NAME;
    }

}
