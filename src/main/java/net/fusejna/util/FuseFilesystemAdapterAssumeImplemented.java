package net.fusejna.util;

import java.nio.ByteBuffer;

import net.fusejna.FlockCommand;
import net.fusejna.StructFlock.FlockWrapper;
import net.fusejna.StructFuseFileInfo.FileInfoWrapper;
import net.fusejna.StructStat.StatWrapper;
import net.fusejna.StructTimeBuffer.TimeBufferWrapper;
import net.fusejna.XattrFiller;
import net.fusejna.XattrListFiller;
import net.fusejna.types.TypeMode.ModeWrapper;


/**
 * An adapter that assumes everything is implemented and works, returning success all the time.
 */
public abstract class FuseFilesystemAdapterAssumeImplemented extends FuseFilesystemAdapterFull {

    @Override
    public int access(String path, int access) {
        return 0;
    }

    @Override
    public int create(String path, ModeWrapper mode, FileInfoWrapper info) {
        return 0;
    }

    @Override
    public int getattr(String path, StatWrapper stat) {
        return 0;
    }

    @Override
    public int getxattr(String path, String xattr, XattrFiller filler, long size, long position) {
        return 0;
    }

    @Override
    public int listxattr(String path, XattrListFiller filler) {
        return 0;
    }

    @Override
    public int lock(String path, FileInfoWrapper info, FlockCommand command, FlockWrapper flock) {
        return 0;
    }

    @Override
    public int removexattr(String path, String xattr) {
        return 0;
    }

    @Override
    public int setxattr(String path, String name, ByteBuffer buf, long size, int flags,
                        int position) {
        return 0;
    }

    @Override
    public int utimens(String path, TimeBufferWrapper wrapper) {
        return 0;
    }
}
