package net.fusejna;

import java.io.File;
import java.io.IOException;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import com.sun.jna.Function;
import com.sun.jna.Pointer;

import net.fusejna.StructFlock.FlockWrapper;
import net.fusejna.StructFuseFileInfo.FileInfoWrapper;
import net.fusejna.StructStat.StatWrapper;
import net.fusejna.StructStatvfs.StatvfsWrapper;
import net.fusejna.StructTimeBuffer.TimeBufferWrapper;
import net.fusejna.types.TypeDev;
import net.fusejna.types.TypeGid;
import net.fusejna.types.TypeMode;
import net.fusejna.types.TypeMode.ModeWrapper;
import net.fusejna.types.TypeMode.NodeType;
import net.fusejna.types.TypeOff;
import net.fusejna.types.TypePid;
import net.fusejna.types.TypeSize;
import net.fusejna.types.TypeUInt32;
import net.fusejna.types.TypeUid;


public abstract class FuseFilesystem {

    @interface FuseMethod {

    }

    private @interface UserMethod {

    }

    private static final String defaultFilesystemName = "userfs-";
    private static final Pattern regexNormalizeFilesystemName = Pattern.compile("[^a-zA-Z]");

    /**
     * Perform destroy-time cleanup. Takes two {@link FuseFilesystem}s arguments which should be equal in most cases, but may
     * not in the case of a wrapped filesystem object for logging ({@link LoggedFuseFilesystem}).
     *
     * @param mountedFilesystem The {@link FuseFilesystem} object that is actually mounted (the one receiving the destroy call)
     * @param userFilesystem    The {@link FuseFilesystem} that the user believes is mounted (the one that the user called .mount on)
     */
    static void _destroy(FuseFilesystem mountedFilesystem, FuseFilesystem userFilesystem) {
        File oldMountPoint;
        mountedFilesystem.mountLock.lock();
        userFilesystem.mountLock.lock();
        try {
            if (!mountedFilesystem.isMounted()) {
                throw new IllegalStateException("destroy called on a non-mounted filesystem");
            }
            oldMountPoint = mountedFilesystem.mountPoint;
            FuseJna.destroyed(mountedFilesystem);
            userFilesystem.mountPoint = null;
            mountedFilesystem.mountPoint = null;
        } finally {
            userFilesystem.mountLock.unlock();
            mountedFilesystem.mountLock.unlock();
        }
        mountedFilesystem.afterUnmount(oldMountPoint);
    }

    private final ReentrantLock mountLock = new ReentrantLock();
    private final AutoUnmountHook unmountHook = new AutoUnmountHook(this);
    private File mountPoint = null;
    private Logger logger = null;

    @FuseMethod
    final int _access(String path, int access) {
        return access(path, access);
    }

    @FuseMethod
    final int _bmap(String path, StructFuseFileInfo info) {
        FileInfoWrapper wrapper = new FileInfoWrapper(path, info);
        int result = bmap(path, wrapper);
        wrapper.write();
        return result;
    }

    @FuseMethod
    final int _chmod(String path, TypeMode mode) {
        return chmod(path, new ModeWrapper(mode));
    }

    @FuseMethod
    final int _chown(String path, TypeUid uid, TypeGid gid) {
        return chown(path, uid.longValue(), gid.longValue());
    }

    @FuseMethod
    final int _create(String path, TypeMode mode, StructFuseFileInfo info) {
        FileInfoWrapper wrapper = new FileInfoWrapper(path, info);
        int result = create(path, new ModeWrapper(mode), wrapper);
        wrapper.write();
        return result;
    }

    @FuseMethod
    void _destroy() {
        destroy();
        _destroy(this, this);
    }

    @FuseMethod
    final int _fgetattr(String path, StructStat stat, StructFuseFileInfo info) {
        StatWrapper swrapper = new StatWrapper(path, stat);
        defaultStat(swrapper, FuseJna.getUid(), FuseJna.getGid());
        FileInfoWrapper fwrapper = new FileInfoWrapper(path, info);
        int result = fgetattr(path, swrapper, fwrapper);
        swrapper.write();
        fwrapper.write();
        return result;
    }

    @FuseMethod
    final int _flush(String path, StructFuseFileInfo info) {
        return flush(path, new FileInfoWrapper(path, info));
    }

    @FuseMethod
    final int _fsync(String path, int datasync, StructFuseFileInfo info) {
        return fsync(path, datasync, new FileInfoWrapper(path, info));
    }

    @FuseMethod
    final int _fsyncdir(String path, int datasync, StructFuseFileInfo info) {
        FileInfoWrapper wrapper = new FileInfoWrapper(path, info);
        int result = fsyncdir(path, datasync, wrapper);
        wrapper.write();
        return result;
    }

    @FuseMethod
    final int _ftruncate(String path, TypeOff offset, StructFuseFileInfo info) {
        FileInfoWrapper wrapper = new FileInfoWrapper(path, info);
        int result = ftruncate(path, offset.longValue(), wrapper);
        wrapper.write();
        return result;
    }

    @FuseMethod
    final int _getattr(String path, StructStat stat) {
        StatWrapper wrapper = new StatWrapper(path, stat);
        defaultStat(wrapper, FuseJna.getUid(), FuseJna.getGid());
        int result = getattr(path, wrapper);
        wrapper.write();
        return result;
    }

    @FuseMethod
    final int _getxattr(String path, String xattr, Pointer buffer, TypeSize size,
                        TypeUInt32 position) {
        long sizeValue = size.longValue();
        int positionValue = position == null ? 0 : position.intValue();
        XattrFiller filler = new XattrFiller(buffer == null ? null : buffer.getByteBuffer(0, sizeValue), sizeValue,
                positionValue);
        int result = getxattr(path, xattr, filler, sizeValue, position == null ? 0L : position.longValue());
        return result < 0 ? result : (int) filler.getSize();
    }

    @FuseMethod
    final void _init(StructFuseConnInfo conn) {
        init();
    }

    @FuseMethod
    final int _link(String path, String target) {
        return link(path, target);
    }

    @FuseMethod
    final int _listxattr(String path, Pointer buffer, TypeSize size) {
        long sizeValue = size.longValue();
        XattrListFiller filler = new XattrListFiller(buffer == null ? null : buffer.getByteBuffer(0, sizeValue),
                sizeValue);
        int result = listxattr(path, filler);
        return result < 0 ? result : (int) filler.requiredSize();
    }

    @FuseMethod
    final int _lock(String path, StructFuseFileInfo info, int cmd, StructFlock flock) {
        FileInfoWrapper fileWrapper = new FileInfoWrapper(path, info);
        FlockWrapper flockWrapper = new FlockWrapper(path, flock);
        int result = lock(path, fileWrapper, FlockCommand.fromBits(cmd), flockWrapper);
        fileWrapper.write();
        flockWrapper.write();
        return result;
    }

    @FuseMethod
    final int _mkdir(String path, TypeMode mode) {
        return mkdir(path, new ModeWrapper(mode));
    }

    @FuseMethod
    final int _mknod(String path, TypeMode mode, TypeDev dev) {
        return mknod(path, new ModeWrapper(mode), dev.longValue());
    }

    @FuseMethod
    final int _open(String path, StructFuseFileInfo info) {
        FileInfoWrapper wrapper = new FileInfoWrapper(path, info);
        int result = open(path, wrapper);
        wrapper.write();
        return result;
    }

    @FuseMethod
    final int _opendir(String path, StructFuseFileInfo info) {
        FileInfoWrapper wrapper = new FileInfoWrapper(path, info);
        int result = opendir(path, wrapper);
        wrapper.write();
        return result;
    }

    @FuseMethod
    final int _read(String path, Pointer buffer, TypeSize size, TypeOff offset,
                    StructFuseFileInfo info) {
        long bufSize = size.longValue();
        long readOffset = offset.longValue();
        ByteBuffer buf = buffer.getByteBuffer(0, bufSize);
        FileInfoWrapper wrapper = new FileInfoWrapper(path, info);
        int result = read(path, buf, bufSize, readOffset, wrapper);
        wrapper.write();
        return result;
    }

    @FuseMethod
    final int _readdir(String path, Pointer buf, Pointer fillFunction, TypeOff offset,
                       StructFuseFileInfo info) {
        return readdir(path, new DirectoryFillerImpl(buf, Function.getFunction(fillFunction)));
    }

    @FuseMethod
    final int _readlink(String path, Pointer buffer, TypeSize size) {
        long bufSize = size.longValue();
        ByteBuffer buf = buffer.getByteBuffer(0, bufSize);
        int result = readlink(path, buf, bufSize);
        if (result == 0) {
            try {
                buf.put((byte) 0);
            } catch (BufferOverflowException e) {
                buf.position(buf.limit() - 1).put((byte) 0);
            }
        }
        return result;
    }

    @FuseMethod
    final int _release(String path, StructFuseFileInfo info) {
        return release(path, new FileInfoWrapper(path, info));
    }

    @FuseMethod
    final int _releasedir(String path, StructFuseFileInfo info) {
        FileInfoWrapper wrapper = new FileInfoWrapper(path, info);
        int result = releasedir(path, wrapper);
        wrapper.write();
        return result;
    }

    @FuseMethod
    final int _removexattr(String path, String xattr) {
        return removexattr(path, xattr);
    }

    @FuseMethod
    final int _rename(String path, String newName) {
        return rename(path, newName);
    }

    @FuseMethod
    final int _rmdir(String path) {
        return rmdir(path);
    }

    @FuseMethod
    final int _setxattr(String path, String xattr, Pointer value, TypeSize size, int flags,
                        int position) {
        long sizeValue = size.longValue();
        ByteBuffer val = value.getByteBuffer(0, sizeValue);
        return setxattr(path, xattr, val, sizeValue, flags, position);
    }

    @FuseMethod
    final int _statfs(String path, StructStatvfs statsvfs) {
        StatvfsWrapper wrapper = new StatvfsWrapper(path, statsvfs);
        int result = statfs(path, wrapper);
        wrapper.write();
        return result;
    }

    @FuseMethod
    final int _symlink(String path, String target) {
        return symlink(path, target);
    }

    @FuseMethod
    final int _truncate(String path, TypeOff offset) {
        return truncate(path, offset.longValue());
    }

    @FuseMethod
    final int _unlink(String path) {
        return unlink(path);
    }

    @FuseMethod
    final int _utimens(String path, StructTimeBuffer timebuffer) {
        TimeBufferWrapper wrapper = new TimeBufferWrapper(timebuffer);
        int result = utimens(path, wrapper);
        wrapper.write();
        return result;
    }

    @FuseMethod
    final int _write(String path, Pointer buffer, TypeSize size, TypeOff offset,
                     StructFuseFileInfo info) {
        long bufSize = size.longValue();
        long writeOffset = offset.longValue();
        ByteBuffer buf = buffer.getByteBuffer(0, bufSize);
        FileInfoWrapper wrapper = new FileInfoWrapper(path, info);
        int result = write(path, buf, bufSize, writeOffset, wrapper);
        wrapper.write();
        return result;
    }

    @UserMethod
    public abstract int access(String path, int access);

    public abstract void afterUnmount(File mountPoint);

    public abstract void beforeMount(File mountPoint);

    @UserMethod
    public abstract int bmap(String path, FileInfoWrapper info);

    @UserMethod
    public abstract int chmod(String path, ModeWrapper mode);

    @UserMethod
    public abstract int chown(String path, long uid, long gid);

    @UserMethod
    public abstract int create(String path, ModeWrapper mode, FileInfoWrapper info);

    /**
     * Populates a {@link StatWrapper} with somewhat-sane, usually-better-than-zero values. Subclasses may override this to
     * customize the default parameters applied to the stat structure, or to prevent such behavior in the first place (by
     * overriding this method with an empty one).
     *
     * @param wrapper The StatWrapper object to write to.
     * @param uid     The UID under which the JVM is running.
     * @param gid     The GID under which the JVM is running.
     */
    protected void defaultStat(StatWrapper wrapper, long uid, long gid) {
        // Set some sensible defaults
        wrapper.setMode(NodeType.DIRECTORY).setAllTimesMillis(FuseJna.getInitTime()).nlink(1).uid(uid).gid(gid);
    }

    @UserMethod
    public abstract void destroy();

    @UserMethod
    public abstract int fgetattr(String path, StatWrapper stat, FileInfoWrapper info);

    @UserMethod
    public abstract int flush(String path, FileInfoWrapper info);

    @UserMethod
    public abstract int fsync(String path, int datasync, FileInfoWrapper info);

    @UserMethod
    public abstract int fsyncdir(String path, int datasync, FileInfoWrapper info);

    @UserMethod
    public abstract int ftruncate(String path, long offset, FileInfoWrapper info);

    @UserMethod
    public abstract int getattr(String path, StatWrapper stat);

    /**
     * Returns the raw fuse_context structure. Only valid when called while a filesystem operation is taking place.
     *
     * @return The fuse_context structure by reference.
     */
    protected final StructFuseContext getFuseContext() {
        if (!isMounted()) {
            throw new IllegalStateException("Cannot get FUSE context if the filesystem is not mounted.");
        }
        return FuseJna.getFuseContext();
    }

    /**
     * Returns the gid field of the fuse context. Only valid when called while a filesystem operation is taking place.
     *
     * @return The group ID of the process executing an operation on this filesystem.
     */
    protected TypeGid getFuseContextGid() {
        return getFuseContext().gid;
    }

    /**
     * Returns the pid field of the fuse context. Only valid when called while a filesystem operation is taking place.
     *
     * @return The process ID of the process executing an operation on this filesystem.
     */
    protected TypePid getFuseContextPid() {
        return getFuseContext().pid;
    }

    /**
     * Returns the uid field of the fuse context. Only valid when called while a filesystem operation is taking place.
     *
     * @return The user ID of the user running the process executing an operation of this filesystem.
     */
    protected TypeUid getFuseContextUid() {
        return getFuseContext().uid;
    }

    final String getFuseName() {
        String name = getName();
        if (name == null) {
            return defaultFilesystemName;
        }
        name = regexNormalizeFilesystemName.matcher(name).replaceAll("");
        if (name.isEmpty()) {
            return defaultFilesystemName;
        }
        return name.toLowerCase();
    }

    final Logger getLogger() {
        return logger;
    }

    public final File getMountPoint() {
        mountLock.lock();
        File mountPoint = this.mountPoint;
        mountLock.unlock();
        return mountPoint;
    }

    protected abstract String getName();

    protected abstract String[] getOptions();

    final AutoUnmountHook getUnmountHook() {
        return unmountHook;
    }

    @UserMethod
    public abstract int getxattr(String path, String xattr, XattrFiller filler, long size,
                                 long position);

    @FuseMethod
    public abstract void init();

    public final boolean isMounted() {
        return getMountPoint() != null;
    }

    @UserMethod
    public abstract int link(String path, String target);

    @UserMethod
    public abstract int listxattr(String path, XattrListFiller filler);

    @UserMethod
    public abstract int lock(String path, FileInfoWrapper info, FlockCommand command, FlockWrapper flock);

    protected final FuseFilesystem log(boolean logging) {
        return log(logging ? Logger.getLogger(getClass().getCanonicalName()) : null);
    }

    protected final FuseFilesystem log(Logger logger) {
        mountLock.lock();
        if (mountPoint != null) {
            mountLock.unlock();
            throw new IllegalStateException("Cannot turn logging on/orr when filesystem is already mounted.");
        }
        this.logger = logger;
        mountLock.unlock();
        return this;
    }

    @UserMethod
    public abstract int mkdir(String path, ModeWrapper mode);

    @UserMethod
    public abstract int mknod(String path, ModeWrapper mode, long dev);

    public final void mount(File mountPoint) throws FuseException {
        mount(mountPoint, true);
    }

    public final void mount(File mountPoint, boolean blocking) throws UnsatisfiedLinkError, FuseException {
        mountLock.lock();
        if (isMounted()) {
            mountLock.unlock();
            throw new IllegalStateException(getFuseName() + " is already mounted at " + this.mountPoint);
        }
        this.mountPoint = mountPoint;
        mountLock.unlock();
        beforeMount(mountPoint);
        FuseJna.mount(this, mountPoint, blocking);
    }

    public final void mount(String mountPoint) throws FuseException {
        mount(new File(mountPoint), true);
    }

    @UserMethod
    public abstract int open(String path, FileInfoWrapper info);

    @UserMethod
    public abstract int opendir(String path, FileInfoWrapper info);

    @UserMethod
    public abstract int read(String path, ByteBuffer buffer, long size, long offset,
                             FileInfoWrapper info);

    @UserMethod
    public abstract int readdir(String path, DirectoryFiller filler);

    @UserMethod
    public abstract int readlink(String path, ByteBuffer buffer, long size);

    @UserMethod
    public abstract int release(String path, FileInfoWrapper info);

    @UserMethod
    public abstract int releasedir(String path, FileInfoWrapper info);

    @UserMethod
    public abstract int removexattr(String path, String xattr);

    @UserMethod
    public abstract int rename(String path, String newName);

    @UserMethod
    public abstract int rmdir(String path);

    void setFinalMountPoint(File mountPoint) {
        mountLock.lock();
        this.mountPoint = mountPoint;
        mountLock.unlock();
    }

    @UserMethod
    public abstract int setxattr(String path, String xattr, ByteBuffer value, long size,
                                 int flags, int position);

    @UserMethod
    public abstract int statfs(String path, StatvfsWrapper wrapper);

    @UserMethod
    public abstract int symlink(String path, String target);

    @UserMethod
    public abstract int truncate(String path, long offset);

    @UserMethod
    public abstract int unlink(String path);

    public final void unmount() throws IOException, FuseException {
        if (!isMounted()) {
            throw new IllegalStateException("Tried to unmount a filesystem which is not mounted");
        }
        FuseJna.unmount(this);
    }

    @UserMethod
    public abstract int utimens(String path, TimeBufferWrapper wrapper);

    @UserMethod
    public abstract int write(String path, ByteBuffer buf, long bufSize, long writeOffset,
                              FileInfoWrapper info);
}
