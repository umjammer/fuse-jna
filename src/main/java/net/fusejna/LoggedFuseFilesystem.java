package net.fusejna;

import java.io.File;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.ByteBuffer;
import java.util.Arrays;

import net.fusejna.StructFlock.FlockWrapper;
import net.fusejna.StructFuseFileInfo.FileInfoWrapper;
import net.fusejna.StructStat.StatWrapper;
import net.fusejna.StructStatvfs.StatvfsWrapper;
import net.fusejna.StructTimeBuffer.TimeBufferWrapper;
import net.fusejna.types.TypeMode.ModeWrapper;


final class LoggedFuseFilesystem extends FuseFilesystem {

    private interface LoggedMethod<T> {

        T invoke();
    }

    private interface LoggedVoidMethod {

        void invoke();
    }

    private static final String methodSuccess = "Method succeeded.";
    private static final String methodFailure = "Exception thrown: ";
    private static final String methodResult = " Result: ";
    private final String className;
    private final Logger actualLogger;
    private final FuseFilesystem filesystem;

    LoggedFuseFilesystem(FuseFilesystem filesystem, Logger logger) {
        this.filesystem = filesystem;
        actualLogger = logger;
        className = filesystem.getClass().getName();
    }

    @FuseMethod
    @Override
    void _destroy() {
        destroy();
        _destroy(this, filesystem);
    }

    @Override
    public int access(String path, int access) {
        return log("access", 0, () -> filesystem.access(path, access), path, access);
    }

    @Override
    public void afterUnmount(File mountPoint) {
        log("afterUnmount", () -> filesystem.afterUnmount(mountPoint), mountPoint.toString());
    }

    @Override
    public void beforeMount(File mountPoint) {
        log("beforeMount", () -> filesystem.beforeMount(mountPoint), mountPoint.toString());
    }

    @Override
    public int bmap(String path, FileInfoWrapper info) {
        return log("bmap", 0, () -> filesystem.bmap(path, info), path, info);
    }

    @Override
    public int chmod(String path, ModeWrapper mode) {
        return log("chmod", 0, () -> filesystem.chmod(path, mode), path, mode);
    }

    @Override
    public int chown(String path, long uid, long gid) {
        return log("chown", 0, () -> filesystem.chown(path, uid, gid), path, uid, gid);
    }

    @Override
    public int create(String path, ModeWrapper mode, FileInfoWrapper info) {
        return log("create", 0, () -> filesystem.create(path, mode, info), path, mode, info);
    }

    @Override
    public void destroy() {
        log("destroy", () -> filesystem.destroy());
    }

    @Override
    public int fgetattr(String path, StatWrapper stat, FileInfoWrapper info) {
        return log("fgetattr", 0, () -> filesystem.fgetattr(path, stat, info), path, stat);
    }

    @Override
    public int flush(String path, FileInfoWrapper info) {
        return log("flush", 0, () -> filesystem.flush(path, info), path, info);
    }

    @Override
    public int fsync(String path, int datasync, FileInfoWrapper info) {
        return log("fsync", 0, () -> filesystem.fsync(path, datasync, info), path, info);
    }

    @Override
    public int fsyncdir(String path, int datasync, FileInfoWrapper info) {
        return log("fsyncdir", 0, () -> filesystem.fsyncdir(path, datasync, info), path, info);
    }

    @Override
    public int ftruncate(String path, long offset, FileInfoWrapper info) {
        return log("ftruncate", 0, () -> filesystem.ftruncate(path, offset, info), path, offset, info);
    }

    @Override
    public int getattr(String path, StatWrapper stat) {
        return log("getattr", 0, () -> filesystem.getattr(path, stat), path, stat);
    }

    @Override
    protected String getName() {
        return log("getName", null, () -> filesystem.getName());
    }

    @Override
    protected String[] getOptions() {
        return log("getOptions", null, () -> filesystem.getOptions());
    }

    @Override
    public int getxattr(String path, String xattr, XattrFiller filler, long size, long position) {
        return log("getxattr", 0, () -> filesystem.getxattr(path, xattr, filler, size, position), path, xattr, filler, size, position);
    }

    @Override
    public void init() {
        log("init", () -> filesystem.init());
    }

    @Override
    public int link(String path, String target) {
        return log("link", 0, () -> filesystem.link(path, target), path, target);
    }

    @Override
    public int listxattr(String path, XattrListFiller filler) {
        return log("listxattr", 0, () -> filesystem.listxattr(path, filler), path, filler);
    }

    @Override
    public int lock(String path, FileInfoWrapper info, FlockCommand command, FlockWrapper flock) {
        return log("lock", 0, () -> filesystem.lock(path, info, command, flock), path, info, command, flock);
    }

    private void log(String methodName, LoggedVoidMethod method) {
        log(methodName, method, null, (Object[]) null);
    }

    private void log(String methodName, LoggedVoidMethod method, String path, Object... args) {
        try {
            actualLogger.log(Level.TRACE, "%s %s::%s: %s".formatted("entering", className, methodName, Arrays.toString(args)));
            method.invoke();
            actualLogger.log(Level.INFO, "%s::%s: %s %s".formatted(className, methodName, (path == null ? "" : "[" + path + "] ") + methodSuccess, Arrays.toString(args)));
            actualLogger.log(Level.TRACE, "%s %s::%s: %s".formatted("exiting", className, methodName, Arrays.toString(args)));
        } catch (Throwable e) {
            logException(e, methodName, null, args);
        }
    }

    private <T> T log(String methodName, T defaultValue, LoggedMethod<T> method) {
        return log(methodName, defaultValue, method, null, (Object[]) null);
    }

    private <T> T log(String methodName, T defaultValue, LoggedMethod<T> method, String path, Object... args) {
        try {
            actualLogger.log(Level.TRACE, "%s %s::%s: %s".formatted("entering", className, methodName, Arrays.toString(args)));
            T result = method.invoke();
            actualLogger.log(Level.INFO, "%s::%s: %s %s".formatted(className, methodName, (path == null ? "" : "[" + path + "] ") + methodSuccess
                    + methodResult + result, Arrays.toString(args)));
            actualLogger.log(Level.TRACE, "%s %s::%s: %s".formatted("exiting", className, methodName, Arrays.toString(args)));
            return result;
        } catch (Throwable e) {
            return logException(e, methodName, defaultValue, args);
        }
    }

    private <T> T logException(Throwable e, String methodName, T defaultValue, Object... args) {
        StackTraceElement[] stack = e.getStackTrace();
        StringBuilder builder = new StringBuilder();
        for (StackTraceElement element : stack) {
            builder.append("\n").append(element);
        }
        actualLogger.log(Level.ERROR, "%s::%s: %s %s".formatted(className, methodName, methodFailure + e + builder, Arrays.toString(args)));
        return defaultValue;
    }

    @Override
    public int mkdir(String path, ModeWrapper mode) {
        return log("mkdir", 0, () -> filesystem.mkdir(path, mode), path, mode);
    }

    @Override
    public int mknod(String path, ModeWrapper mode, long dev) {
        return log("mknod", 0, () -> filesystem.mknod(path, mode, dev), path, mode, dev);
    }

    @Override
    public int open(String path, FileInfoWrapper info) {
        return log("open", 0, () -> filesystem.open(path, info), path, info);
    }

    @Override
    public int opendir(String path, FileInfoWrapper info) {
        return log("opendir", 0, () -> filesystem.opendir(path, info), path, info);
    }

    @Override
    public int read(String path, ByteBuffer buffer, long size, long offset, FileInfoWrapper info) {
        return log("read", 0, () -> filesystem.read(path, buffer, size, offset, info), path, buffer, size, offset, info);
    }

    @Override
    public int readdir(String path, DirectoryFiller filler) {
        return log("readdir", 0, () -> filesystem.readdir(path, filler), path, filler);
    }

    @Override
    public int readlink(String path, ByteBuffer buffer, long size) {
        return log("readlink", 0, () -> filesystem.readlink(path, buffer, size), path, buffer, size);
    }

    @Override
    public int release(String path, FileInfoWrapper info) {
        return log("release", 0, () -> filesystem.release(path, info), path, info);
    }

    @Override
    public int releasedir(String path, FileInfoWrapper info) {
        return log("releasedir", 0, () -> filesystem.releasedir(path, info), path, info);
    }

    @Override
    public int removexattr(String path, String xattr) {
        return log("removexattr", 0, () -> filesystem.removexattr(path, xattr), path, xattr);
    }

    @Override
    public int rename(String path, String newName) {
        return log("rename", 0, () -> filesystem.rename(path, newName));
    }

    @Override
    public int rmdir(String path) {
        return log("rmdir", 0, () -> filesystem.rmdir(path), path);
    }

    @Override
    void setFinalMountPoint(File mountPoint) {
        super.setFinalMountPoint(mountPoint);
        filesystem.setFinalMountPoint(mountPoint);
    }

    @Override
    public int setxattr(String path, String name, ByteBuffer buf, long size, int flags,
                        int position) {
        return log("setxattr", 0, () -> filesystem.setxattr(path, name, buf, size, flags, position), path, name, buf, size, flags, position);
    }

    @Override
    public int statfs(String path, StatvfsWrapper wrapper) {
        return log("statfs", 0, () -> filesystem.statfs(path, wrapper), path, wrapper);
    }

    @Override
    public int symlink(String path, String target) {
        return log("symlink", 0, () -> filesystem.symlink(path, target), path, target);
    }

    @Override
    public int truncate(String path, long offset) {
        return log("truncate", 0, () -> filesystem.truncate(path, offset), path, offset);
    }

    @Override
    public int unlink(String path) {
        return log("unlink", 0, () -> filesystem.unlink(path), path);
    }

    @Override
    public int utimens(String path, TimeBufferWrapper wrapper) {
        return log("utimens", 0, () -> filesystem.utimens(path, wrapper), path, wrapper);
    }

    @Override
    public int write(String path, ByteBuffer buf, long bufSize, long writeOffset,
                     FileInfoWrapper wrapper) {
        return log("write", 0, () -> filesystem.write(path, buf, bufSize, writeOffset, wrapper), path, buf, bufSize, writeOffset, wrapper);
    }
}
