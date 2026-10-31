package net.fusejna;

import java.io.File;
import java.io.Serial;


public abstract class InvalidMountpointException extends IllegalArgumentException {

    @Serial
    private static final long serialVersionUID = -4067651016257829200L;
    private final File mountpoint;

    InvalidMountpointException(String error, File mountpoint) {
        super(error + ": " + mountpoint);
        this.mountpoint = mountpoint;
    }

    public final File getMountpoint() {
        return mountpoint;
    }
}
