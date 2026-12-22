package net.fusejna.types;

import com.sun.jna.IntegerType;

import net.fusejna.Platform;


@SuppressWarnings("serial")
public class TypePid extends IntegerType {

    private static final int size;

    static {
        switch (Platform.platform()) {
            case MAC:
            case MAC_MACFUSE:
            case FREEBSD:
                size = 4;
                break;
            case LINUX_I686:
            case LINUX_ARM:
            case LINUX_PPC:
            case LINUX_X86_64:
                size = Platform.size(Integer.class);
                break;
            default:
                size = 0;
        }
    }

    public TypePid() {
        super(size);
    }

    public TypePid(long value) {
        super(size, value);
    }
}
