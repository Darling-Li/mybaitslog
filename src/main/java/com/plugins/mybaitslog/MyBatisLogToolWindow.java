package com.plugins.mybaitslog;

import com.intellij.openapi.actionSystem.ActionPlaces;
import com.intellij.openapi.actionSystem.ActionPopupMenu;
import com.intellij.openapi.actionSystem.ex.ActionManagerEx;
import com.intellij.openapi.actionSystem.ex.ActionPopupMenuListener;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.openapi.wm.ToolWindowManager;
import com.intellij.openapi.wm.impl.SquareStripeButton;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import com.intellij.ui.content.ContentManager;
import com.plugins.mybaitslog.console.ConsolePanel;
import com.plugins.mybaitslog.console.RestoreSqlPanel;
import com.plugins.mybaitslog.icons.Icons;
import org.jetbrains.annotations.NotNull;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

public class MyBatisLogToolWindow implements ToolWindowFactory, DumbAware {

    private static final String ID = "MyBatis Log";
    private static final String SQL_TAB = "Sql";
    private static final String TEXT_TAB = "Text";

    @Override
    public void init(@NotNull ToolWindow toolWindow) {
        // Build 261 constructs the stripe popup directly. Extend it just before it is shown.
        ActionManagerEx.getInstanceEx().addActionPopupMenuListener(new ActionPopupMenuListener() {
            @Override
            public void actionPopupMenuCreated(@NotNull ActionPopupMenu actionPopupMenu) {
                JPopupMenu popup = actionPopupMenu.getComponent();
                if (!ActionPlaces.TOOLWINDOW_POPUP.equals(actionPopupMenu.getPlace())
                        || !(popup.getInvoker() instanceof SquareStripeButton button)
                        || button.getToolWindow() != toolWindow) {
                    return;
                }

                JMenuItem restore = new JMenuItem("Restore Sql");
                restore.addActionListener(event -> showRestoreTab(toolWindow));
                popup.insert(new JPopupMenu.Separator(), 0);
                popup.insert(restore, 0);
            }

            @Override
            public void actionPopupMenuReleased(@NotNull ActionPopupMenu actionPopupMenu) {
            }
        }, toolWindow.getDisposable());
    }

    @Override
    public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {
        ConsolePanel consolePanel = new ConsolePanel();
        Content content = ContentFactory.getInstance().createContent(consolePanel.getConsolePanel(project), SQL_TAB, false);
        toolWindow.setIcon(Icons.MyBatisIcon);
        toolWindow.getContentManager().addContent(content);
    }

    public static void showSqlTab(@NotNull Project project) {
        ToolWindow toolWindow = ToolWindowManager.getInstance(project).getToolWindow(ID);
        if (toolWindow != null) {
            ContentManager manager = toolWindow.getContentManager();
            Content sql = manager.findContent(SQL_TAB);
            if (sql != null) {
                manager.setSelectedContent(sql);
            }
            toolWindow.activate(null);
        }
    }

    private static void showRestoreTab(ToolWindow toolWindow) {
        ContentManager manager = toolWindow.getContentManager();
        Content text = manager.findContent(TEXT_TAB);
        if (text == null) {
            RestoreSqlPanel panel = new RestoreSqlPanel(toolWindow.getProject());
            text = ContentFactory.getInstance().createContent(panel, TEXT_TAB, false);
            text.setPreferredFocusableComponent(panel.getInput());
            manager.addContent(text);
        }
        manager.setSelectedContent(text);
        toolWindow.activate(null);
    }
}
