package tantros.world.environment;

import arc.Core;
import arc.Events;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.geom.Position;
import arc.math.geom.QuadTree;
import arc.math.geom.Rect;
import arc.math.geom.Vec2;
import arc.struct.ObjectMap;
import arc.struct.Seq;
import arc.util.Log;
import arc.util.Tmp;
import arc.util.pooling.Pool;
import arc.util.pooling.Pools;
import mindustry.Vars;
import mindustry.game.EventType;
import mindustry.graphics.Layer;
import mindustry.type.Planet;
import tantros.world.BuildingIndexer;
import tantros.world.blocks.effect.GenericProjector;
import tantros.world.blocks.effect.projector.EnvEmitter;
import tantros.world.blocks.effect.projector.ProjectorEmitter;

import static arc.Core.camera;

public class LocalEnvTracking {

    public static final Rect tempRect = new Rect();

    public static final Seq<Emitter> tempHits = new Seq<>();

    public static final Seq<Emitter> tempEmits = new Seq<>();

    public QuadTree<Emitter> quadTree = new QuadTree<>(new Rect(0,0,0,0));

    public ObjectMap<GenericProjector.GenericProjectorBuild, Seq<Emitter>> legacyIndex = new ObjectMap<>();

    public BuildingIndexer<GenericProjector.GenericProjectorBuild> legacyIndexer = new BuildingIndexer<>(GenericProjector.GenericProjectorBuild.class){{
        buildCondition = LocalEnvTracking::isLegacyEmitter;
    }

        @Override
        protected void add(GenericProjector.GenericProjectorBuild build) {
            for(ProjectorEmitter<?> emitter: build.getBlock().emitters) {
                if(emitter instanceof EnvEmitter envEmitter) {
                    LegacyEmitter emitterWrap = Pools.obtain(LegacyEmitter.class, LegacyEmitter::new);
                    emitterWrap.proj = build;
                    emitterWrap.emitter = envEmitter;
                    LocalEnvTracking.this.add(emitterWrap);
                    Seq<Emitter> emitters = legacyIndex.get(build, Seq::new);
                    emitters.add(emitterWrap);
                    legacyIndex.put(build, emitters);
                }
            }
        }

        @Override
        protected void remove(GenericProjector.GenericProjectorBuild build) {
            tempEmits.clear();
            Seq<Emitter> emitters = legacyIndex.get(build, tempEmits);
            for(Emitter emitter: emitters) {
                LocalEnvTracking.this.remove(emitter);
                Pools.free(emitter);
            }
            emitters.clear();
        }
    };

    public LocalEnv defaultEnv = LocalEnv.obtain();

    public LocalEnvTracking(){
        Events.on(EventType.ResetEvent.class, this::onResetEvent);
        Events.run(EventType.Trigger.update, this::update);
        Events.run(EventType.Trigger.draw, this::draw);
        Events.on(EventType.WorldLoadEndEvent.class, (e)->{
            quadTree.clear();
            Vars.world.getQuadBounds(quadTree.bounds);
            defaultEnv.replaceWith(Vars.state.getPlanet().defaultEnv);
            Log.log(Log.LogLevel.info, "[LocalEnvTracking] Loaded default env" + defaultEnv + " - " + defaultEnv.liquids);
        });
    }

    public LocalEnv get(float x, float y){
        LocalEnv env = LocalEnv.obtain();
        tempHits.clear();
        tempRect.setCentered(x, y, Vars.tilesize);
        quadTree.intersect(tempRect, tempHits);
        for(Emitter emitter : tempHits){
            if(emitter.inRange(x, y)){
                LocalEnv emitted = emitter.emittedEnv();
                env.mergeIn(emitted);
                Pools.free(emitted);
            }
        }
        if(tempHits.isEmpty()) {
            env.replaceWith(defaultEnv);
        }
        return env;
    }

    public void add(Emitter emitter){
        quadTree.insert(emitter);
    }

    public void remove(Emitter emitter){
        quadTree.remove(emitter);
    }

    public void onResetEvent(EventType.ResetEvent event){
        this.clear();
    }

    public void clear(){
        quadTree.clear();
    }

    public void draw(){
        if(Core.settings.getBool("debug-env-renderer")) {
            Draw.z(Layer.overlayUI);
            Lines.stroke(1f);

            quadTree.intersect(camera.bounds(Tmp.r1), s -> {
                s.hitbox(Tmp.r2);
                Draw.color(Color.green);
                Lines.rect(Tmp.r2);
            });

            Draw.reset();
        }
    }

    public void update(){
        Planet planet = Vars.state.getPlanet();
        if(planet != null){
            this.defaultEnv.replaceWith(planet.defaultEnv);
        }

        tempEmits.clear();
        quadTree.getObjects(tempEmits);
        quadTree.clear();
        tempEmits.each(quadTree::insert);
    }

    public interface Emitter extends Pool.Poolable, QuadTree.QuadTreeObject {

        Vec2 tempV1 = new Vec2();

        boolean inRange(Position pos);

        default boolean inRange(float x, float y){
            tempV1.set(x, y);
            return this.inRange(tempV1);
        }

        LocalEnv emittedEnv();

    }

    public static class LegacyEmitter implements Emitter {

        public GenericProjector.GenericProjectorBuild proj;

        public EnvEmitter emitter;

        @Override
        public void hitbox(Rect out) {
            out.setCentered(proj.x, proj.y, emitter.maxRange() * 2);
        }

        @Override
        public boolean inRange(Position pos) {
            return emitter.inRange(proj, pos);
        }

        @Override
        public LocalEnv emittedEnv() {
            return emitter.env(proj);
        }

        @Override
        public void reset() {
            proj = null;
            emitter = null;
        }
    }

    public static boolean isLegacyEmitter(GenericProjector.GenericProjectorBuild build){
        if(build.block instanceof GenericProjector proj){
            for(ProjectorEmitter<?> emitter: proj.emitters){
                if(emitter instanceof EnvEmitter){
                    return true;
                }
            }
        }
        return false;
    }

}
