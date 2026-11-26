package tantros.type.effect;

import arc.func.Cons;
import arc.scene.ui.layout.Table;
import tantros.world.blocks.BlockExtended;

public class DisplaysStats extends StatDisplayEffect{

    public Cons<Table> statsSource;

    public DisplaysStats(String name, Cons<Table> statsSource){
        this(statsSource);
        bundle = "block-ability." + name;
    }
    public DisplaysStats(Cons<Table> statsSource){
        this.statsSource = statsSource;
    }

    @Override
    public void addStats(Table t) {
        super.addStats(t);
        statsSource.get(t);
    }

    @Override
    public void update(BlockExtended.BuildExtended build) {

    }
}
