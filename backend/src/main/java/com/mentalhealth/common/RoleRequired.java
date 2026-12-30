package com.mentalhealth.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口角色要求注解，可标注在 Controller 类或方法上
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RoleRequired {

    /** 允许访问的角色编码，如 {"STUDENT"}；为空表示仅需登录 */
    String[] value() default {};
}
