package tantros.logic.operations;

import arc.func.Func;
import arc.struct.Seq;


public class UnaryOperation<T> extends Operation {

    Class<T> type;

    Func<T, Object> operation;

    public UnaryOperation(String name, Class<T> type, Func<T, Object> operation) {
        super(name, 1);
        this.type = type;
        this.operation = operation;

    }

    @Override
    public boolean acceptsParams(Seq<Object> params) {
        if(params.size != 1) return false;
        Object paramRaw = params.first();
        return type.isInstance(paramRaw);
    }

    @Override
    public Object operate(Seq<Object> params) {
        if(params.size != 1) return null;
        return operation.get(type.cast(params.first()));
    }
}
