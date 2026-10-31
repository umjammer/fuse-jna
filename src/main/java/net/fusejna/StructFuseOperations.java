package net.fusejna;

import java.util.Arrays;
import java.util.List;
import com.sun.jna.Callback;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;

import net.fusejna.types.TypeDev;
import net.fusejna.types.TypeGid;
import net.fusejna.types.TypeMode;
import net.fusejna.types.TypeOff;
import net.fusejna.types.TypeSize;
import net.fusejna.types.TypeUInt32;
import net.fusejna.types.TypeUid;


public class StructFuseOperations extends Structure {

    public static final class ByReference extends StructFuseOperations implements Structure.ByReference {

        public ByReference(FuseFilesystem filesystem) {
            super(filesystem);
        }
    }

    public static final class ByValue extends StructFuseOperations implements Structure.ByValue {

        public ByValue(FuseFilesystem filesystem) {
            super(filesystem);
        }
    }

    public static final List<String> FIELD_ORDER = Arrays
            .asList("getattr", "readlink", "getdir", "mknod", "mkdir", "unlink", "rmdir", "symlink", "rename", "link", "chmod",
                    "chown", "truncate", "utime", "open", "read", "write", "statfs", "flush", "release", "fsync", "setxattr",
                    "getxattr", "listxattr", "removexattr", "opendir", "readdir", "releasedir", "fsyncdir", "init", "destroy",
                    "access", "create", "ftruncate", "fgetattr", "lock", "utimens", "bmap");
    public Callback getattr;
    public final Callback readlink;
    public Pointer getdir = null;
    public final Callback mknod;
    public final Callback mkdir;
    public final Callback unlink;
    public final Callback rmdir;
    public final Callback symlink;
    public final Callback rename;
    public final Callback link;
    public final Callback chmod;
    public final Callback chown;
    public final Callback truncate;
    public Pointer utime = null;
    public final Callback open;
    public final Callback read;
    public final Callback write;
    public final Callback statfs;
    public final Callback flush;
    public final Callback release;
    public final Callback fsync;
    public final Callback setxattr;
    public final Callback getxattr;
    public final Callback listxattr;
    public final Callback removexattr;
    public final Callback opendir;
    public final Callback readdir;
    public final Callback releasedir;
    public final Callback fsyncdir;
    public final Callback init;
    public final Callback destroy;
    public final Callback access;
    public final Callback create;
    public final Callback ftruncate;
    public Callback fgetattr;
    public final Callback lock;
    public final Callback utimens;
    public final Callback bmap;

    @SuppressWarnings("unused")
    public StructFuseOperations(FuseFilesystem filesystem) {
        switch (Platform.platform()) {
            case LINUX_X86_64:
                getattr = new Callback() {
                    public int callback(String path, StructStat.X86_64.ByReference stat) {
                        return filesystem._getattr(path, stat);
                    }
                };
                fgetattr = new Callback() {
                    public int callback(String path, StructStat.X86_64.ByReference stat,
                                        StructFuseFileInfo.ByReference info) {
                        return filesystem._fgetattr(path, stat, info);
                    }
                };
                break;
            case LINUX_ARM:
            case LINUX_I686:
                getattr = new Callback() {
                    public int callback(String path, StructStat.I686.ByReference stat) {
                        return filesystem._getattr(path, stat);
                    }
                };
                fgetattr = new Callback() {
                    public int callback(String path, StructStat.I686.ByReference stat,
                                        StructFuseFileInfo.ByReference info) {
                        return filesystem._fgetattr(path, stat, info);
                    }
                };
                break;
            case LINUX_PPC:
                getattr = new Callback() {
                    public int callback(String path, StructStat.PowerPC.ByReference stat) {
                        return filesystem._getattr(path, stat);
                    }
                };
                fgetattr = new Callback() {
                    public int callback(String path, StructStat.PowerPC.ByReference stat,
                                        StructFuseFileInfo.ByReference info) {
                        return filesystem._fgetattr(path, stat, info);
                    }
                };
                break;
            case MAC:
                getattr = new Callback() {
                    public int callback(String path, StructStat.Mac.ByReference stat) {
                        return filesystem._getattr(path, stat);
                    }
                };
                fgetattr = new Callback() {
                    public int callback(String path, StructStat.Mac.ByReference stat,
                                        StructFuseFileInfo.ByReference info) {
                        return filesystem._fgetattr(path, stat, info);
                    }
                };
                break;
            case FREEBSD:
            case MAC_MACFUSE:
                getattr = new Callback() {
                    public int callback(String path, StructStat.BSD.ByReference stat) {
                        return filesystem._getattr(path, stat);
                    }
                };
                fgetattr = new Callback() {
                    public int callback(String path, StructStat.BSD.ByReference stat,
                                        StructFuseFileInfo.ByReference info) {
                        return filesystem._fgetattr(path, stat, info);
                    }
                };
                break;
        }
        readlink = new Callback() {
            public int callback(String path, Pointer buffer, TypeSize size) {
                return filesystem._readlink(path, buffer, size);
            }
        };
        mknod = new Callback() {
            public int callback(String path, TypeMode mode, TypeDev dev) {
                return filesystem._mknod(path, mode, dev);
            }
        };
        mkdir = new Callback() {
            public int callback(String path, TypeMode mode) {
                return filesystem._mkdir(path, mode);
            }
        };
        unlink = new Callback() {
            public int callback(String path) {
                return filesystem._unlink(path);
            }
        };
        rmdir = new Callback() {
            public int callback(String path) {
                return filesystem._rmdir(path);
            }
        };
        symlink = new Callback() {
            public int callback(String path, String target) {
                return filesystem._symlink(path, target);
            }
        };
        rename = new Callback() {
            public int callback(String path, String newName) {
                return filesystem._rename(path, newName);
            }
        };
        link = new Callback() {
            public int callback(String path, String target) {
                return filesystem._link(path, target);
            }
        };
        chmod = new Callback() {
            public int callback(String path, TypeMode mode) {
                return filesystem._chmod(path, mode);
            }
        };
        chown = new Callback() {
            public int callback(String path, TypeUid uid, TypeGid gid) {
                return filesystem._chown(path, uid, gid);
            }
        };
        truncate = new Callback() {
            public int callback(String path, TypeOff offset) {
                return filesystem._truncate(path, offset);
            }
        };
        open = new Callback() {
            public int callback(String path, StructFuseFileInfo.ByReference info) {
                return filesystem._open(path, info);
            }
        };
        read = new Callback() {
            public int callback(String path, Pointer buffer, TypeSize size, TypeOff offset,
                                StructFuseFileInfo.ByReference info) {
                return filesystem._read(path, buffer, size, offset, info);
            }
        };
        write = new Callback() {
            public int callback(String path, Pointer buffer, TypeSize size, TypeOff offset,
                                StructFuseFileInfo.ByReference info) {
                return filesystem._write(path, buffer, size, offset, info);
            }
        };
        switch (Platform.platform()) {
            case FREEBSD:
                statfs = new Callback() {
                    public int callback(String path, StructStatvfs.FreeBSD.ByReference statsvfs) {
                        return filesystem._statfs(path, statsvfs);
                    }
                };
                break;
            default:
                statfs = new Callback() {
                    public int callback(String path, StructStatvfs.NotFreeBSD.ByReference statsvfs) {
                        return filesystem._statfs(path, statsvfs);
                    }
                };
                break;
        }
        flush = new Callback() {
            public int callback(String path, StructFuseFileInfo.ByReference info) {
                return filesystem._flush(path, info);
            }
        };
        release = new Callback() {
            public int callback(String path, StructFuseFileInfo.ByReference info) {
                return filesystem._release(path, info);
            }
        };
        fsync = new Callback() {
            public int callback(String path, int datasync, StructFuseFileInfo.ByReference info) {
                return filesystem._fsync(path, datasync, info);
            }
        };
        switch (Platform.platform()) {
            case MAC:
            case MAC_MACFUSE:
                setxattr = new Callback() {
                    public int callback(String path, String xattr, Pointer value, TypeSize size,
                                        int flags, int position) {
                        return filesystem._setxattr(path, xattr, value, size, flags, position);
                    }
                };
                getxattr = new Callback() {
                    public int callback(String path, String xattr, Pointer buffer, TypeSize size,
                                        TypeUInt32 position) {
                        return filesystem._getxattr(path, xattr, buffer, size, position);
                    }
                };
                break;
            default:
                setxattr = new Callback() {
                    public int callback(String path, String xattr, Pointer value, TypeSize size,
                                        int flags) {
                        return filesystem._setxattr(path, xattr, value, size, flags, 0);
                    }
                };
                getxattr = new Callback() {
                    public int callback(String path, String xattr, Pointer buffer, TypeSize size) {
                        return filesystem._getxattr(path, xattr, buffer, size, null);
                    }
                };
        }
        listxattr = new Callback() {
            public int callback(String path, Pointer buffer, TypeSize size) {
                return filesystem._listxattr(path, buffer, size);
            }
        };
        removexattr = new Callback() {
            public int callback(String path, String xattr) {
                return filesystem._removexattr(path, xattr);
            }
        };
        opendir = new Callback() {
            public int callback(String path, StructFuseFileInfo.ByReference info) {
                return filesystem._opendir(path, info);
            }
        };
        readdir = new Callback() {
            public int callback(String path, Pointer buf, Pointer fillFunction, TypeOff offset,
                                StructFuseFileInfo.ByReference info) {
                return filesystem._readdir(path, buf, fillFunction, offset, info);
            }
        };
        releasedir = new Callback() {
            public int callback(String path, StructFuseFileInfo.ByReference info) {
                return filesystem._releasedir(path, info);
            }
        };
        fsyncdir = new Callback() {
            public int callback(String path, int datasync, StructFuseFileInfo.ByReference info) {
                return filesystem._fsyncdir(path, datasync, info);
            }
        };
        init = new Callback() {
            public Pointer callback(StructFuseConnInfo.ByReference conn) {
                filesystem._init(conn);
                return null;
            }
        };
        destroy = new Callback() {
            public void callback(Pointer user_data) {
                filesystem._destroy();
            }
        };
        access = new Callback() {
            public int callback(String path, int access) {
                return filesystem._access(path, access);
            }
        };
        create = new Callback() {
            public int callback(String path, TypeMode mode, StructFuseFileInfo.ByReference info) {
                return filesystem._create(path, mode, info);
            }
        };
        ftruncate = new Callback() {
            public int callback(String path, TypeOff offset, StructFuseFileInfo.ByReference info) {
                return filesystem._ftruncate(path, offset, info);
            }
        };
        switch (Platform.platform()) {
            case FREEBSD:
            case MAC:
            case MAC_MACFUSE:
                lock = new Callback() {
                    public int callback(String path, StructFuseFileInfo.ByReference info, int cmd,
                                        StructFlock.FreeBSD.ByReference flock) {
                        return filesystem._lock(path, info, cmd, flock);
                    }
                };
                break;
            default:
                lock = new Callback() {
                    public int callback(String path, StructFuseFileInfo.ByReference info, int cmd,
                                        StructFlock.NotFreeBSD.ByReference flock) {
                        return filesystem._lock(path, info, cmd, flock);
                    }
                };
        }
        utimens = new Callback() {
            public int callback(String path, StructTimeBuffer.ByReference timebuffer) {
                return filesystem._utimens(path, timebuffer);
            }
        };
        bmap = new Callback() {
            public int callback(String path, StructFuseFileInfo.ByReference info) {
                return filesystem._bmap(path, info);
            }
        };
    }

    @Override
    protected List<String> getFieldOrder() {
        return FIELD_ORDER;
    }
}
