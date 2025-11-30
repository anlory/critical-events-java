/*
 * Copyright (C) 2007 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.commands.criticalEvents;

import com.android.framework.protobuf.nano.MessageNanoPrinter;
import com.android.server.criticalevents.nano.CriticalEventLogStorageProto;
import com.android.server.criticalevents.nano.CriticalEventProto;

import java.io.File;
import java.nio.file.Files;

public class CriticalEvents {


    static final String FILEPATH = "/data/misc/critical-events/critical_event_log.pb";


    CriticalEvents() {
    }

    /**
     * Command-line entry point.
     *
     * @param args The command-line arguments
     */
    public static void main(String[] args) {
        try {
            (new CriticalEvents()).run(args);
        } catch (Exception e) {
            System.err.println(e.toString());
        }
    }

    public void run(String[] args) throws Exception {
        for (String arg : args) {
            System.out.println(arg);
        }

        File file;
        if (args.length == 1) {
            System.out.println("Using file: " + args[0]);
            file = new File(args[0]);
        } else {
            System.out.println("Using default file: " + FILEPATH);
            file = new File(FILEPATH);
        }

        for (CriticalEventProto event : loadFile(file).events) {
            displayEvent(event);
        }
    }

    public CriticalEventLogStorageProto loadFile(File logFile) throws Exception {
        if (!logFile.exists()) {
            System.err.println("File does not exist");
            System.exit(1);
        }

        return CriticalEventLogStorageProto.parseFrom(
                Files.readAllBytes(logFile.toPath()));
    }

    public String formatTimestampMs(long timestampMs) {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        return sdf.format(new java.util.Date(timestampMs));
    }

    public void displayEvent(CriticalEventProto event) {
        StringBuilder builder = new StringBuilder();
        builder.append(formatTimestampMs(event.timestampMs));
        builder.append(" ");
        if (event.hasSystemServerStarted()) {
            builder.append("SystemServerStarted");
        } else if (event.hasAnr()) {
            builder.append("ANR").append(" ");
            CriticalEventProto.AppNotResponding anr = event.getAnr();
            builder.append(anr.process).append(" ")
                    .append(anr.pid).append(" ")
                    .append(anr.uid).append(" ")
                    .append(anr.subject);
        } else if (event.hasExcessiveBinderCalls()) {
            builder.append("ExcessiveBinderCalls").append(" ");
            CriticalEventProto.ExcessiveBinderCalls excessiveBinderCalls = event.getExcessiveBinderCalls();
            builder.append(excessiveBinderCalls.uid);
        } else if (event.hasHalfWatchdog()) {
            builder.append("HalfWatchdog").append(" ");
            CriticalEventProto.HalfWatchdog halfWatchdog = event.getHalfWatchdog();
            builder.append(halfWatchdog.subject);
        } else if (event.hasWatchdog()) {
            builder.append("Watchdog").append(" ");
            CriticalEventProto.Watchdog watchdog = event.getWatchdog();
            builder.append(watchdog.subject);
        } else if (event.hasInstallPackages()) {
            builder.append("InstallPackages").append(" ");
        } else if (event.hasJavaCrash()) {
            builder.append("JavaCrash").append(" ");
            CriticalEventProto.JavaCrash javaCrash = event.getJavaCrash();
            builder.append(javaCrash.process).append(" ")
                    .append(javaCrash.pid).append(" ")
                    .append(javaCrash.uid).append(" ")
                    .append(javaCrash.exceptionClass);
        } else if (event.hasNativeCrash()) {
            builder.append("NativeCrash").append(" ");
            CriticalEventProto.NativeCrash nativeCrash = event.getNativeCrash();
            builder.append(nativeCrash.process).append(" ")
                    .append(nativeCrash.pid).append(" ")
                    .append(nativeCrash.uid).append(" ")
                    .append(nativeCrash.processClass);
        } else {
            builder.append(MessageNanoPrinter.print(event));
        }

        System.out.println(builder);
    }
}
