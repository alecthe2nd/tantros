package tantros.type.buildConfig;

import arc.math.Mathf;
import arc.struct.Seq;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.gen.Building;
import mindustry.io.TypeIO;
import tantros.type.buildingState.logic.signalling.Signal;
import tantros.world.blocks.BlockExtended;

/**
 * The config sent by a logic chip when the list of signals it is relaying changes.
 * Used to tell other logic chips to mark it (or unmark it) as an active signal sender.
 * */
public class UpdateSignal extends BuildConfigurationUnit{

    public Building source = null;

    public Seq<Signal> signals = new Seq<>();

    public int dir;

    @Override
    public void read(Reads read) {
        this.dir = read.b();
        if(this.dir < 0 || this.dir > 3) this.dir = -1;
        source = TypeIO.readBuilding(read);
        int size = read.i();
        for(int i = 0; i < size; i++){
            signals.add(Signal.readSignal(read));
        }
    }

    @Override
    public void write(Writes write) {
        write.b((this.dir < 0 || this.dir > 3)? 4: this.dir);
        TypeIO.writeBuilding(write, source);
        write.i(signals.size);
        for(int i = 0; i < signals.size; i++){
            Signal.writeSignal(write, signals.get(i));
        }
    }

    @Override
    public void reset() {
        dir = -1;
        source = null;
        signals.clear();
    }

    public static UpdateSignal getEmpty(BlockExtended.BuildExtended source, int dir){
        UpdateSignal signal = UpdateSignal.get(UpdateSignal.class);
        signal.source = source;
        signal.signals.clear();
        signal.dir = Mathf.mod(dir + 2, 4);
        return signal;
    }

    public void addSignals(Signal[] signals){
        for(Signal signal: signals){
            if(signal != null){
                this.signals.add(signal);
            }
        }
    }
}
