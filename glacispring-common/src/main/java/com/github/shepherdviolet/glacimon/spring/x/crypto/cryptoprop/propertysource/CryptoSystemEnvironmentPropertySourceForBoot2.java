/*
 * Copyright (C) 2022-2024 S.Violet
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

import com.github.shepherdviolet.glacimon.spring.x.crypto.cryptoprop.CryptoPropDecryptor;
import org.springframework.boot.origin.Origin;
import org.springframework.boot.origin.OriginLookup;
import org.springframework.boot.origin.SystemEnvironmentOrigin;
import org.springframework.core.env.SystemEnvironmentPropertySource;

/**
 * <p>[Spring属性解密] PropertySource包装类(实现解密逻辑), 适配SpringBoot2.0</p>
 *
 * @author shepherdviolet
 */
public class CryptoSystemEnvironmentPropertySourceForBoot2 extends CryptoSystemEnvironmentPropertySource implements OriginLookup<String> {

    public CryptoSystemEnvironmentPropertySourceForBoot2(SystemEnvironmentPropertySource delegate, CryptoPropDecryptor decryptor) {
        super(delegate, decryptor);
    }

    @SuppressWarnings("unchecked")
    @Override
    public Origin getOrigin(String key) {
        if(getDelegate() instanceof OriginLookup) {
            Origin fromDelegate = ((OriginLookup<String>) getDelegate()).getOrigin(key);
            if (fromDelegate != null) {
                return fromDelegate;
            }
        }

        // 参考jasypt-spring-boot
        String property = resolvePropertyName(key);
        if (super.containsProperty(property)) {
            return new SystemEnvironmentOrigin(property);
        }
        return null;
    }

    /**
     * 保留同名 public 方法以覆盖 Spring Boot 2.x/3.x 的 OriginLookup default 方法.
     * 注意: 不加 @Override, 因为 Spring Boot 4.0+ 已从 OriginLookup 删除 isImmutable()/getPrefix().
     * 方法体通过 OriginLookupCompat 反射委托(不再调用 OriginLookup.super, 避免 Boot4 下 NoSuchMethodError).
     */
    public boolean isImmutable() {
        return OriginLookupCompat.isImmutable(getDelegate());
    }

    /**
     * 同上: 不在编译期依赖 Spring Boot 4 已删除的接口方法.
     */
    public String getPrefix() {
        return OriginLookupCompat.getPrefix(getDelegate());
    }

}