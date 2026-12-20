public abstract class File extends Resource{
    final int size;
    public File(String name, Folder parent, int size) {
        super(name, parent);
        this.size = size;
    }

}
