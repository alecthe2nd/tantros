package tantros.type.buildingState.logic.signalling;

import arc.util.io.Reads;
import arc.util.io.Writes;
import arc.util.pooling.Pools;
import tantros.type.blockConfig.logic.SignalOutputConfig;
import tantros.type.buildingState.BuildingState;
import tantros.world.blocks.BlockExtended;

public class SignalOutputState implements BuildingState {

    SignalOutputConfig config;

    public Signal[] signals;

    public String currentLinkName = "";

    public boolean dirty = false;

    public SignalOutputState(SignalOutputConfig config){
        this.config = config;
    }

    @Override
    public void initState(BlockExtended ownerType, BlockExtended.BuildExtended owner) {
        signals = new Signal[config.bandwidth];
    }

    @Override
    public void onRemove(BlockExtended.BuildExtended build) {
        //build index
        stopSignal();
    }

    @Override
    public boolean isTransient() {
        return false;
    }

    @Override
    public String getName() {
        return "SignalOutputState";
    }

    @Override
    public int getVersion() {
        return 0;
    }

    @Override
    public void write(Writes write) {
        write.i(signals.length);
        for(Signal signal: signals) {
            Signal.writeSignal(write, signal);
        }
    }

    @Override
    public void read(Reads read) {
        int size = read.i();
        for(int i = 0; i < size; i++) {
            Signal sig = Signal.readSignal(read);
            if(i < signals.length){
                signals[i] = sig;
            } else {
                if(sig != null)Pools.free(sig);
            }
        }
    }

    @Override
    public void reset() {
        dirty = false;
    }

    public Signal get(int layer){
        if(layer >= config.bandwidth || layer < 0) return null;
        return signals[layer];
    }

    /**Switches the output signal to exactly one signal*/
    public void startSignal(BlockExtended.BuildExtended build, Object data){
        startSignal(build, data, 0);
    }

    /**Switches the output signal to exactly one signal*/
    public void startSignal(BlockExtended.BuildExtended build, Object data, int layer){
        stopSignal(layer);
        if(layer >= config.bandwidth || layer < 0) return;
        signals[layer] = Signal.newSignal(build, data, layer);
        this.dirty = true;
    }

    /**Ends all signals.*/
    public void stopSignal(){
        for(int i = 0; i < signals.length; i++){
            stopSignal(i);
        }
        this.dirty = true;
    }

    /**Ends a signal.*/
    public void stopSignal(int layer){
        if(layer < 0 || layer >= signals.length || signals[layer] == null) return;
        Pools.free(signals[layer]);
        signals[layer] = null;
        this.dirty = true;
    }
}
