package net.fusejna.types;

import com.sun.jna.IntegerType;

import net.fusejna.Platform;


@SuppressWarnings("serial")
public class TypeMode extends IntegerType {

    public interface IModeWrapper {

        long mode();

        IModeWrapper mode(long bits);

        IModeWrapper setMode(NodeType type);

        IModeWrapper setMode(NodeType type, boolean readable, boolean writable,
                             boolean executable);

        IModeWrapper setMode(NodeType type, boolean ownerReadable, boolean ownerWritable,
                             boolean ownerExecutable, boolean groupReadable, boolean groupWritable,
                             boolean groupExecutable, boolean otherReadable, boolean otherWritable,
                             boolean otherExecutable);

        NodeType type();
    }

    public static final class ModeWrapper implements IModeWrapper {

        private long bits;

        public ModeWrapper(long bits) {
            this.bits = bits;
        }

        public ModeWrapper(TypeMode mode) {
            this(mode.longValue());
        }

        @Override
        public long mode() {
            return bits;
        }

        @Override
        public ModeWrapper mode(long bits) {
            this.bits = bits;
            return this;
        }

        @Override
        public ModeWrapper setMode(NodeType type) {
            return setMode(type, true, true, true, true, true, true, true, true, true);
        }

        @Override
        public ModeWrapper setMode(NodeType type, boolean readable, boolean writable,
                                   boolean executable) {
            return setMode(type, readable, writable, executable, readable, writable, executable, readable, writable, executable);
        }

        @Override
        public ModeWrapper setMode(NodeType type, boolean ownerReadable, boolean ownerWritable,
                                   boolean ownerExecutable, boolean groupReadable, boolean groupWritable,
                                   boolean groupExecutable, boolean otherReadable, boolean otherWritable,
                                   boolean otherExecutable) {
            long mode = (type == null ? NodeType.FILE : type).getBits();
            mode |= (ownerReadable ? S_IRUSR : 0L) | (ownerWritable ? S_IWUSR : 0L) | (ownerExecutable ? S_IXUSR : 0L);
            mode |= (groupReadable ? S_IRGRP : 0L) | (groupWritable ? S_IWGRP : 0L) | (groupExecutable ? S_IXGRP : 0L);
            mode |= (otherReadable ? S_IROTH : 0L) | (otherWritable ? S_IWOTH : 0L) | (otherExecutable ? S_IXOTH : 0L);
            return mode(mode);
        }

        @Override
        public String toString() {
            return type() + String.format("(%o)", bits);
        }

        @Override
        public NodeType type() {
            return NodeType.fromBits(bits);
        }
    }

    public enum NodeType {
        FILE, DIRECTORY, SYMBOLIC_LINK, SOCKET, FIFO, BLOCK_DEVICE;

        public static final NodeType fromBits(long bits) {
            int intBits = (int) (bits & maskNodeType);
            return switch (intBits) {
                case (int) S_IFREG -> FILE;
                case (int) S_IFDIR -> DIRECTORY;
                case (int) S_IFLNK -> SYMBOLIC_LINK;
                case (int) S_IFSOCK -> SOCKET;
                case (int) S_IFIFO -> FIFO;
                case (int) S_IFBLK -> BLOCK_DEVICE;
                default -> null;
            };
        }

        public final long getBits() {
            return switch (this) {
                case FILE -> S_IFREG;
                case DIRECTORY -> S_IFDIR;
                case SYMBOLIC_LINK -> S_IFLNK;
                case SOCKET -> S_IFSOCK;
                case FIFO -> S_IFIFO;
                case BLOCK_DEVICE -> S_IFBLK;
            };
        }
    }

    public static final long maskNodeType = 0170000;
    public static final long S_IFSOCK = 0140000;
    public static final long S_IFLNK = 0120000;
    public static final long S_IFREG = 0100000;
    public static final long S_IFBLK = 0060000;
    public static final long S_IFDIR = 0040000;
    public static final long S_IFCHR = 0020000;
    public static final long S_IFIFO = 0010000;
    public static final long S_ISUID = 0004000;
    public static final long S_ISGID = 0002000;
    public static final long S_ISVTX = 0001000;
    public static final long S_IRUSR = 00400;
    public static final long S_IWUSR = 00200;
    public static final long S_IXUSR = 00100;
    public static final long S_IRGRP = 00040;
    public static final long S_IWGRP = 00020;
    public static final long S_IXGRP = 00010;
    public static final long S_IROTH = 00004;
    public static final long S_IWOTH = 00002;
    public static final long S_IXOTH = 00001;
    private static final int size;

    static {
        switch (Platform.platform()) {
            case MAC:
            case MAC_MACFUSE:
            case FREEBSD:
                size = 2;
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

    public TypeMode() {
        super(size);
    }

    public TypeMode(long value) {
        super(size, value);
    }
}
