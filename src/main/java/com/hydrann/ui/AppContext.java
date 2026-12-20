package com.hydrann.ui;

import javafx.application.HostServices;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.stage.Window;
import javafx.beans.property.StringProperty;

import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;

/** State and callbacks shared by every view. */
final class AppContext {

    final ExecutorService worker;          // searches, scans
    final ExecutorService statusWorker;    // 1 Hz status polling

    final IntegerProperty resultCount = new SimpleIntegerProperty(10);
    final BooleanProperty exactMode = new SimpleBooleanProperty(false);
    final StringProperty mascotLine = new SimpleStringProperty("Waking up...");

    /** True while a scan, add or delete is running; buttons that change the library disable themselves. */
    final BooleanProperty busy = new SimpleBooleanProperty(false);

    volatile SearchBackend backend;
    HostServices host;
    Window window;
    Consumer<String> toast = s -> {};
    Runnable rescan = () -> {};
    Runnable pickFiles = () -> {};
    Consumer<List<File>> addFiles = files -> {};
    Consumer<SearchBackend.DocInfo> deleteDoc = doc -> {};

    AppContext(ExecutorService worker, ExecutorService statusWorker) {
        this.worker = worker;
        this.statusWorker = statusWorker;
    }
}
