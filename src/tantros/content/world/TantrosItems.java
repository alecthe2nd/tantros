package tantros.content.world;

import arc.graphics.Color;
import mindustry.content.Items;
import mindustry.type.Item;

public class TantrosItems {
    public static Item
    bluecyst,
    redcyst
    ;

    public static void load(){
        bluecyst = new Item("bluecyst", Color.valueOf("4d426a")){{
            flammability = 0.9f;
            buildable = false;
            alwaysUnlocked = true;
        }};

        redcyst = new Item("redcyst", Color.valueOf("7e564a")){{
            flammability = 0.6f;
            explosiveness = 0.5f;
            buildable = false;
            alwaysUnlocked = true;
        }};
    }
}
