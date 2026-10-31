package net.fusejna;

import java.io.File;
import java.io.Serial;


public final class NonEmptyMountpointException extends InvalidMountpointException {

    @Serial
    private static final long serialVersionUID = 6555882159072215811L;
    private static final String errorString = "Mountpoint is not empty";

    NonEmptyMountpointException(File mountpoint) {
        super(errorString, mountpoint);
    }
}
