package tantros;

import arc.Events;
import mindustry.Vars;
import mindustry.game.EventType;
import mindustry.game.EventType.*;
import mindustry.mod.Mods;
import tantros.ai.OneTimeSpawner;
import tantros.ai.spawn.SpawnType;
import tantros.gen.Burrowerc;
import tantros.graphics.overlays.SonarTracking;
import tantros.world.environment.LocalEnvIndexerOld;
import tantros.world.environment.LocalEnvTracking;
import tantros.world.meta.HealMap;

public class TantrosVars {

    public static Tantros thisMod;

    public static Mods.LoadedMod modWrapper;

    public static LocalEnvTracking envTracking;

    public static SonarTracking sonarTracking;

    public static OneTimeSpawner ambientSpawner;

    public static HealMap healMap;

    public static void load(Tantros mod){
        thisMod = mod;
        modWrapper = Vars.mods.getMod(mod.getClass());

        envTracking = new LocalEnvTracking();

        sonarTracking = new SonarTracking();
        ambientSpawner = new OneTimeSpawner(){{
            type = SpawnType.ambient;
            Events.run(Trigger.afterGameUpdate, this::trySpawn);
        }};

        Events.on(EventType.UnitDamageEvent.class, (event)->{
            if(event.unit instanceof Burrowerc burrower){
                burrower.dislodge(event.bullet);
            }
        });

        healMap = new HealMap();
    }
}
