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

package glacimon;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

/**
 * 验证 jasypt-spring-boot 升级到主流版本后在 JDK17 下的加解密可用性
 */
public class ParamEncTest {

    @Test
    public void symmetricRoundTrip() {
        String plain = "glacimon-secret-2026";
        String cipher = ParamEnc.encrypt(plain, "unit-test-password");
        Assertions.assertTrue(cipher.startsWith("ENC(") && cipher.endsWith(")"));
        Assertions.assertNotEquals(plain, cipher);
        Assertions.assertEquals(plain, ParamEnc.decrypt(cipher, "unit-test-password"));
    }

    @Test
    public void emptyAndPlainTextPassThrough() {
        Assertions.assertEquals("", ParamEnc.encrypt("", "pwd"));
        Assertions.assertEquals("plain", ParamEnc.decrypt("plain", "pwd"));
    }

}
