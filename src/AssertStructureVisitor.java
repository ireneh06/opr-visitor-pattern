import java.util.HashSet;
import java.util.Set;

public class AssertStructureVisitor implements ResourceVisitor<Void> {

    private final Set<Resource> visited = new HashSet<>();
    private Folder root = null;

    @Override
    public Void visit(Folder folder) {

        if (!visited.add(folder)) {
            throw new AssertionException(
                    "folder visited twice", folder);
        }

        if (folder.getParent() == null) {
            if (root == null) {
                root = folder;
            } else {
                throw new AssertionException(
                        "another root-folder found", folder);
            }
        } else {
            checkParent(folder);
        }

        for (Resource child : folder.getChildren()) {

            if (child.getParent() != folder) {
                throw new AssertionException(
                        "inconsistent parent-child relation", child);
            }

            child.accept(this);
        }

        return null;
    }

    @Override
    public Void visit(SourceFile file) {

        if (!visited.add(file)) {
            throw new AssertionException(
                    "file visited twice", file);
        }

        checkParent(file);

        return null;
    }

    @Override
    public Void visit(BinaryFile file) {

        if (!visited.add(file)) {
            throw new AssertionException(
                    "file visited twice", file);
        }

        checkParent(file);

        SourceFile source = file.getSourceFile();

        if (source == null) {
            throw new AssertionException(
                    "no source-file found", file);
        }

        Folder parent = file.getParent();

        if (source.getParent() != parent) {
            throw new AssertionException(
                    "source-file not in same folder", file);
        }

        return null;
    }

    private void checkParent(Resource resource) {

        Folder parent = resource.getParent();

        if (parent == null) {
            throw new AssertionException(
                    "file has no parent", resource);
        }

        if (!parent.getChildren().contains(resource)) {
            throw new AssertionException(
                    "parent does not contain resource", resource);
        }
    }
}