package com.github.agiovannetti.datapopulator.misc;

import java.util.logging.ConsoleHandler;

public class SystemOutLogHandler extends ConsoleHandler {
    public SystemOutLogHandler() {
        setOutputStream(System.out);
    }
}
