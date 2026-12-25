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

import org.springframework.aop.TargetSource;
import org.springframework.aop.framework.Advised;
import org.springframework.aop.framework.AopContext;
import org.springframework.aop.support.AopUtils;

/**
 * <p>Spring AOP 工具</p>
 *
 * <p>依赖: org.springframework:spring-aop</p>
 *
 * <p>Spring AOP有两种代理方式, 默认是JDK Dynamic, 可以选用CGLIB, 设置方法为:</p>
 * <p><code>@EnableAspectJAutoProxy(proxyTargetClass = true)</code></p>
 * <p><code>@EnableTransactionManagement(proxyTargetClass = true)</code></p>
 *
 * @author shepherdviolet
 */
public class SpringAopUtils {

    /**
     * 判断一个对象是否是Spring AOP代理对象, 其他方式产生的代理无法用这个判断
     *
     * 依赖: org.springframework:spring-aop
     */
    public static boolean isAopProxy(Object proxy){
        return AopUtils.isAopProxy(proxy);
    }

    /**
     * 判断一个对象是否是基于JDK动态代理的Spring AOP代理对象, 其他方式产生的代理无法用这个判断
     *
     * 依赖: org.springframework:spring-aop
     */
    public static boolean isJdkProxy(Object proxy){
        return AopUtils.isJdkDynamicProxy(proxy);
    }

    /**
     * 判断一个对象是否是基于CGLIB代理的Spring AOP代理对象, 其他方式产生的代理无法用这个判断
     *
     * 依赖: org.springframework:spring-aop
     */
    public static boolean isCglibProxy(Object proxy){
        return AopUtils.isCglibProxy(proxy);
    }

    /**
     * 在被AOP代理的方法中, 获取代理实例. 用于代理类内部方法间调用.
     *
     * 注意: 必须设置AOP代理方式为CGLIB: @EnableAspectJAutoProxy(proxyTargetClass = true) 和 @EnableTransactionManagement(proxyTargetClass = true)
     * 依赖: org.springframework:spring-aop
     */
    public static <T> T getCurrentProxy(){
        return (T) AopContext.currentProxy();
    }

    /**
     * 从Spring AOP代理对象中获取被代理的对象
     *
     * 依赖: org.springframework:spring-aop
     *
     * @param proxy Spring AOP代理对象(未指定哪种方式)
     * @throws ProxyTypeNotMatchException 不是Spring AOP代理对象
     * @throws ProxyTargetGetException 被代理对象获取失败
     */
    public static <T> T getProxyTarget(Object proxy) throws ProxyTypeNotMatchException, ProxyTargetGetException {
        if (proxy == null) {
            throw new ProxyTypeNotMatchException("Can not get proxy target from null");
        }
        if (!isAopProxy(proxy)) {
            throw new ProxyTypeNotMatchException("Object " + proxy.getClass().getName() + " is not an AOP proxy instance");
        }
        if (isCglibProxy(proxy)) {
            return getTargetFromAdvised(proxy);
        }
        if (isJdkProxy(proxy)) {
            return getTargetFromAdvised(proxy);
        }
        throw new ProxyTypeNotMatchException("Object " + proxy.getClass().getName() + " is not a JDK Dynamic or CGLIB proxy instance");
    }

    /**
     * 从Spring AOP CGLIB代理对象中获取被代理的对象
     *
     * 前提: AOP代理方式为CGLIB: 设置了@EnableAspectJAutoProxy(proxyTargetClass = true) @EnableTransactionManagement(proxyTargetClass = true)
     * 依赖: org.springframework:spring-aop
     *
     * @param proxy Spring AOP CGLIB代理对象
     * @throws ProxyTypeNotMatchException 不是Spring AOP CGLIB代理对象
     * @throws ProxyTargetGetException 被代理对象获取失败
     */
    public static <T> T getCglibProxyTarget(Object proxy) throws ProxyTypeNotMatchException, ProxyTargetGetException {
        if (proxy == null) {
            throw new ProxyTypeNotMatchException("Can not get proxy target from null");
        }
        if (!isAopProxy(proxy)) {
            throw new ProxyTypeNotMatchException("Object " + proxy.getClass().getName() + " is not an AOP proxy instance");
        }
        if (!isCglibProxy(proxy)) {
            throw new ProxyTypeNotMatchException("Object " + proxy.getClass().getName() + " is not a CGLIB proxy instance");
        }
        return getTargetFromAdvised(proxy);
    }

    /**
     * 通过 Spring 公共接口 Advised 获取目标对象.
     * Spring 的 JDK Dynamic / CGLIB 代理都实现了 Advised, 不要反射代理内部字段:
     * JDK17+ 下反射 Proxy#h 会因模块强封装抛 InaccessibleObjectException, 且字段名并非 Spring 稳定契约.
     */
    private static <T> T getTargetFromAdvised(Object proxy) throws ProxyTargetGetException {
        try {
            if (!(proxy instanceof Advised)) {
                throw new ProxyTypeNotMatchException("Object " + proxy.getClass().getName() + " is not an Advised proxy instance");
            }
            TargetSource targetSource = ((Advised) proxy).getTargetSource();
            if (targetSource == null) {
                throw new IllegalStateException("TargetSource is null");
            }
            return (T) targetSource.getTarget();
        } catch (Throwable t) {
            throw new ProxyTargetGetException("Failed to get target instance of AOP proxy " + proxy.getClass().getName() + ", cause: " + t, t);
        }
    }

    /**
     * 从Spring AOP JDK Dynamic代理对象中获取被代理的对象
     *
     * 前提: AOP代理方式为默认: 未设置或设置了@EnableAspectJAutoProxy(proxyTargetClass = false) @EnableTransactionManagement(proxyTargetClass = false)
     * 依赖: org.springframework:spring-aop
     *
     * @param proxy Spring AOP JDK Dynamic代理对象
     * @throws ProxyTypeNotMatchException 不是Spring AOP JDK Dynamic代理对象
     * @throws ProxyTargetGetException 被代理对象获取失败
     */
    public static <T> T getJdkProxyTarget(Object proxy) throws ProxyTypeNotMatchException, ProxyTargetGetException {
        if (proxy == null) {
            throw new ProxyTypeNotMatchException("Can not get proxy target from null");
        }
        if (!isAopProxy(proxy)) {
            throw new ProxyTypeNotMatchException("Object " + proxy.getClass().getName() + " is not an AOP proxy instance");
        }
        if (!isJdkProxy(proxy)) {
            throw new ProxyTypeNotMatchException("Object " + proxy.getClass().getName() + " is not a JDK dynamic proxy instance");
        }
        return getTargetFromAdvised(proxy);
    }

    public static class ProxyTypeNotMatchException extends Exception {

        private static final long serialVersionUID = -3447138652839061521L;

        public ProxyTypeNotMatchException(String message) {
            super(message);
        }

    }

    public static class ProxyTargetGetException extends Exception {

        private static final long serialVersionUID = -3447138652839061521L;

        public ProxyTargetGetException(String message, Throwable t) {
            super(message, t);
        }

    }

}
