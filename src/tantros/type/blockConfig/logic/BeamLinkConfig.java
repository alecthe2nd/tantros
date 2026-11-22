package tantros.type.blockConfig.logic;

import arc.func.Boolf2;
import mindustry.gen.Building;
import org.jline.utils.Log;
import tantros.type.blockConfig.BlockConfig;
import tantros.type.blockConfig.StateNameHolder;
import tantros.type.buildingState.logic.signalling.BeamLinkState;
import tantros.world.blocks.BlockExtended;

public class BeamLinkConfig implements BlockConfig, StateNameHolder<BeamLinkState> {

    public static final Boolf2<BlockExtended.BuildExtended, Building> defaultCondition = (a, b)->true;


    public int range = 3;

    public Boolf2<BlockExtended.BuildExtended, Building> condition = defaultCondition;

    public boolean[] dir = new boolean[4];

    public String beamStateName = "";

    @Override
    public void apply(BlockExtended block) {
        boolean all = true;
        boolean none = true;
        for(boolean b: dir){
            all &= b;
            none &= !b;
            if(!none && !all) break;
        }
        if(!all && !none){
            block.rotate = true;
        }
    }

    public void set(boolean front, boolean left, boolean back, boolean right){
        dir[0] = front;
        dir[1] = left;
        dir[2] = back;
        dir[3] = right;
    }

    public void setAll(boolean b){
        this.set(b, b, b, b);
    }

    public void set(boolean[] other){
        if(other.length < 4){
            Log.warn("Failed to set beam directions: Passed in array is too small.");
        }
        set(other[0], other[1], other[2], other[3]);
    }

    public void setInv(boolean[] other){
        if(other.length < 4){
            Log.warn("Failed to set beam directions: Passed in array is too small.");
        }
        set(!other[0], !other[1], !other[2], !other[3]);
    }

    @Override
    public String getName(Class<BeamLinkState> type) {
        return this.beamStateName;
    }

    @Override
    public Class<BeamLinkState> getType() {
        return BeamLinkState.class;
    }
}
