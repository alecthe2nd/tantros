package tantros.world.environment;

import arc.graphics.Color;
import arc.struct.ObjectSet;
import arc.util.pooling.Pool;
import arc.util.pooling.Pools;
import mindustry.content.Liquids;
import mindustry.type.Liquid;
import mindustry.world.meta.Env;

public class LocalEnv implements Pool.Poolable {

    public static final Color c1 = new Color();

    protected LocalEnv(){
    }

    public ObjectSet<Liquid> liquids = new ObjectSet<>();

    public boolean isWater(){
        return liquids.contains(Liquids.water);
    }

    public boolean isSpace(){
        return liquids.isEmpty();
    }

    public void mergeIn(LocalEnv env){
        for (Liquid liq : env.liquids){
            this.liquids.add(liq);
        }
    }

    public void mergeIn(int env){
        if((env & Env.space) > 0){
            return;
        }
        if((env & Env.oxygen) > 0){
            liquids.add(Liquids.ozone);
            liquids.add(Liquids.nitrogen);
        }
        if((env & Env.scorching) > 0){
            liquids.add(Liquids.nitrogen);
        }
        if((env & Env.underwater) > 0){
            liquids.add(Liquids.water);
        }
    }

    public void replaceWith(LocalEnv env){
        liquids.clear();
        mergeIn(env);
    }

    public void replaceWith(int env){
        liquids.clear();
        this.mergeIn(env);
    }

    public Color computeColor(){
        ObjectSet.ObjectSetIterator<Liquid> iter = this.liquids.iterator();
        switch (liquids.size){
            case 1:
                return liquids.first().color;
            case 2:
                Liquid first = iter.next();
                Liquid second = iter.next();
                c1.set(first.color).lerp(second.color, 0.5f);
                return c1;
            default:
                return Color.white;
        }
    }

    public static LocalEnv with(int env){
        LocalEnv newEnv = LocalEnv.obtain();
        newEnv.replaceWith(env);
        return newEnv;
    }

    public static LocalEnv with(Liquid... liquids){
        LocalEnv newEnv = LocalEnv.obtain();
        for(Liquid liq: liquids){
            newEnv.liquids.add(liq);
        }
        return newEnv;
    }

    public boolean meets(LocalEnv requirement){
        for(Liquid liquid : requirement.liquids){
            if(!liquids.contains(liquid)) return false;
        }
        return true;
    }

    public static LocalEnv obtain(){
        return Pools.obtain(LocalEnv.class, LocalEnv::new);
    }

    @Override
    public void reset() {
        liquids.clear();
    }
}
