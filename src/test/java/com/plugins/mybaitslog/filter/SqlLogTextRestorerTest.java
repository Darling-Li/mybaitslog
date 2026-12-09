package com.plugins.mybaitslog.filter;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

public class SqlLogTextRestorerTest {

    @Test
    public void restoresPastedLogsWithoutThreadNames() {
        assertEquals(List.of("select 'hello';", "select 'O''Reilly';"), restore("""
                ==> Preparing: select ?
                ==> Parameters: hello(String)
                <== Total: 1
                ==> Preparing: select ?
                ==> Parameters: O'Reilly(String)
                """));
    }

    @Test
    public void pairsInterleavedLogsByThread() {
        assertEquals(List.of("select 2;", "select 1;"), restore("""
                [thread-1] DEBUG mapper - ==> Preparing: select ?
                [thread-2] DEBUG mapper - ==> Preparing: select ?
                [thread-2] DEBUG mapper - ==> Parameters: 2(Integer)
                [thread-1] DEBUG mapper - ==> Parameters: 1(Integer)
                """));
    }

    @Test
    public void skipsIncompleteLogsAndAcceptsEmptyParameterLists() {
        assertEquals(List.of("select 1;"), restore("""
                ==> Preparing: select ?, ?
                ==> Parameters: 2(Integer)
                ==> Parameters: 3(Integer), 4(Integer)
                ==> Preparing: select 1;
                ==> Parameters:
                ==> Preparing: select ?
                """));
    }

    private List<String> restore(String text) {
        return SqlLogTextRestorer.restore(text, "Preparing:", "Parameters:").stream()
                .map(statement -> statement.replaceAll("\\s+", " "))
                .toList();
    }
}
