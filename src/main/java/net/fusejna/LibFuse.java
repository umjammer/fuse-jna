package net.fusejna;

import com.sun.jna.Library;
import com.sun.jna.Pointer;

import net.fusejna.types.TypeSize;


interface LibFuse extends Library {

    interface LibFuseProbe extends Library {

    }

    interface LibMacFuseProbe extends LibFuseProbe {

        String macfuse_version();
    }

    StructFuseContext.ByReference fuse_get_context();

    int fuse_main_real(int argc, String[] argv, StructFuseOperations op, TypeSize size, Pointer user_data);
}
