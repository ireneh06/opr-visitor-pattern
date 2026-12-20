import java.util.Objects;

public abstract class Resource {
    private final String name;
    private final Folder parent;

    public Resource(String name, Folder parent) {
        this.name = name;
        this.parent = parent;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Resource o)) return false;
        return Objects.equals(name, o.name) && Objects.equals(parent, o.parent);
    }
    @Override
    public int hashCode() {
        return Objects.hash(name, parent);
    }

    public Folder getParent(){
        return parent;
    }
    public String getName(){
        return name;
    }

    public abstract <R> R accept(ResourceVisitor<R> visitor);

}
