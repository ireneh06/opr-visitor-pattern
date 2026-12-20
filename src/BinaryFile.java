public class BinaryFile extends File {
    private final SourceFile sourceFile;
    public BinaryFile(String name, Folder parent, int size, SourceFile sourceFile1) {
        super(name, parent, size);
        this.sourceFile = sourceFile1;
    }

    @Override
    public <R> R accept(ResourceVisitor<R> visitor) {
        return visitor.visit(this);
    }
    public SourceFile getSourceFile(){
        return sourceFile;
    }
}
