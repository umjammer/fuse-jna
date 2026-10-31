package net.fusejna;

import java.io.Serial;


public final class FuseException extends Exception {

    @Serial
    private static final long serialVersionUID = -3323428017667312747L;

    FuseException(int returnCode) {
        super("fuse returned error code " + returnCode);
    }
}
