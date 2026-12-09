package com.plugins.mybaitslog.console;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.actionSystem.ActionPlaces;
import com.intellij.openapi.actionSystem.ActionToolbar;
import com.intellij.openapi.actionSystem.impl.ActionButton;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.EditorFactory;
import com.intellij.openapi.editor.ScrollType;
import com.intellij.openapi.editor.markup.HighlighterLayer;
import com.intellij.openapi.editor.markup.HighlighterTargetArea;
import com.intellij.openapi.editor.markup.MarkupModel;
import com.intellij.openapi.fileTypes.PlainTextFileType;
import com.intellij.openapi.ide.CopyPasteManager;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.ui.EditorTextField;
import com.intellij.ui.JBSplitter;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.panels.VerticalLayout;
import com.intellij.util.ui.JBUI;
import com.plugins.mybaitslog.filter.SqlLogTextRestorer;
import com.plugins.mybaitslog.util.ConfigUtil;
import com.plugins.mybaitslog.util.PrintlnUtil;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.awt.datatransfer.StringSelection;
import java.util.List;

public final class RestoreSqlPanel extends JPanel {

    private static final String STATEMENT_SEPARATOR = "\n\n";

    private final EditorTextField input;
    private final EditorTextField output;
    private final JBLabel status = new JBLabel(" ");
    private final ActionButton copy;
    private List<String> displayedStatements = List.of();

    public RestoreSqlPanel(Project project) {
        super(new BorderLayout(JBUI.scale(8), JBUI.scale(6)));
        setBorder(JBUI.Borders.empty(8));
        input = createEditor(project, false);
        output = createEditor(project, true);
        output.addSettingsProvider(this::highlightStatements);

        JButton restore = new JButton("Restore ▶");
        restore.addActionListener(event -> restore());
        JPanel controls = new JPanel(new GridBagLayout());
        controls.add(restore);

        ActionButton clearInput = editorAction("Clear MyBatis log", AllIcons.Actions.GC, () -> {
            input.setText("");
            status.setText(" ");
            input.requestFocusInWindow();
        });
        JPanel source = new JPanel(new BorderLayout(JBUI.scale(8), 0));
        source.add(editorPane("MyBatis log", input, clearInput), BorderLayout.CENTER);
        source.add(controls, BorderLayout.EAST);

        copy = editorAction("Copy SQL", AllIcons.Actions.Copy,
                () -> CopyPasteManager.getInstance().setContents(new StringSelection(output.getText())));
        copy.getPresentation().setEnabled(false);
        ActionButton clearOutput = editorAction("Clear SQL", AllIcons.Actions.GC, () -> showStatements(List.of()));
        JPanel result = editorPane("SQL", output, copy, clearOutput);

        JBSplitter splitter = new JBSplitter(0.55f);
        splitter.setFirstComponent(source);
        splitter.setSecondComponent(result);
        add(splitter, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    public JComponent getInput() {
        return input;
    }

    private static EditorTextField createEditor(Project project, boolean readOnly) {
        EditorTextField field = new EditorTextField(
                EditorFactory.getInstance().createDocument(""), project, PlainTextFileType.INSTANCE, readOnly, false);
        field.setFontInheritedFromLAF(false);
        field.addSettingsProvider(editor -> {
            editor.getSettings().setLineNumbersShown(true);
            editor.setVerticalScrollbarVisible(true);
            editor.setHorizontalScrollbarVisible(true);
        });
        return field;
    }

    private static ActionButton editorAction(String name, Icon icon, Runnable perform) {
        DumbAwareAction action = DumbAwareAction.create(name, icon, event -> perform.run());
        return new ActionButton(action, action.getTemplatePresentation().clone(),
                ActionPlaces.TOOLWINDOW_CONTENT, ActionToolbar.DEFAULT_MINIMUM_BUTTON_SIZE);
    }

    private static JPanel editorPane(String title, EditorTextField editor, ActionButton... buttons) {
        JBLabel label = new JBLabel(title);
        label.setLabelFor(editor);

        JPanel actions = new JPanel(new VerticalLayout(JBUI.scale(2)));
        for (ActionButton button : buttons) {
            actions.add(button);
        }

        JPanel panel = new JPanel(new BorderLayout(JBUI.scale(4), JBUI.scale(4)));
        panel.add(label, BorderLayout.NORTH);
        panel.add(editor, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.EAST);
        return panel;
    }

    private void restore() {
        String preparing = ConfigUtil.getPreparing();
        String parameters = ConfigUtil.getParameters();
        List<String> statements = SqlLogTextRestorer.restore(input.getText(), preparing, parameters);
        showStatements(statements);
        status.setText(statements.isEmpty()
                ? "Enter " + preparing + " and " + parameters + " lines with matching parameters."
                : " ");
    }

    private void showStatements(List<String> statements) {
        displayedStatements = statements.stream().map(StringUtil::convertLineSeparators).toList();
        output.setText(String.join(STATEMENT_SEPARATOR, displayedStatements));

        Editor editor = output.getEditor();
        if (editor != null) {
            highlightStatements(editor);
            editor.getCaretModel().moveToOffset(0);
            editor.getScrollingModel().scrollToCaret(ScrollType.MAKE_VISIBLE);
        }
        copy.getPresentation().setEnabled(!statements.isEmpty());
    }

    private void highlightStatements(Editor editor) {
        MarkupModel markup = editor.getMarkupModel();
        markup.removeAllHighlighters();
        int offset = 0;
        for (String statement : displayedStatements) {
            int end = offset + statement.length();
            markup.addRangeHighlighter(offset, end, HighlighterLayer.ADDITIONAL_SYNTAX,
                    PrintlnUtil.getSqlContentType(statement).getAttributes(), HighlighterTargetArea.EXACT_RANGE);
            offset = end + STATEMENT_SEPARATOR.length();
        }
    }
}
