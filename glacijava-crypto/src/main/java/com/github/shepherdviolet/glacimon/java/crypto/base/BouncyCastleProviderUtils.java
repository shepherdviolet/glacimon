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

import java.lang.reflect.Field;
import java.security.Provider;
import java.security.Security;

/**
 * <p>BouncyCastle Provider 安装工具</p>
 *
 * @deprecated 常规使用请直接调用 {@code Security.addProvider(new BouncyCastleProvider())}, 不要依赖本类.
 * 本类的默认名称安装路径在 JDK 17+ 无需额外参数; 仅"自定义 provider 名称"(例如 sm-crypto-allinone 通过修改
 * PROVIDER_NAME 定制名称)会反射修改 {@code java.security.Provider#name}, 该反射在 JDK 17+ 默认强封装下会抛出
 * {@code InaccessibleObjectException}(module java.base does not "opens java.security" to unnamed module).
 * 如确需使用自定义名称, 请为 JVM 添加启动参数:
 * <pre>--add-opens java.base/java.security=ALL-UNNAMED</pre>
 * 添加后原功能可正常工作, 但该方案依赖 JDK 内部字段, 后续 JDK 版本可能失效.
 */
@Deprecated
public class BouncyCastleProviderUtils {

    /**
     * Allow modification of BC's name under special circumstances, e.g. sm-crypto-allinone
     */
    @SuppressWarnings({"FieldCanBeLocal", "FieldMayBeFinal"})
    private static String PROVIDER_NAME = BouncyCastleProvider.PROVIDER_NAME;

    /**
     * @deprecated 常规使用请直接调用 {@code Security.addProvider(new BouncyCastleProvider())}.
     * 自定义 provider 名称在 JDK 17+ 需要 JVM 参数 {@code --add-opens java.base/java.security=ALL-UNNAMED}.
     */
    @Deprecated
    public synchronized static void installProvider(){
        if (Security.getProvider(PROVIDER_NAME) == null) {
            if (PROVIDER_NAME.equals(BouncyCastleProvider.PROVIDER_NAME)) {
                // add provider normally
                Security.addProvider(new BouncyCastleProvider());
            } else {
                // add provider with custom name
                try {
                    Provider provider = new BouncyCastleProvider();
                    Field nameField = Provider.class.getDeclaredField("name");
                    nameField.setAccessible(true);
                    nameField.set(provider, PROVIDER_NAME);
                    Security.addProvider(provider);
                } catch (Throwable t) {
                    // 20261223: JDK17+ 反射改 Provider#name 需要 --add-opens java.base/java.security=ALL-UNNAMED
                    throw new RuntimeException("BouncyCastleProviderUtils | Install BouncyCastleProvider failed with custom provider name " +
                            PROVIDER_NAME + ". On JDK 17+ this requires JVM option: " +
                            "--add-opens java.base/java.security=ALL-UNNAMED. Origin cause: " + t, t);
                }
            }
        }
    }

    public static String getProviderName() {
        return PROVIDER_NAME;
    }

}
