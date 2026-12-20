import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class Folder extends Resource {
    private final List<Resource> children;
    public Folder(String name, Folder parent) {
        super(name, parent);
        children = new ArrayList<>();
    }

    @Override
    public <R> R accept(ResourceVisitor<R> visitor) {
        return visitor.visit(this);
    }

    public List<Resource> getChildren(){
        return children;
    }
}
