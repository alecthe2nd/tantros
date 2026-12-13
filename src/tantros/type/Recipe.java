package tantros.type;

import arc.Core;
import arc.scene.ui.layout.Table;
import mindustry.ctype.ContentType;
import mindustry.ctype.UnlockableContent;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatUnit;
import mindustry.world.meta.StatValues;
import tantros.world.meta.stats.TantrosStats;

public class Recipe extends UnlockableContent {

    public Resource cost = new Resource();

    public Resource output = new Resource();

    /**
     * Time required to craft, in ticks
     * */
    public float craftTime = 1;

    /** The heat required for each level of overheat.
     * Set to 0 to disable overheat.
     * */
    public float overheat;

    /** After heat meets the minimum requirement, excess heat will be scaled by this number. */
    public float overheatScale = 1f;

    /** Maximum possible efficiency after overheat. */
    public float maxEfficiency = 4f;

    public boolean ignoreLiquidFullness = false;

    public boolean dumpExcessItems = false;

    public boolean dumpExcessLiquids = false;

    public boolean dumpExcessPayload = false;

    public Recipe(String name){
        super(name);
        hideDatabase = true;
    }

    @Override
    public ContentType getContentType(){
        return ContentType.error;
    }

    @Override
    public void setStats(){
        stats.add(Stat.productionTime, craftTime / 60f, StatUnit.seconds);
        stats.add(Stat.input, (t) -> {
            TantrosStats.displayResource(t, this.cost, this.craftTime);
        });
        stats.add(Stat.output, (t) -> {
            TantrosStats.displayResource(t, this.output, this.craftTime);
        });

        stats.add(Stat.input, this::displayOverheat);
    }

    public void displayOverheat(Table t){
        if(this.overheat > 0) {
            t.table((t_extra) -> {
                t_extra.table((t_overheat) -> {
                    t_overheat.add(Core.bundle.get("recipe.generic.overheat.title")).left();
                    t_overheat.row();
                    StatValues.number(this.overheat, StatUnit.heatUnits, true).display(t_overheat);
                    t_overheat.add(
                            Core.bundle.get("recipe.generic.efficiency-boost.format")
                                    .replace("{0}", StatValues.fixValue(this.overheatScale * 100))
                                    .replace("{1}", StatValues.fixValue(this.maxEfficiency * 100))
                    ).left();
                }).left();
            }).left();
        }
    }
}

