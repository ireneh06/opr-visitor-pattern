import java.util.List;

public class ComputeSizeVisitor implements ResourceVisitor<Void>{
    private final boolean includeBinary;
    private int size = 0;

    public ComputeSizeVisitor(boolean includeBinary) {
        this.includeBinary = includeBinary;
    }

    @Override
    public Void visit(Folder folder) {
        for(Resource c: folder.getChildren()){
            c.accept(this);
        }
        return null;

    }

    @Override
    public Void visit(SourceFile file) {
        size += file.size;
        return null;
    }

    @Override
    public Void visit(BinaryFile file) {
        if(includeBinary)
            size += file.size;
        return null;
    }

    public int getSize(){
        return size;
    }
}
