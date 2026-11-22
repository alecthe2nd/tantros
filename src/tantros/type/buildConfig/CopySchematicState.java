package tantros.type.buildConfig;

import arc.math.geom.Point2;
import arc.struct.ByteSeq;
import arc.struct.ObjectMap;
import arc.struct.Seq;
import arc.util.Log;
import arc.util.io.Reads;
import arc.util.io.Writes;
import arc.util.pooling.Pool;
import arc.util.pooling.Pools;
import tantros.type.buildingState.BuildingState;
import tantros.world.blocks.BlockExtended;

import java.awt.*;
import java.io.*;

public class CopySchematicState extends BuildConfigurationUnit{

    public static final ByteArrayOutputStream writeOutputStream = new ByteArrayOutputStream();

    public static final PointWrites writeDelegate = PointWrites.get(new DataOutputStream(writeOutputStream));

    public BlockExtended.BuildExtended subject;

    public Seq<Point2> points = new Seq<>();

    public Seq<DelayedState> delayedStates = new Seq<>();

    public void resolve(BlockExtended.BuildExtended build){
        subject = build;
        for(DelayedState delayedState: delayedStates) {
            try(DataInputStream stream = new DataInputStream(new ByteArrayInputStream(delayedState.data.toArray())); PointReads read = PointReads.get(stream, this.points)) {
                BuildingState state = subject.getStatesAsSerialized(delayedState.name);

                if (state != null && state.getVersion() == delayedState.version) {
                    //state looks valid, should be safe to read it
                    state.readSchematic(subject, read);
                } else {
                    //state is missing or wrong version, all bytes that
                    //   make up its data should be dumped
                    Log.warn("Dumped potentially invalid state with name " + delayedState.name + " and version " + delayedState.version);
                }
            } catch (IOException e) {
                Log.err("failed to load schematic copy config of state " + delayedState.name + " version " + delayedState.version, e);
            }
        }
    }

    @Override
    public void read(Reads read) {
        points.clear();
        int pointsSize = read.i();
        for(int i = 0; i < pointsSize; i++){
            points.add(Point2.unpack(read.i()));
        }
        int numStates = read.b();
        for(int i = 0; i < numStates; i++){
            delayedStates.add(DelayedState.load(read));
        }
    }

    @Override
    public void write(Writes write) {
        writeDelegate.points.clear();

        if(subject != null) {
            //we have a subject, unload their data and write it down
            Pools.freeAll(delayedStates);
            delayedStates.clear();

            //count the non-transient states
            int count = 0;
            for (ObjectMap.Entry<String, BuildingState> entry : subject.statesAsSerialized.entries()) {
                if (!entry.value.isTransient() && entry.value.isSchematicCopiable()) {
                    count++;
                }
            }

            //gather data to write, alongside points that need transforming
            if (count > 255) {
                Log.err("There are somehow more than 255 non-transient states on block " + subject.block.name + ". This is ridiculous.\nTo prevent schematic corruption, all states past the 255th will be discarded.");
                count = 255;
            }

            //guard against ever writing more states than count. This may happen if some building ends up with more than 255 states.
            int guardCount = 0;
            for (ObjectMap.Entry<String, BuildingState> entry : subject.statesAsSerialized.entries()) {
                if (!entry.value.isTransient() && entry.value.isSchematicCopiable() && guardCount < count) {
                    DelayedState delayed = Pools.obtain(DelayedState.class, DelayedState::new);
                    delayed.name = entry.key;
                    delayed.version = entry.value.getVersion();

                    //prepare buffer to count the size of the data to be written
                    writeOutputStream.reset();

                    //send state data to buffer
                    entry.value.writeSchematic(subject, writeDelegate);

                    //write the number of bytes in the buffer, then write the contents of the buffer
                    delayed.data.clear();
                    delayed.data.addAll(writeOutputStream.toByteArray());
                    delayedStates.add(delayed);

                    guardCount++;
                }
            }
        }else{
            //no subject, thus we were created for config transformation purposes and are being rewritten.
            writeDelegate.points.addAll(points);
        }

        //write points
        writeDelegate.savePoints(write);

        //write the delayedStates data
        write.b(delayedStates.size);
        for(DelayedState delayed: delayedStates){
            write.str(delayed.name);
            write.i(delayed.version);
            write.i(delayed.data.size);
            write.b(delayed.data.toArray());
        }

    }

    @Override
    public void reset() {
        subject = null;
        Pools.freeAll(delayedStates);
        delayedStates.clear();
        points.clear();
    }

    public static class DelayedState implements Pool.Poolable {

        public String name;

        public int version;

        public ByteSeq data = new ByteSeq();

        public static DelayedState load(Reads read){
            DelayedState state = Pools.obtain(DelayedState.class, DelayedState::new);
            state.data.clear();
            //read name of the state
            state.name = read.str();
            //read version of the state
            state.version = read.i();
            //read number of incoming bytes, for later.
            int size = read.i();
            for(int i = 0; i < size; i++){
                state.data.add(read.b());
            }
            return state;
        }

        @Override
        public String toString() {
            return "[Delayed State " + this.name + " - " + this.version + " - " + this.data + "]";
        }

        @Override
        public void reset() {
            name = null;
            version = -1;
            data.clear();
        }

    }

    public static class PointReads extends Reads implements Pool.Poolable {

        public Seq<Point2> points = new Seq<>();

        Reads parent = null;

        private PointReads() {
            super(null);
        }

        public static PointReads get(DataInput input, Seq<Point2> points){
            PointReads instance = Pools.obtain(PointReads.class, PointReads::new);
            instance.input = input;
            instance.points.clear();
            instance.points.addAll(points);
            return instance;
        }

        public Point2 point(){
            int id = this.i();
            if(id < points.size){
                return points.get(id).cpy();
            }else{
                throw new IndexOutOfBoundsException("Cannot read a point; point not found in index. " + points + " - (need " + id + ")");
            }

        }

        @Override
        public void close() {
            super.close();
            Pools.free(this);
        }

        @Override
        public void reset() {
            input = null;
            points.clear();
        }
    }

    public static class PointWrites extends Writes implements Pool.Poolable{

        public Seq<Point2> points = new Seq<>();

        private PointWrites() {
            super(null);
        }

        public static PointWrites get(DataOutput output){
            PointWrites instance = Pools.obtain(PointWrites.class, PointWrites::new);
            instance.output = output;
            return instance;
        }

        /** Writes all collected points.*/
        public void savePoints(Writes write){
            write.i(points.size);
            for(Point2 point: points){
                write.i(point.pack());
            }
        }

        public void point(Point2 point){
            int id = points.size;
            points.add(point.cpy());
            this.i(id);
        }

        @Override
        public void close() {
            super.close();
            Pools.free(this);
        }

        @Override
        public void reset() {
            output = null;
            points.clear();
        }
    }
}
