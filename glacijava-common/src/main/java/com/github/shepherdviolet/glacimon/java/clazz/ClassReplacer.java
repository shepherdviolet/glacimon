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

package com.github.shepherdviolet.glacimon.java.clazz;

import javassist.CannotCompileException;
import javassist.ClassPool;

import java.io.IOException;
import java.io.InputStream;

/**
 * <p>[谨慎使用] 依赖: org.javassist:javassist </p>
 * <p>类替换器: 在一个类被加载前, 可以将它的字节码替换为指定的class(文件) </p>
 *
 * <p>用途: 如果你想修改一个JAR包中的一个类的实现, 但是又不想破坏JAR包, 可以用这个办法, 将自己的实现编译好, 在程序启动时,
 * 用这个工具加载一下class, JVM中的这个类就变成你自己的实现了. </p>
 *
 * <p>示例:</p>
 * <p>1.将一个类编译成class文件</p>
 * <pre>
 * public class TargetClass {
 *     public String getData(){
 *         return "new";
 *     }
 * }
 * </pre>
 * <p>2.将文件重命名: 类名.class -> 类名.classfile</p>
 * <p>3.将文件放进Classpath中, 例如: /META-INF/classfiles/类名.classfile</p>
 * <p>4.在应用启动后第一时间调用: ClassReplacer.replace("META-INF/classfiles/类名.classfile");</p>
 *
 * @deprecated JDK 17+ 默认强封装下本类无法直接使用.
 * javassist 的 {@code toClass()} 内部通过反射调用 {@code ClassLoader.defineClass},
 * 在 JDK 17+ 会抛出 {@code InaccessibleObjectException}(module java.base does not "opens java.lang"
 * to unnamed module). 如确需使用本类, 请为 JVM 添加启动参数:
 * <pre>--add-opens java.base/java.lang=ALL-UNNAMED</pre>
 * 添加后原功能可正常工作. 但本类还依赖"目标类尚未被加载"这一脆弱前提以及 JDK 内部实现,
 * 后续 JDK 版本可能再次失效, 且无需该参数的通用替代实现不存在(JDK 17 的
 * {@code MethodHandles.Lookup#defineClass} 只能在调用者同包下定义新类).
 * 新代码请勿使用, 建议改用 Java Instrumentation / 自定义 ClassLoader 等标准方案.
 *
 * @author shepherdviolet
 */
@Deprecated
public class ClassReplacer {

    /**
     * <p>在一个类被加载前, 可以将它的字节码替换为指定的class(文件)</p>
     *
     * <pre>
     *     ClassReplacer.replace("META-INF/classfiles/TargetClass.classfile");
     * </pre>
     *
     * @param classDataClasspath 文件在classpath下的路径
     * @deprecated JDK 17+ 需添加 JVM 参数 {@code --add-opens java.base/java.lang=ALL-UNNAMED}, 且目标类必须尚未被加载.
     */
    @Deprecated
    public static void replace(String classDataClasspath) throws IOException, CannotCompileException {
        replace(ClassReplacer.class.getClassLoader().getResourceAsStream(classDataClasspath));
    }

    /**
     * <p>在一个类被加载前, 可以将它的字节码替换为指定的class(文件)</p>
     *
     * <pre>
     *     ClassReplacer.replace(new FileInputStream("D:\\_Temp\\TargetClass.classfile"));
     * </pre>
     *
     * @param classDataInputStream 指定的class文件的输入流
     * @deprecated JDK 17+ 需添加 JVM 参数 {@code --add-opens java.base/java.lang=ALL-UNNAMED}, 且目标类必须尚未被加载.
     */
    @Deprecated
    public static void replace(InputStream classDataInputStream) throws IOException, CannotCompileException {
        if (classDataInputStream == null) {
            throw new IllegalArgumentException("ClassReplacer | classDataInputStream is null " +
                    "(classpath resource not found?)");
        }
        try {
            ClassPool.getDefault().makeClass(classDataInputStream).toClass();
        } catch (IOException e) {
            throw e;
        } catch (CannotCompileException e) {
            throw e;
        } catch (Throwable t) {
            throw new RuntimeException("ClassReplacer | Failed to replace class. " +
                    "On JDK 17+ this feature requires JVM option: --add-opens java.base/java.lang=ALL-UNNAMED " +
                    "(javassist calls ClassLoader.defineClass via reflection), " +
                    "and the target class must not have been loaded yet. Origin cause: " + t, t);
        }
    }

}
