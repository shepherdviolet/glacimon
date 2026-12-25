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

package com.github.shepherdviolet.glacimon.spring.x.crypto.cryptoprop.propertysource;

import org.springframework.boot.origin.OriginLookup;

import java.lang.reflect.Method;

/**
 * <p>OriginLookup 兼容工具</p>
 *
 * <p>背景: Spring Boot 2.x/3.x 的 {@link OriginLookup} 定义了 default 方法
 * {@code isImmutable()} 与 {@code getPrefix()}; Spring Boot 4.0 起删除了这两个方法,
 * 只保留 {@code getOrigin(K)}. 为了让同一份字节码同时兼容 Boot 2.7-3.x 与 Boot 4.x:</p>
 * <ul>
 *     <li>*ForBoot2 系列类不再用 @Override 声明这两个方法(避免 Boot4 编译失败), 但保留同名 public 方法,
 *     在 Boot 2/3 上仍然覆盖接口 default 方法, 行为与原先一致;</li>
 *     <li>方法体不再调用 OriginLookup.super.xxx() (Boot4 运行期不存在该接口方法, 会 NoSuchMethodError),
 *     改为通过反射调用 delegate 上同名方法, 方法不存在或调用失败时回落到 Boot 默认值(true / null).</li>
 * </ul>
 */
final class OriginLookupCompat {

    private static final Method IS_IMMUTABLE_METHOD = findMethod("isImmutable");
    private static final Method GET_PREFIX_METHOD = findMethod("getPrefix");

    private OriginLookupCompat() {
    }

    private static Method findMethod(String name) {
        try {
            return OriginLookup.class.getMethod(name);
        } catch (Throwable ignore) {
            // Spring Boot 4+: method removed from OriginLookup
            return null;
        }
    }

    static boolean isImmutable(Object delegate) {
        if (delegate instanceof OriginLookup && IS_IMMUTABLE_METHOD != null) {
            try {
                Object result = IS_IMMUTABLE_METHOD.invoke(delegate);
                if (result instanceof Boolean) {
                    return (Boolean) result;
                }
            } catch (Throwable ignore) {
                // fall through to default
            }
        }
        // same default value as OriginLookup#isImmutable in Spring Boot 2.x/3.x
        return true;
    }

    static String getPrefix(Object delegate) {
        if (delegate instanceof OriginLookup && GET_PREFIX_METHOD != null) {
            try {
                Object result = GET_PREFIX_METHOD.invoke(delegate);
                return result != null ? result.toString() : null;
            } catch (Throwable ignore) {
                // fall through to default
            }
        }
        // same default value as OriginLookup#getPrefix in Spring Boot 2.x/3.x
        return null;
    }

}
