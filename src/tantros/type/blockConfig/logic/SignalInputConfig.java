package tantros.type.blockConfig.logic;

import org.jline.utils.Log;
import tantros.type.blockConfig.BlockConfig;

public class SignalInputConfig implements BlockConfig {

    public String inputStateName = "";

    public boolean[] dir = new boolean[]{false, false, false, false};

    public int bandwidth = 4;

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
            Log.warn("Failed to set input directions: Passed in array is too small.");
        }
        set(other[0], other[1], other[2], other[3]);
    }

    public void setInv(boolean[] other){
        if(other.length < 4){
            Log.warn("Failed to set input directions: Passed in array is too small.");
        }
        set(!other[0], !other[1], !other[2], !other[3]);
    }

}
