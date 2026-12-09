package com.plugins.mybaitslog.util;

import com.intellij.ide.util.PropertiesComponent;

/**
 * 配置项参数,设置持久化
 *
 * @author lk
 * @version 1.0
 * @date 2020/8/23 17:14
 */
public class ConfigUtil {

    /**
     * 获取关键字常量配置
     *
     * @return string
     */
    public static String getPreparing() {
        return PropertiesComponent.getInstance().getValue(KeyNameUtil.DB_PREPARING_KEY, KeyNameUtil.PREPARING);
    }

    /**
     * 获取关键字常量配置
     *
     * @return string
     */
    public static String getParameters() {
        return PropertiesComponent.getInstance().getValue(KeyNameUtil.DB_PARAMETERS_KEY, KeyNameUtil.PARAMETERS);
    }

    /**
     * 获取配置
     *
     * @param value        值
     * @param defaultValue 默认
     */
    public static void setPreparing(String value, String defaultValue) {
        PropertiesComponent.getInstance().setValue(KeyNameUtil.DB_PREPARING_KEY, null == value ? defaultValue : value);
    }

    /**
     * 设置配置
     *
     * @param value        值
     * @param defaultValue 默认
     */
    public static void setParameters(String value, String defaultValue) {
        PropertiesComponent.getInstance().setValue(KeyNameUtil.DB_PARAMETERS_KEY, null == value ? defaultValue : value);
    }

    /**
     * 设置启动过滤
     *
     * @param value   值
     */
    public static void setStartup(int value) {
        PropertiesComponent.getInstance().setValue(KeyNameUtil.DB_STARTUP_KEY, value, 1);
    }

    /**
     * 获取启动过滤
     *
     */
    public static boolean getStartup() {
        final int anInt = PropertiesComponent.getInstance().getInt(KeyNameUtil.DB_STARTUP_KEY, 1);
        return anInt == 1;
    }
}
