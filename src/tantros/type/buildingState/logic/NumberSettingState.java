package tantros.type.buildingState.logic;

import arc.util.io.Reads;
import arc.util.io.Writes;
import arc.util.pooling.Pools;
import tantros.type.buildConfig.CopySchematicState;
import tantros.type.buildConfig.SetDouble;
import tantros.type.buildingState.BuildingState;
import tantros.world.blocks.BlockExtended;

public class NumberSettingState implements BuildingState {

    public double number = 0;

    public boolean dirty = true;

    @Override
    public String getName() {
        return "NumberSettingState";
    }

    @Override
    public int getVersion() {
        return 0;
    }

    @Override
    public boolean isTransient() {
        return false;
    }

    @Override
    public boolean isSchematicCopiable() {
        return true;
    }

    @Override
    public void read(Reads read) {
        dirty = read.bool();
        number = read.d();
    }

    @Override
    public void readSchematic(BlockExtended.BuildExtended build, CopySchematicState.PointReads read) {
        number = read.d();
    }

    @Override
    public void write(Writes write) {
        write.bool(dirty);
        write.d(number);
    }

    @Override
    public void writeSchematic(BlockExtended.BuildExtended build, CopySchematicState.PointWrites write) {
        write.d(number);
    }

    @Override
    public void reset() {
        number = 0;
    }

    @Override
    public <E> void onConfig(BlockExtended.BuildExtended owner, E config) {
        if(config instanceof SetDouble numberConfig){
            this.number = numberConfig.number;
            this.dirty = true;
            Pools.free(numberConfig);
        }
    }
}
