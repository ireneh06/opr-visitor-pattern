import java.util.ArrayList;

public class CompileVisitor implements ResourceVisitor<Void> {

    @Override
    public Void visit(Folder folder) {
        for (Resource c : new ArrayList<>(folder.getChildren())) {
            c.accept(this);
        }
        return null;
    }

    @Override
    public Void visit(SourceFile file) {
        if(file.getBinaryFile() == null){
            BinaryFile binary = new BinaryFile(file.getName() +".binary", file.getParent(), file.size*2,file);
            file.getParent().getChildren().add(binary);
            file.setBinaryFile(binary);
        }
        return null;
    }

    @Override
    public Void visit(BinaryFile file) {
        return null;
    }
}
