package com.plugins.mybaitslog.filter;

import com.plugins.mybaitslog.util.SqlProUtil;

import java.util.ArrayList;
import java.util.List;

public final class SqlLogTextRestorer {

    private SqlLogTextRestorer() {
    }

    public static List<String> restore(String text, String preparing, String parameters) {
        if (preparing.isBlank() || parameters.isBlank()) {
            return List.of();
        }

        SqlLogPairer pairer = new SqlLogPairer();
        List<String> statements = new ArrayList<>();
        for (String line : text.split("\\R")) {
            SqlLogPairer.SqlLogPair pair = pairer.accept(line, preparing, parameters, true);
            if (pair == null) {
                continue;
            }
            String statement = SqlProUtil.restoreCompleteSql(
                    preparing, parameters, pair.getPreparingLine(), pair.getParametersLine()).strip();
            if (!statement.isEmpty()) {
                statements.add(statement.endsWith(";") ? statement : statement + ";");
            }
        }
        return statements;
    }
}
