package tantros.world.environment;

import arc.math.geom.QuadTree;
import arc.math.geom.Rect;
import arc.util.pooling.Pool;

public class LocalEnvIndexer {

    public QuadTree<Emitter> quadTree = new QuadTree<>(new Rect(0,0,0,0));

    public static class Emitter implements Pool.Poolable, QuadTree.QuadTreeObject {

        @Override
        public void hitbox(Rect out) {

        }

        @Override
        public void reset() {

        }
    }

}
