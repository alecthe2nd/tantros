package tantros.logic.sense;

import arc.struct.ObjectMap;
import arc.struct.Seq;
import mindustry.logic.Senseable;

public class CustomSense {
    public static final Seq<CustomSense> all = new Seq<>();
    public static final ObjectMap<String, CustomSense> named = new ObjectMap<>();

    public static final CustomSense
        pressure = new CustomSense("pressure"),
        maxPressure = new CustomSense("max-pressure")
            ;


    public CustomSense(String name){
        this.name = name;
        all.add(this);
        named.put(name, this);
    }

    public String name;

    public interface CustomSenseable extends Senseable{

        default double sense(CustomSense sensor){
            return Double.NaN;
        }

        default Object senseObject(CustomSense sensor){
            return noSensed;
        }

    }
}
