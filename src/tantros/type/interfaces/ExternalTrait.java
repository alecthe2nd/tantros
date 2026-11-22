package tantros.type.interfaces;

public class ExternalTrait<Type extends BuildingInterface> implements InterfaceKey<Type>{

    public Class<Type> type;

    public ExternalTrait(Class<Type> type){
        this.type = type;
    }

    @Override
    public Class<Type> getType() {
        return type;
    }
}
