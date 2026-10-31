package net.fusejna;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import com.sun.jna.Native;

import net.fusejna.LibFuse.LibFuseProbe;
import net.fusejna.LibFuse.LibMacFuseProbe;


public final class Platform {

    public enum PlatformEnum {
        LINUX_X86_64, LINUX_I686, LINUX_PPC, MAC, MAC_MACFUSE, FREEBSD, LINUX_ARM
    }

    private static final String[] osxFuseLibraries = {"fuse4x", "osxfuse", "macfuse", "fuse"};
    private static PlatformEnum platform = null;
    private static LibFuse libFuse = null;
    private static final Lock initLock = new ReentrantLock();

    static LibFuse fuse() {
        if (libFuse == null) {
            init();
        }
        return libFuse;
    }

    private static void init() {
        if (libFuse != null) {
            return;
        }
        initLock.lock();
        // Need to recheck
        if (libFuse == null) {
            switch (com.sun.jna.Platform.getOSType()) {
                case com.sun.jna.Platform.FREEBSD:
                    platform = PlatformEnum.FREEBSD;
                    libFuse = Native.loadLibrary("fuse", LibFuse.class);
                    break;
                case com.sun.jna.Platform.MAC:
                    // First, need to load iconv
                    LibDl dl = Native.loadLibrary("iconv", LibDl.class);
                    dl.dlopen("iconv", LibDl.RTLD_LAZY | LibDl.RTLD_GLOBAL);
                    libFuse = null;
                    LibFuseProbe probe;
                    for (String library : osxFuseLibraries) {
                        try {
                            probe = Native.loadLibrary(library, LibMacFuseProbe.class);
                            ((LibMacFuseProbe) probe).macfuse_version();
                            // MacFUSE-compatible fuse library
                            platform = PlatformEnum.MAC_MACFUSE;
                            libFuse = Native.loadLibrary(library, LibFuse.class);
                            break;
                        } catch (Throwable e) {
                            // Carry on
                        }
                        try {
                            probe = Native.loadLibrary(library, LibFuseProbe.class);
                            // Regular FUSE-compatible fuse library
                            platform = PlatformEnum.MAC;
                            libFuse = Native.loadLibrary(library, LibFuse.class);
                            break;
                        } catch (Throwable e) {
                            // Carry on
                        }
                    }
                    if (libFuse == null) {
                        // Everything failed. Do a last-ditch attempt.
                        // Worst-case scenario, this causes an exception
                        // which will be more meaningful to the user than a NullPointerException on libFuse.
                        libFuse = Native.loadLibrary("fuse", LibFuse.class);
                    }
                    break;
                default:
                    if (com.sun.jna.Platform.isIntel()) {
                        platform = com.sun.jna.Platform.is64Bit() ? PlatformEnum.LINUX_X86_64 : PlatformEnum.LINUX_I686;
                    } else if (com.sun.jna.Platform.isARM()) {
                        platform = PlatformEnum.LINUX_ARM;
                    } else {
                        platform = PlatformEnum.LINUX_PPC;
                    }
                    libFuse = Native.loadLibrary("fuse", LibFuse.class);
                    break;
            }
        }
        initLock.unlock();
    }

    public static PlatformEnum platform() {
        if (platform == null) {
            init();
        }
        return platform;
    }

    public static int size(@SuppressWarnings("rawtypes") Class cls) {
        return Native.getNativeSize(cls);
    }
}
