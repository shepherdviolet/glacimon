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

package com.github.shepherdviolet.glacimon.spring.basic.autoconfig;

import com.github.shepherdviolet.glacimon.spring.TestApplication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 自动配置兼容性冒烟测试: 验证 AutoConfiguration.imports 注册、条件注解、Servlet 双命名空间适配在
 * 当前测试运行版本(默认目标为 Spring Boot 4.2.1)下可正常生效
 */
@SpringBootTest(
        classes = TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@ExtendWith(SpringExtension.class)
public class GlacispringCommonAutoConfigTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    public void autoConfigurationBeansLoaded() {
        assertNotNull(applicationContext.getBean("glacispring.common.glacispringCommonProperties"));
        // 测试classpath同时存在 javax.servlet 与 jakarta.servlet, 两套适配配置应分别注册(互不冲突)
        assertNotNull(applicationContext.getBean("glacispring.common.glacispringServletContextListener"));
        assertNotNull(applicationContext.getBean("glacispring.common.glacispringJakartaServletContextListener"));
    }

}
