package tantros.io;

import arc.math.geom.Point2;
import arc.math.geom.Vec2;
import arc.struct.IntSeq;
import arc.struct.Seq;
import arc.util.ArcRuntimeException;
import arc.util.Nullable;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.ai.UnitCommand;
import mindustry.content.TechTree;
import mindustry.ctype.Content;
import mindustry.ctype.ContentType;
import mindustry.ctype.UnlockableContent;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.gen.Groups;
import mindustry.gen.Unit;
import mindustry.io.TypeIO;
import mindustry.logic.LAccess;
import tantros.logic.sense.CustomSense;
import tantros.type.buildingState.logic.signalling.Signal;

import static mindustry.Vars.content;
import static mindustry.Vars.world;

public class TantrosTypeIO {
    /** Possible Types of written objects. */
    public static final byte
            vanillaType = 0,
            customSenseType = 1,
            signalNoise = 2;

    /** Write an object, prepending its {@code ObjectType}. */
    public static void writeObject(Writes write, Object object){
        if(object instanceof CustomSense s){
            write.b(customSenseType);
            write.str(s.name);
        }else if(object == Signal.NOISE) {
            write.b(signalNoise);
        }else {
                write.b(vanillaType);
                TypeIO.writeObject(write, object);
        }
    }

    public static @Nullable Object readObject(Reads read){
        return readObjectBoxed(read, false);
    }

    /** Reads an object, but optionally boxes buildings. */
    public static @Nullable Object readObjectBoxed(Reads read, boolean box){
        return readObject(read, box, null);
    }

    public static @Nullable Object readObject(Reads read, boolean box, @Nullable TypeIO.ContentMapper mapper){
        return readObject(read, box, mapper, false);
    }

    public static @Nullable Object readObjectSafe(Reads read){
        return readObject(read, false, null, true);
    }

    public static @Nullable Object readObject(Reads read, boolean box, @Nullable TypeIO.ContentMapper mapper, boolean safe){
        return readObject(read, box, mapper, safe, true);
    }

    public static @Nullable Object readObject(Reads read, boolean box, @Nullable TypeIO.ContentMapper mapper, boolean safe, boolean allowArrays){
        byte type = read.b();
        return readObject(read, box, mapper, safe, allowArrays, type);
    }

    public static @Nullable Object readObject(Reads read, boolean box, @Nullable TypeIO.ContentMapper mapper, boolean safe, boolean allowArrays, byte type){

        return switch(type){
            case vanillaType -> TypeIO.readObject(read, box, mapper, safe, allowArrays);
            case customSenseType -> CustomSense.named.get(read.str());
            case signalNoise -> Signal.NOISE;
            default -> throw new IllegalArgumentException("Unknown object type: " + type);
        };
    }

    public static TypeIO.BuildingBox readBoxedBuilding(Reads reads){
        return new TypeIO.BuildingBox(reads.i());
    }

}
