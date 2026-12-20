public class SourceFile extends File{
    private BinaryFile binaryFile;

    public SourceFile(String name, Folder parent, int size, BinaryFile binaryFile) {
        super(name, parent, size);
        this.binaryFile = binaryFile;
    }

    public SourceFile(String name, Folder parent, int size) {
        super(name, parent, size);
        this.binaryFile = null;
    }
    public BinaryFile getBinaryFile(){
        return binaryFile;
    }
    public void setBinaryFile(BinaryFile file){
        binaryFile = file;
    }

    @Override
    public <R> R accept(ResourceVisitor<R> visitor) {
        return visitor.visit(this);
    }
}
