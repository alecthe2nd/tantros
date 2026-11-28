package tantros.world.blocks.production;

import arc.util.pooling.Pools;
import mindustry.type.Liquid;
import mindustry.world.blocks.production.GenericCrafter;
import tantros.TantrosVars;
import tantros.world.environment.LocalEnv;
import tantros.world.environment.LocalEnvTracking;

public class EnvCrafter extends GenericCrafter {

    public LocalEnv minimumEnv;

    public LocalEnv localEnv = LocalEnv.obtain();

    public EnvCrafter(String name) {
        super(name);
    }

    public class EnvCrafterBuild extends GenericCrafterBuild{

        @Override
        public boolean shouldConsume() {

            return super.shouldConsume() && (localEnv == null || localEnv.meets(minimumEnv));
        }

        @Override
        public void updateTile() {
            LocalEnv emitted = TantrosVars.envTracking.get(this.x, this.y);
            localEnv.replaceWith(emitted);
            Pools.free(emitted);
            super.updateTile();
        }
    }
}
