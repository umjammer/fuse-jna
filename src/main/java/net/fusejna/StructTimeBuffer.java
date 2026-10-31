package net.fusejna;

import java.util.Arrays;
import java.util.List;

import com.sun.jna.Structure;


public class StructTimeBuffer extends Structure {

    public static final class ByReference extends StructTimeBuffer implements Structure.ByReference {

    }

    public static final class ByValue extends StructTimeBuffer implements Structure.ByValue {

    }

    public static final class TimeBufferWrapper {

        private final StructTimeBuffer timeBuffer;

        TimeBufferWrapper(StructTimeBuffer timeBuffer) {
            this.timeBuffer = timeBuffer;
        }

        public long ac_nsec() {
            return timeBuffer.actime.nsec();
        }

        public long ac_sec() {
            return timeBuffer.actime.sec();
        }

        public TimeBufferWrapper ac_set(double time) {
            timeBuffer.actime.set(time);
            return this;
        }

        public TimeBufferWrapper ac_set(long sec, long nsec) {
            timeBuffer.actime.set(sec, nsec);
            return this;
        }

        public TimeBufferWrapper ac_setMillis(long millis) {
            timeBuffer.actime.setMillis(millis);
            return this;
        }

        public TimeBufferWrapper ac_setSeconds(long seconds) {
            timeBuffer.actime.setSeconds(seconds);
            return this;
        }

        public TimeBufferWrapper both_set(double time) {
            ac_set(time);
            mod_set(time);
            return this;
        }

        public TimeBufferWrapper both_set(long sec, long nsec) {
            ac_set(sec, nsec);
            mod_set(sec, nsec);
            return this;
        }

        public TimeBufferWrapper both_setMillis(long millis) {
            ac_setMillis(millis);
            mod_setMillis(millis);
            return this;
        }

        public TimeBufferWrapper both_setSeconds(long seconds) {
            ac_setSeconds(seconds);
            mod_setSeconds(seconds);
            return this;
        }

        public long mod_nsec() {
            return timeBuffer.modtime.nsec();
        }

        public long mod_sec() {
            return timeBuffer.modtime.sec();
        }

        public TimeBufferWrapper mod_set(double time) {
            timeBuffer.modtime.set(time);
            return this;
        }

        public TimeBufferWrapper mod_set(long sec, long nsec) {
            timeBuffer.modtime.set(sec, nsec);
            return this;
        }

        public TimeBufferWrapper mod_setMillis(long millis) {
            timeBuffer.modtime.setMillis(millis);
            return this;
        }

        public TimeBufferWrapper mod_setSeconds(long seconds) {
            timeBuffer.modtime.setSeconds(seconds);
            return this;
        }

        @Override
        public String toString() {
            return timeBuffer.toString();
        }

        void write() {
            timeBuffer.write();
        }
    }

    public static final List<String> FIELD_ORDER = Arrays.asList("actime", "modtime");
    public StructTimespec.ByValue actime;
    public StructTimespec.ByValue modtime;

    @Override
    protected List<String> getFieldOrder() {
        return FIELD_ORDER;
    }
}
