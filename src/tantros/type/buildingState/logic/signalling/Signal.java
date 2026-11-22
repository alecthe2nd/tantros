package tantros.type.buildingState.logic.signalling;

import arc.Core;
import arc.util.Log;
import arc.util.io.Reads;
import arc.util.io.Writes;
import arc.util.pooling.Pool;
import arc.util.pooling.Pools;
import mindustry.gen.Building;
import mindustry.io.TypeIO;
import tantros.io.TantrosTypeIO;

public class Signal implements Pool.Poolable {

    public static final Object NOISE = new Object(){
        @Override
        public String toString() {
            return Core.bundle.get("ui.logic.noise.name");
        }
    };

    private Building source = null;

    private Object data = null;

    private TypeIO.BuildingBox boxedSource;

    private boolean boxed = false;

    public int layer = 0;

    public Signal(){

    }

    public Building getSource() {
        if(boxed) unbox();
        return source;
    }

    public Object getData() {
        if(boxed) unbox();
        return data;
    }

    public void unbox(){
        source = boxedSource.unbox();
        if(data instanceof TypeIO.Boxed<?> box){
            data = box.unbox();
        }
        boxed = false;
    }

    public static Signal newSignal(Building source, Object data, int layer){
        Signal signal = Pools.obtain(Signal.class, Signal::new);
        signal.source = source;
        signal.data = data;
        signal.layer = layer;
        return signal;
    }

    public static Signal toNoise(Signal from){
        return newSignal(from.getSource(), NOISE, from.layer);
    }

    public static Signal readSignal(Reads read){
        boolean valid = read.bool();
        if(valid) {
            Signal signal = Pools.obtain(Signal.class, Signal::new);
            signal.read(read);
            return signal;
        }
        return null;
    }

    public static void writeSignal(Writes write, Signal signal){
        write.bool(signal != null);
        if(signal!=null) signal.write(write);
    }

    private void read(Reads read) {
        this.layer = read.i();
        this.data = TantrosTypeIO.readObjectBoxed(read, true);
        this.boxedSource = TantrosTypeIO.readBoxedBuilding(read);
        this.boxed = true;
    }

    private void write(Writes write) {
        write.i(this.layer);
        TantrosTypeIO.writeObject(write, this.data);
        if(boxed) {
            write.i(boxedSource.pos);
        } else {
            TypeIO.writeBuilding(write, this.source);
        }
    }

    @Override
    public void reset() {
        source = null;
        data = null;
        boxed = false;
        boxedSource = null;
        this.layer = 0;
    }

    @Override
    public String toString() {
        if(boxed){
            return Core.bundle.format(
                    "block-ability.displays-signals.signal.boxed",
                    String.valueOf(this.layer),
                    String.valueOf(this.boxedSource),
                    String.valueOf(this.data)
            );
        }else {
            return Core.bundle.format(
                    "block-ability.displays-signals.signal",
                    String.valueOf(this.layer),
                    String.valueOf(getSource()),
                    String.valueOf(getData())
            );
        }
    }
}
