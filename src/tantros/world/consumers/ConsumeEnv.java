package tantros.world.consumers;

import arc.util.pooling.Pools;
import mindustry.gen.Building;
import mindustry.world.consumers.Consume;
import mindustry.world.meta.Stats;
import tantros.TantrosVars;
import tantros.world.meta.stats.TantrosStats;
import tantros.world.environment.LocalEnv;

public class ConsumeEnv extends Consume {

    public LocalEnv env;
    public float multiplier = 1f;

    public ConsumeEnv(LocalEnv env){
        this.env = env;
    }

    public ConsumeEnv setMultiplier(float multiplier){
        this.multiplier = multiplier;
        return this;
    }

    @Override
    public float efficiency(Building build){
        LocalEnv localEnv = TantrosVars.envTracking.get(build.x, build.y);
        boolean met = localEnv.meets(env);
        Pools.free(localEnv);
        return (met)? 1.0f: 0.0f;
    }

    @Override
    public float efficiencyMultiplier(Building build){
        return multiplier;
    }

    @Override
    public void display(Stats stats) {
        stats.add(TantrosStats.requiredEnvironments, TantrosStats.liquidEnvironmentReq(env));
    }


}
