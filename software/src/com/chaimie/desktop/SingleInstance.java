package com.chaimie.desktop;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Keeps a single launcher window alive per user account. */
final class SingleInstance {
    private static FileChannel channel;
    private static FileLock lock;

    private SingleInstance() {
    }

    static boolean acquire() {
        try {
            Path dir = Path.of(System.getProperty("user.home"), ".chaimie-desktop");
            Files.createDirectories(dir);
            channel = FileChannel.open(dir.resolve("launcher.lock"),
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            lock = channel.tryLock();
            if (lock == null) {
                channel.close();
                channel = null;
                return false;
            }
            return true;
        } catch (Exception ex) {
            return true;
        }
    }

    static void release() {
        try {
            if (lock != null) lock.release();
            if (channel != null) channel.close();
        } catch (IOException ignored) {
        }
    }
}
