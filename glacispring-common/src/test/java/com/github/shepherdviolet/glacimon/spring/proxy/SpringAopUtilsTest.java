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

package com.github.shepherdviolet.glacimon.spring.proxy;

import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JDK17 兼容性回归: 通过 Spring 公共接口 Advised 获取代理目标, 不反射 Proxy#h / CGLIB 内部字段
 */
public class SpringAopUtilsTest {

    public interface Greeting {
        String hello();
    }

    public static class GreetingImpl implements Greeting {
        @Override
        public String hello() {
            return "hello";
        }
    }

    public static class GreetingService {
        public String hello() {
            return "service-hello";
        }
    }

    @Test
    public void jdkProxyTarget() throws Exception {
        ProxyFactory proxyFactory = new ProxyFactory(new GreetingImpl());
        proxyFactory.setProxyTargetClass(false);
        Object proxy = proxyFactory.getProxy();

        assertTrue(SpringAopUtils.isAopProxy(proxy));
        assertTrue(SpringAopUtils.isJdkProxy(proxy));

        Object target = SpringAopUtils.getProxyTarget(proxy);
        assertNotNull(target);
        assertTrue(target instanceof GreetingImpl);
        assertEquals("hello", ((Greeting) target).hello());

        Object jdkTarget = SpringAopUtils.getJdkProxyTarget(proxy);
        assertEquals("hello", ((Greeting) jdkTarget).hello());

        assertThrows(SpringAopUtils.ProxyTypeNotMatchException.class,
                () -> SpringAopUtils.getCglibProxyTarget(proxy));
    }

    @Test
    public void cglibProxyTarget() throws Exception {
        ProxyFactory proxyFactory = new ProxyFactory(new GreetingService());
        proxyFactory.setProxyTargetClass(true);
        Object proxy = proxyFactory.getProxy();

        assertTrue(SpringAopUtils.isAopProxy(proxy));
        assertTrue(SpringAopUtils.isCglibProxy(proxy));

        Object target = SpringAopUtils.getProxyTarget(proxy);
        assertNotNull(target);
        assertTrue(target instanceof GreetingService);
        assertEquals("service-hello", ((GreetingService) target).hello());

        Object cglibTarget = SpringAopUtils.getCglibProxyTarget(proxy);
        assertEquals("service-hello", ((GreetingService) cglibTarget).hello());

        assertThrows(SpringAopUtils.ProxyTypeNotMatchException.class,
                () -> SpringAopUtils.getJdkProxyTarget(proxy));
    }

    @Test
    public void nonProxyRejected() {
        assertThrows(SpringAopUtils.ProxyTypeNotMatchException.class,
                () -> SpringAopUtils.getProxyTarget(new Object()));
        assertThrows(SpringAopUtils.ProxyTypeNotMatchException.class,
                () -> SpringAopUtils.getProxyTarget(null));
    }

}
