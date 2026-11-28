package tantros.world.blocks.effect.projector;

import arc.graphics.Color;
import arc.math.geom.Intersector;
import arc.math.geom.Position;
import arc.util.pooling.Pools;
import tantros.world.blocks.effect.GenericProjector.GenericProjectorBuild;
import tantros.world.environment.LocalEnv;

public class EnvEmitter extends FieldEmitter<EnvEmitter> {

    public LocalEnv env;

    public boolean init;

    public int sides = 4;

    public float fieldRotation = 0f;

    @Override
    public void effect(GenericProjectorBuild projector) {

    }

    public LocalEnv env(GenericProjectorBuild build){
        final LocalEnv tmpEnv = LocalEnv.obtain();
        if(env != null){
            tmpEnv.replaceWith(env);
        } else if (build.block.hasLiquids) {
            tmpEnv.liquids.clear();
            build.liquids.each((liquid, amount) -> tmpEnv.liquids.add(liquid));
        }
        return tmpEnv;
    }

    @Override
    public EnvEmitter self() {
        return this;
    }

    @Override
    public float maxRange() {
        return range;
    }

    @Override
    public Color color(GenericProjectorBuild build) {
        LocalEnv emittedEnv = env(build);
        Color color = Color.white;
        if (emittedEnv != null){
            color = emittedEnv.computeColor();
            Pools.free(emittedEnv);
        }
        return color;
    }

    @Override
    public int sides(GenericProjectorBuild build) {
        return sides;
    }

    @Override
    public float fieldRotation(GenericProjectorBuild build) {
        return fieldRotation;
    }

    @Override
    public float flash(GenericProjectorBuild build) {
        return 1 - build.efficiency;
    }

    @Override
    public boolean inRange(GenericProjectorBuild projector, Position pos) {
        return Intersector.isInRegularPolygon(sides(projector), projector.x, projector.y, range(projector), fieldRotation(projector), pos.getX(), pos.getY());
    }

    @Override
    public float range(GenericProjectorBuild projector) {
        return super.range(projector) * projector.warmup();
    }
}
