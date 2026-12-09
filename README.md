# [![Mybatislog](logo-bird-ninja.svg)](https://github.com/Link-Kou/intellij-mybaitslog) Mybatislog

### Mybatislog能做什么？

> Mybatislog是基于IntelliJ 开发的项目，用来格式化输出Mybatis的Sql。


```sql

--  1  2020.04.10 23:30:19 CST DEBUG com.cms.dao.ProductTypeConfigTitleDao.queryAll - ==>
select f_id, f_name, f_preId, f_type, createtime, updatedtime
FROM cms.t_product_type_config_title
WHERE f_type = 2;
------------------------------------------------------------------------------------------------------------------------
--  2  2020.04.10 23:30:20 CST DEBUG com.cms.dao.ProductTypeConfigGroupDao.queryAll - ==>
select f_id, f_titleId, f_name, f_preId, f_type, createtime, updatedtime
FROM cms.t_product_type_config_group
WHERE f_type = 2;
------------------------------------------------------------------------------------------------------------------------
--  3  2020.04.10 23:30:20 CST DEBUG com.cms.dao.ProductTypeConfigItemDao.queryAll - ==>
select f_id, f_groupId, f_preId, f_name, f_type, createtime, updatedtime
FROM cms.t_product_type_config_item
WHERE f_type = 2;
------------------------------------------------------------------------------------------------------------------------

```

---

### 使用环境

`IntelliJ IDEA 2026.1.4（构建号 261.26222.65）`

### 源代码构建

使用 JDK 21 和 Gradle 8.13 或更高版本。运行 `gradle buildPlugin` 后，在 `build/distributions` 中获取安装包。

### 手动还原 SQL

右键单击 IDEA 侧栏的 **MyBatis Log** 图标，选择 **Restore Sql**。在 **Text** 页签左侧粘贴或输入 MyBatis 的 `Preparing:` 和 `Parameters:` 日志，点 **Restore** 后即可查看和复制右侧的 SQL。两边都显示行号，可用各自右侧的清空按钮。输入框支持 `Enter` 换行，以及 IDEA 默认的 `Shift+Enter` 起新行。

### 在线安装(搜索)

不提供在线插件库安装

### 手动安装

在 IDEA 的插件设置中选择 **Install Plugin from Disk…**，然后选择构建生成的 ZIP 文件。


> ##### 说明文档：

    1、插件基于日志来进行打印，如果无法打印SQL语句。排查一下日志
    2、插件默认随项目启动而启动
    3、如果不行！试试看！无敌大法，卸载插件，然后在重新安装