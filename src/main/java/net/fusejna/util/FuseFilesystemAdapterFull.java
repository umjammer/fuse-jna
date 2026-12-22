package net.fusejna.util;

import java.io.File;
import java.nio.ByteBuffer;

import net.fusejna.DirectoryFiller;
import net.fusejna.ErrorCodes;
import net.fusejna.FlockCommand;
import net.fusejna.FuseFilesystem;
import net.fusejna.StructFlock.FlockWrapper;
import net.fusejna.StructFuseFileInfo.FileInfoWrapper;
import net.fusejna.StructStat.StatWrapper;
import net.fusejna.StructStatvfs.StatvfsWrapper;
import net.fusejna.StructTimeBuffer.TimeBufferWrapper;
import net.fusejna.XattrFiller;
import net.fusejna.XattrListFiller;
import net.fusejna.types.TypeMode.ModeWrapper;


/**
 * An adapter that tries to put sane defaults for default return values. Will silently pretend that most non-critical operations
 * have succeeded, but return ENOSYS on non-implemented important operations.
 */
public abstract class FuseFilesystemAdapterFull extends FuseFilesystem {

    @Override
    public int access(String path, int access) {
        return -ErrorCodes.ENOSYS();
    }

    @Override
    public void afterUnmount(File mountPoint) {
    }

    @Override
    public void beforeMount(File mountPoint) {
    }

    @Override
    public int bmap(String path, FileInfoWrapper info) {
        return 0;
    }

    @Override
    public int chmod(String path, ModeWrapper mode) {
        return 0;
    }

    @Override
    public int chown(String path, long uid, long gid) {
        return 0;
    }

    @Override
    public int create(String path, ModeWrapper mode, FileInfoWrapper info) {
        return -ErrorCodes.ENOSYS();
    }

    @Override
    public void destroy() {
    }

    @Override
    public int fgetattr(String path, StatWrapper stat, FileInfoWrapper info) {
        return getattr(path, stat);
    }

    @Override
    public int flush(String path, FileInfoWrapper info) {
        return 0;
    }

    @Override
    public int fsync(String path, int datasync, FileInfoWrapper info) {
        return 0;
    }

    @Override
    public int fsyncdir(String path, int datasync, FileInfoWrapper info) {
        return 0;
    }

    @Override
    public int ftruncate(String path, long offset, FileInfoWrapper info) {
        return truncate(path, offset);
    }

    @Override
    public int getattr(String path, StatWrapper stat) {
        return -ErrorCodes.ENOSYS();
    }

    @Override
    protected String getName() {
        return null;
    }

    @Override
    protected String[] getOptions() {
        return null;
    }

    @Override
    public int getxattr(String path, String xattr, XattrFiller filler, long size, long position) {
        return -ErrorCodes.ENOSYS();
    }

    @Override
    public void init() {
    }

    @Override
    public int link(String path, String target) {
        return 0;
    }

    @Override
    public int listxattr(String path, XattrListFiller filler) {
        return -ErrorCodes.ENOSYS();
    }

    @Override
    public int lock(String path, FileInfoWrapper info, FlockCommand command, FlockWrapper flock) {
        return -ErrorCodes.ENOSYS();
    }

    @Override
    public int mkdir(String path, ModeWrapper mode) {
        return 0;
    }

    @Override
    public int mknod(String path, ModeWrapper mode, long dev) {
        return create(path, mode, null);
    }

    @Override
    public int open(String path, FileInfoWrapper info) {
        return 0;
    }

    @Override
    public int opendir(String path, FileInfoWrapper info) {
        return 0;
    }

    @Override
    public int read(String path, ByteBuffer buffer, long size, long offset, FileInfoWrapper info) {
        return 0;
    }

    @Override
    public int readdir(String path, DirectoryFiller filler) {
        return 0;
    }

    @Override
    public int readlink(String path, ByteBuffer buffer, long size) {
        return 0;
    }

    @Override
    public int release(String path, FileInfoWrapper info) {
        return 0;
    }

    @Override
    public int releasedir(String path, FileInfoWrapper info) {
        return 0;
    }

    @Override
    public int removexattr(String path, String xattr) {
        return -ErrorCodes.ENOSYS();
    }

    @Override
    public int rename(String path, String newName) {
        return 0;
    }

    @Override
    public int rmdir(String path) {
        return 0;
    }

    @Override
    public int setxattr(String path, String xattr, ByteBuffer buf, long size, int flags,
                        int position) {
        return -ErrorCodes.ENOSYS();
    }

    @Override
    public int statfs(String path, StatvfsWrapper wrapper) {
        return 0;
    }

    @Override
    public int symlink(String path, String target) {
        return 0;
    }

    @Override
    public int truncate(String path, long offset) {
        return 0;
    }

    @Override
    public int unlink(String path) {
        return 0;
    }

    @Override
    public int utimens(String path, TimeBufferWrapper wrapper) {
        return -ErrorCodes.ENOSYS();
    }

    @Override
    public int write(String path, ByteBuffer buf, long bufSize, long writeOffset,
                     FileInfoWrapper wrapper) {
        return 0;
    }
}
