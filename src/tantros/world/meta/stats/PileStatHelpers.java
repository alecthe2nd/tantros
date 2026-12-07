package tantros.world.meta.stats;

import arc.Core;
import arc.func.Boolf;
import arc.func.Floatf;
import arc.scene.ui.layout.Cell;
import arc.struct.ObjectFloatMap;
import arc.util.Nullable;
import arc.util.Scaling;
import arc.util.Strings;
import mindustry.Vars;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.ui.Styles;
import mindustry.world.meta.StatUnit;
import mindustry.world.meta.StatValue;
import mindustry.world.meta.StatValues;
import tantros.world.consumers.ConsumePile;

public class PileStatHelpers {

    public static StatValue itemEffMultiplier(Floatf<Item> efficiency, float timePeriod, Boolf<Item> filter) {
        return itemEffMultiplier(efficiency, timePeriod, filter, null);
    }

    public static StatValue itemEffMultiplier(Floatf<Item> efficiency, float timePeriod, Boolf<Item> filter, @Nullable ObjectFloatMap<Item> itemDurationMultipliers) {
        return (table) -> {
            if (table.getCells().size > 0) {
                ((Cell<?>)table.getCells().peek()).growX();
            }

            table.row();
            table.table((c) -> {
                for(Item item : Vars.content.items().select((i) -> filter.get(i) && i.unlockedNow() && !i.isHidden())) {
                    float timeMultiplier = itemDurationMultipliers == null ? 1.0F : itemDurationMultipliers.get(item, 1.0F);
                    float time = 1.0F / (timePeriod * timeMultiplier / 60.0F);
                    c.table(Styles.grayPanel, (b) -> {
                        b.image(item.uiIcon).size(40.0F).pad(10.0F).left().scaling(Scaling.fit);
                        b.add(item.localizedName + (timePeriod > 0.0F ? "\n[lightgray]" + Strings.autoFixed(time, time < 0.01F ? 4 : 2) + StatUnit.perSecond.localized() : "")).left().grow();
                        b.add("[stat]" + Core.bundle.format("stat.efficiency", StatValues.fixValue(efficiency.get(item) * 100.0F))).right().pad(10.0F).padRight(15.0F);
                    }).growX().pad(5.0F).row();
                }

            }).growX().colspan(table.getColumns()).row();
        };
    }

    public static StatValue liquidEffMultiplier(ConsumePile.LiquidPileRules rules, Boolf<Liquid> filter) {
        return (table) -> {
            if (table.getCells().size > 0) {
                ((Cell<?>)table.getCells().peek()).growX();
            }

            table.row();
            table.table((c) -> {
                for(Liquid liquid : Vars.content.liquids().select((l) -> filter.get(l) && l.unlockedNow() && !l.isHidden())) {
                    c.table(Styles.grayPanel, (b) -> {
                        b.add(StatValues.displayLiquid(liquid, rules.consumptionProv().get(liquid) * 60, true)).pad(10.0F).left().grow();
                        b.add("[stat]" + Core.bundle.format("stat.efficiency", StatValues.fixValue(rules.efficiencyProv().get(liquid) * 100.0F))).right().pad(10.0F).padRight(15.0F);
                    }).growX().pad(5.0F).row();
                }

            }).growX().colspan(table.getColumns()).row();
        };
    }
}
