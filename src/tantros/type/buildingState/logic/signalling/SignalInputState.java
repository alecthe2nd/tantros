package tantros.type.buildingState.logic.signalling;

import arc.Core;
import arc.func.Cons;
import arc.func.Cons2;
import arc.scene.ui.layout.Table;
import arc.util.io.Reads;
import arc.util.io.Writes;
import arc.util.pooling.Pools;
import mindustry.graphics.Pal;
import mindustry.ui.Bar;
import tantros.type.blockConfig.logic.SignalInputConfig;
import tantros.type.buildConfig.UpdateSignal;
import tantros.type.buildingState.BuildingState;
import tantros.ui.UIUtil;
import tantros.world.blocks.BlockExtended;

import java.util.Arrays;

public class SignalInputState implements BuildingState {

    public SignalInputConfig config;

    public boolean[] allowed = new boolean[4];
    public Signal[][] signals = new Signal[4][];

    public boolean dirty = true;

    public SignalInputState(SignalInputConfig config){
        this.config = config;
    }

    @Override
    public void initState(BlockExtended ownerType, BlockExtended.BuildExtended owner) {
        for(int i = 0; i < signals.length; i++){
            signals[i] = new Signal[config.bandwidth];
        }
        System.arraycopy(this.config.dir, 0 ,this.allowed, 0, 4);
    }

    @Override
    public void onRemove(BlockExtended.BuildExtended build) {
        //build index
        for(Signal[] signalArr: signals){
            for(Signal signal: signalArr){
                if(signal != null)Pools.free(signal);
            }
        }
    }

    @Override
    public <E> void onConfig(BlockExtended.BuildExtended owner, E config) {
        if(config instanceof UpdateSignal updateSignal){
            int dir = updateSignal.dir;
            if(dir >= 0 && dir < 4) {
                for(int i = 0; i < signals[dir].length; i++){
                    if(signals[dir][i] != null) Pools.free(signals[dir][i]);
                    signals[dir][i] = null;
                }
                for(Signal signal: updateSignal.signals){
                    if(signal != null) {
                        int layer = signal.layer;
                        if (layer >= 0 && layer < signals[dir].length) {
                            Signal prev = signals[dir][layer];
                            if (prev == null) {
                                signals[dir][layer] = signal;
                            } else {
                                if (prev.getData() != Signal.NOISE) {
                                    signals[dir][layer] = Signal.toNoise(prev);
                                    Pools.free(prev);
                                }
                            }
                        }
                    }
                }
                Pools.free(updateSignal);
                dirty = true;
            }
        }
    }

    @Override
    public boolean isTransient() {
        return false;
    }

    @Override
    public String getName() {
        return "SignalInputState";
    }

    @Override
    public int getVersion() {
        return 0;
    }

    @Override
    public void write(Writes write) {
        for (Signal[] value : signals) {
            write.i(value.length);
            for (Signal signal : value) {
                Signal.writeSignal(write, signal);
            }
        }
        write.bool(dirty);
    }

    @Override
    public void read(Reads read) {
        for(int dir = 0; dir < 4; dir++){
            int size = read.i();
            for(int i = 0; i < size; i++){
                Signal sig = Signal.readSignal(read);
                if(i < signals[dir].length){
                    signals[dir][i] = sig;
                } else {
                    if(sig != null)Pools.free(sig);
                }
            }
        }
        /*dirty = */read.bool();
    }

    @Override
    public void reset() {
        for (Signal[] dir : signals) {
            for(int i = 0; i < dir.length; i++){
                if(dir[i] != null) Pools.free(dir[i]);
                dir[i] = null;
            }
        }
    }

    /** Fetches a signal from a given layer and direction.*/
    public Signal get(int layer, int dir){
        if(dir < 0 || dir > 3 || layer < 0 || layer >= signals[dir].length) return null;
        return signals[dir][layer];
    }

    /** Fetches a signal from a given layer, determining the direction based on priority.*/
    public Signal get(int layer){
        for(int baseDir = 0; baseDir < 4; baseDir++){
            int dir = ((baseDir + 2) % 4);
            if(layer >= 0 && layer < signals[dir].length && signals[dir][layer] != null){
                return signals[dir][layer];
            }
        }
        return null;
    }

    public void doOperation(Cons2<Object, Integer> cons, Cons<Integer> fail, boolean doNoise){
        for(int layer = 0; layer < config.bandwidth; layer++){
            Object found = null;
            for(int baseDir = 0; baseDir < 4; baseDir++){
                int dir = ((baseDir + 2) % 4);
                if(layer < signals[dir].length && signals[dir][layer] != null){
                    if (found == null){
                        found = signals[dir][layer].getData();
                        if(!doNoise) break;
                    }else {
                        found = Signal.NOISE;
                    }
                }
            }
            if(found != null){
                cons.get(found, layer);
            } else {
                fail.get(layer);
            }
        }
    }

    public void doOperation(Cons<Integer> cons){
        for(int layer = 0; layer < config.bandwidth; layer++){
            for(int dir = 0; dir < 4; dir++){
                cons.get(layer);
            }
        }
    }

    public void clear(int dir){
        for(int i = 0; i < this.signals[dir].length; i++){
            if(signals[dir][i] != null) {
                Pools.free(signals[dir][i]);
                signals[dir][i] = null;
                this.dirty = true;
            }
        }
    }

    public void resetAllowed(){
        for(int dir = 0; dir < 4; dir++){
            if(config.dir[dir] != allowed[dir]){
                allowed[dir] = config.dir[dir];
                this.dirty = true;
            }
            if(!allowed[dir]) this.clear(dir);
        }
    }

    public void setAllAllowed(boolean val){
        for(int dir = 0; dir < 4; dir++) {
            if(allowed[dir] != val) {
                dirty = true;
                allowed[dir] = val;
            }
            if(!allowed[dir]) this.clear(dir);
        }
    }
}
