package com.plugins.mybaitslog.console;

import com.intellij.openapi.editor.colors.EditorColorsManager;
import com.intellij.openapi.editor.colors.EditorFontType;
import com.intellij.openapi.ide.CopyPasteManager;
import com.intellij.ui.JBSplitter;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTextArea;
import com.intellij.util.ui.JBUI;
import com.plugins.mybaitslog.filter.SqlLogTextRestorer;
import com.plugins.mybaitslog.util.ConfigUtil;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.datatransfer.StringSelection;
import java.util.List;

public final class RestoreSqlPanel extends JPanel {

    private final JBTextArea input = new JBTextArea(8, 28);
    private final JBTextArea output = new JBTextArea(8, 28);
    private final JBLabel status = new JBLabel(" ");
    private final JButton copy = new JButton("Copy SQL");

    public RestoreSqlPanel() {
        super(new BorderLayout(JBUI.scale(8), JBUI.scale(6)));
        setBorder(JBUI.Borders.empty(8));
        Font font = EditorColorsManager.getInstance().getGlobalScheme().getFont(EditorFontType.PLAIN);
        input.setFont(font);
        output.setFont(font);
        output.setEditable(false);

        JButton restore = new JButton("Restore ▶");
        restore.addActionListener(event -> restore());
        JPanel controls = new JPanel(new GridBagLayout());
        controls.add(restore);

        JPanel source = new JPanel(new BorderLayout(JBUI.scale(8), JBUI.scale(4)));
        JBLabel inputLabel = new JBLabel("MyBatis log");
        inputLabel.setLabelFor(input);
        source.add(inputLabel, BorderLayout.NORTH);
        source.add(new JBScrollPane(input), BorderLayout.CENTER);
        source.add(controls, BorderLayout.EAST);

        copy.setEnabled(false);
        copy.addActionListener(event -> CopyPasteManager.getInstance().setContents(new StringSelection(output.getText())));
        JPanel result = new JPanel(new BorderLayout(0, JBUI.scale(4)));
        JBLabel outputLabel = new JBLabel("SQL");
        outputLabel.setLabelFor(output);
        JPanel outputHeader = new JPanel(new BorderLayout());
        outputHeader.add(outputLabel, BorderLayout.WEST);
        JPanel outputActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        outputActions.add(copy);
        outputHeader.add(outputActions, BorderLayout.EAST);
        result.add(outputHeader, BorderLayout.NORTH);
        result.add(new JBScrollPane(output), BorderLayout.CENTER);

        JBSplitter splitter = new JBSplitter(0.55f);
        splitter.setFirstComponent(source);
        splitter.setSecondComponent(result);
        add(splitter, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    public JComponent getInput() {
        return input;
    }

    private void restore() {
        String preparing = ConfigUtil.getPreparing();
        String parameters = ConfigUtil.getParameters();
        List<String> statements = SqlLogTextRestorer.restore(input.getText(), preparing, parameters);
        output.setText(String.join("\n\n", statements));
        output.setCaretPosition(0);
        copy.setEnabled(!statements.isEmpty());
        status.setText(statements.isEmpty()
                ? "Enter " + preparing + " and " + parameters + " lines with matching parameters."
                : " ");
    }
}
