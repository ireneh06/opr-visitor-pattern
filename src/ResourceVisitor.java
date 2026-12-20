public interface ResourceVisitor<R> {
    R visit(Folder folder);
    R visit(SourceFile file);
    R visit(BinaryFile file);
}
