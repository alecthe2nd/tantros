package tantros.type.buildingState.logic;

import arc.util.io.Reads;
import arc.util.io.Writes;
import arc.util.pooling.Pools;
import mindustry.content.Items;
import mindustry.io.TypeIO;
import tantros.io.TantrosTypeIO;
import tantros.type.buildConfig.CopySchematicState;
import tantros.type.buildConfig.SetParseType;
import tantros.type.buildingState.BuildingState;
import tantros.world.blocks.BlockExtended;

public class SignalParserState implements BuildingState {

    private Object parseType = Items.copper;
    public boolean dirty = false;


    public Object getParseType() {
        if(parseType instanceof TypeIO.Boxed<?> boxed){
            parseType = boxed.unbox();
        }
        return parseType;
    }

    public void setParseType(Object parseType) {
        this.parseType = parseType;
    }

    @Override
    public <E> void onConfig(BlockExtended.BuildExtended owner, E config) {
        if(config instanceof SetParseType parse){
            setParseType(parse.getParseType());
            dirty = true;
            Pools.free(parse);
        }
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
    public String getName() {
        return "SignalParserState";
    }

    @Override
    public int getVersion() {
        return 1;
    }

    @Override
    public void write(Writes write) {
        TantrosTypeIO.writeObject(write, this.getParseType());
    }

    @Override
    public void writeSchematic(BlockExtended.BuildExtended build, CopySchematicState.PointWrites write) {
        TantrosTypeIO.writeObject(write, this.getParseType());
    }

    @Override
    public void read(Reads read) {
         this.setParseType(TantrosTypeIO.readObjectBoxed(read, true));
    }

    @Override
    public void readSchematic(BlockExtended.BuildExtended build, CopySchematicState.PointReads read) {
        this.setParseType(TantrosTypeIO.readObjectBoxed(read, true));
    }

    @Override
    public void reset() {
        setParseType(Items.copper);
    }
}
