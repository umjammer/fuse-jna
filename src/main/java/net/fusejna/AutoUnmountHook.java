package net.fusejna;

final class AutoUnmountHook extends Thread {

    private FuseFilesystem filesystem = null;

    AutoUnmountHook(FuseFilesystem filesystem) {
        this.filesystem = filesystem;
    }

    @Override
    public void run() {
        if (filesystem != null) {
            try {
                filesystem.unmount();
            } catch (Exception e) {
                // Can't do much here in a shutdown hook. Silently ignore.
            }
        }
    }
}
