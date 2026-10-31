package net.fusejna;

import java.io.File;
import java.io.Serial;


public final class InvalidPermissionsMountpointException extends InvalidMountpointException {

    @Serial
    private static final long serialVersionUID = -1641971209266080598L;
    private static final String errorString = "Mountpoint has insufficient permissions";

    InvalidPermissionsMountpointException(File mountpoint) {
        super(errorString, mountpoint);
    }
}
