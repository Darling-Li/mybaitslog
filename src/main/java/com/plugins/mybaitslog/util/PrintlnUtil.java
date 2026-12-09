package com.plugins.mybaitslog.util;

import com.intellij.execution.ui.ConsoleView;
import com.intellij.execution.ui.ConsoleViewContentType;
import com.intellij.openapi.editor.markup.TextAttributes;
import com.intellij.openapi.project.Project;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 打印简单工具类
 *
 * @author lk
 * @version 1.0
 * @date 2020/8/23 17:14
 */
public class PrintlnUtil {

    private static final ConsoleViewContentType INSERT_SQL = sqlContentType("MYBATIS_INSERT_SQL", new Color(170, 110, 190));
    private static final ConsoleViewContentType UPDATE_SQL = sqlContentType("MYBATIS_UPDATE_SQL", Color.PINK);
    private static final ConsoleViewContentType DELETE_SQL = sqlContentType("MYBATIS_DELETE_SQL", Color.RED);
    private static final ConsoleViewContentType SELECT_SQL = sqlContentType("MYBATIS_SELECT_SQL", Color.CYAN);

    /**
     * 多项目控制台独立性
     */
    public static Map<String, ConsoleView> consoleViewMap = new ConcurrentHashMap<>();
    private static final Map<String, List<PendingLine>> pendingLineMap = new ConcurrentHashMap<>();

    private static final class PendingLine {
        private final String text;
        private final ConsoleViewContentType contentType;

        private PendingLine(String text, ConsoleViewContentType contentType) {
            this.text = text;
            this.contentType = contentType;
        }
    }


    public static synchronized void setConsoleView(Project project, ConsoleView consoleView) {
        final String projectKey = project.getBasePath();
        consoleViewMap.put(projectKey, consoleView);

        List<PendingLine> pendingLines = pendingLineMap.remove(projectKey);
        if (pendingLines != null) {
            for (PendingLine pendingLine : pendingLines) {
                consoleView.print(pendingLine.text, pendingLine.contentType);
            }
        }
    }

    /**
     * 输出语句
     *
     * @param project                项目
     * @param rowLine                行数据
     * @param consoleViewContentType 输出颜色
     */
    public static void println(Project project, String rowLine, ConsoleViewContentType consoleViewContentType) {
        println(project, rowLine, consoleViewContentType, false);
    }

    /**
     * 输出语句
     *
     * @param project                项目
     * @param rowLine                行数据
     * @param consoleViewContentType 输出颜色
     */
    public static void println(Project project, String rowLine, ConsoleViewContentType consoleViewContentType, boolean line) {
        println(project, rowLine, consoleViewContentType, line, true);
    }

    /**
     * 输出语句
     *
     * @param project                项目
     * @param rowLine                行数据
     * @param consoleViewContentType 输出颜色
     */
    public static synchronized void println(Project project, String rowLine, ConsoleViewContentType consoleViewContentType, boolean line, boolean lineBreak) {
        final String projectKey = project.getBasePath();
        ConsoleView consoleView = consoleViewMap.get(projectKey);
        final String text = lineBreak ? rowLine + "\n" : rowLine;
        if (consoleView != null) {
            consoleView.print(text, consoleViewContentType);
            if (line) {
                consoleView.print(KeyNameUtil.LINE, ConsoleViewContentType.USER_INPUT);
            }
        } else {
            List<PendingLine> pendingLines = pendingLineMap.computeIfAbsent(projectKey, key -> new ArrayList<>());
            pendingLines.add(new PendingLine(text, consoleViewContentType));
            if (line) {
                pendingLines.add(new PendingLine(KeyNameUtil.LINE, ConsoleViewContentType.USER_INPUT));
            }
        }
    }


    /**
     * SQL 输出语句
     *
     * @param rowLine 行数据
     */
    public static void printlnSqlType(Project project, String rowLine) {
        println(project, rowLine, getSqlContentType(rowLine), true);
    }

    public static ConsoleViewContentType getSqlContentType(String sql) {
        return switch (SqlProUtil.getSqlType(sql)) {
            case "insert" -> INSERT_SQL;
            case "update" -> UPDATE_SQL;
            case "delete" -> DELETE_SQL;
            case "select" -> SELECT_SQL;
            default -> ConsoleViewContentType.ERROR_OUTPUT;
        };
    }

    private static ConsoleViewContentType sqlContentType(String name, Color color) {
        return new ConsoleViewContentType(name, new TextAttributes(color, null, null, null, Font.PLAIN));
    }
}
