import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResourceVisitorTest {

    private Folder root;
    private Folder src;
    private Folder lib;
    private SourceFile main;
    private SourceFile util;
    private SourceFile base;

    @BeforeEach
    void setUp() {
        root = new Folder("root", null);
        src  = new Folder("src",  root);
        lib  = new Folder("lib",  root);
        root.getChildren().add(src);
        root.getChildren().add(lib);

        main = new SourceFile("Main.java", src, 100);
        util = new SourceFile("Util.java", src,  50);
        base = new SourceFile("Base.java", lib, 200);
        src.getChildren().add(main);
        src.getChildren().add(util);
        lib.getChildren().add(base);
    }

    @Test
    void assertStructure_validTree_noException() {
        assertDoesNotThrow(() -> root.accept(new AssertStructureVisitor()));
    }

    @Test
    void assertStructure_validTree_withBinaryFiles_noException() {
        // add pre-existing BinaryFile correctly linked
        BinaryFile mainBin = new BinaryFile("Main.java.binary", src, 200, main);
        src.getChildren().add(mainBin);
        main.setBinaryFile(mainBin);

        assertDoesNotThrow(() -> root.accept(new AssertStructureVisitor()));
    }

    @Test
    void assertStructure_fileHasNoParent_throws() {
        SourceFile orphan = new SourceFile("orphan.java", null, 10);
        root.getChildren().add(orphan);

        AssertionException ex = assertThrows(AssertionException.class,
                () -> root.accept(new AssertStructureVisitor()));
        assertEquals(orphan, ex.getResource());
    }

    @Test
    void assertStructure_inconsistentParentChild_throws() {
        SourceFile wrong = new SourceFile("Wrong.java", lib, 30);
        src.getChildren().add(wrong);

        assertThrows(AssertionException.class,
                () -> root.accept(new AssertStructureVisitor()));
    }

    @Test
    void assertStructure_folderVisitedTwice_throws() {
        lib.getChildren().add(src); // src now in two parents

        assertThrows(AssertionException.class,
                () -> root.accept(new AssertStructureVisitor()));
    }

    @Test
    void assertStructure_twoRootFolders_throws() {
        Folder secondRoot = new Folder("root2", null);
        root.getChildren().add(secondRoot);

        assertThrows(AssertionException.class,
                () -> root.accept(new AssertStructureVisitor()));
    }

    @Test
    void assertStructure_binaryFileHasNoSourceFile_throws() {
        // BinaryFile constructed with null sourceFile
        BinaryFile broken = new BinaryFile("broken.binary", src, 100, null);
        src.getChildren().add(broken);

        assertThrows(AssertionException.class,
                () -> root.accept(new AssertStructureVisitor()));
    }

    @Test
    void assertStructure_binarySourceFileInDifferentFolder_throws() {
        BinaryFile crossFolder = new BinaryFile("cross.binary", src, 400, base); // base is in lib
        src.getChildren().add(crossFolder);
        assertThrows(AssertionException.class,
                () -> root.accept(new AssertStructureVisitor()));
    }

    @Test
    void assertStructure_childParentPointsToWrongFolder_throws() {
        SourceFile wrongParent = new SourceFile("Wrong.java", lib, 30);
        src.getChildren().add(wrongParent);
        assertThrows(AssertionException.class,
                () -> root.accept(new AssertStructureVisitor()));
    }

    @Test
    void compile_createsOneBinaryPerUncompiledSource() {
        root.accept(new CompileVisitor());

        // every source file must now have a binary
        assertNotNull(main.getBinaryFile());
        assertNotNull(util.getBinaryFile());
        assertNotNull(base.getBinaryFile());
    }

    @Test
    void compile_binaryNameHasDotBinarySuffix() {
        root.accept(new CompileVisitor());

        assertEquals("Main.java.binary", main.getBinaryFile().getName());
        assertEquals("Util.java.binary", util.getBinaryFile().getName());
        assertEquals("Base.java.binary", base.getBinaryFile().getName());
    }

    @Test
    void compile_binarySizeIsDoubleSourceSize() {
        root.accept(new CompileVisitor());

        assertEquals(200, main.getBinaryFile().size);  // 100 * 2
        assertEquals(100, util.getBinaryFile().size);  // 50  * 2
        assertEquals(400, base.getBinaryFile().size);  // 200 * 2
    }

    @Test
    void compile_binaryIsInSameFolderAsSource() {
        root.accept(new CompileVisitor());

        assertSame(src, main.getBinaryFile().getParent());
        assertSame(src, util.getBinaryFile().getParent());
        assertSame(lib, base.getBinaryFile().getParent());
    }

    @Test
    void compile_binaryAddedToParentChildrenList() {
        root.accept(new CompileVisitor());

        assertTrue(src.getChildren().contains(main.getBinaryFile()));
        assertTrue(src.getChildren().contains(util.getBinaryFile()));
        assertTrue(lib.getChildren().contains(base.getBinaryFile()));
    }

    @Test
    void compile_binarySourceFileBackReferenceSet() {
        root.accept(new CompileVisitor());

        assertSame(main, main.getBinaryFile().getSourceFile());
        assertSame(util, util.getBinaryFile().getSourceFile());
        assertSame(base, base.getBinaryFile().getSourceFile());
    }

    @Test
    void compile_alreadyCompiledSourceNotCompiledAgain() {
        BinaryFile existing = new BinaryFile("Main.java.binary", src, 200, main);
        src.getChildren().add(existing);
        main.setBinaryFile(existing);

        int childrenBefore = src.getChildren().size();

        root.accept(new CompileVisitor());


        assertEquals(childrenBefore + 1, src.getChildren().size());
        assertSame(existing, main.getBinaryFile()); // unchanged
    }

    @Test
    void compile_thenAssertStructure_noException() {
        root.accept(new CompileVisitor());
        assertDoesNotThrow(() -> root.accept(new AssertStructureVisitor()));
    }

    @Test
    void computeSize_sourcesOnly_excludingBinary() {
        ComputeSizeVisitor v = new ComputeSizeVisitor(false);
        root.accept(v);
        assertEquals(350, v.getSize());
    }

    @Test
    void computeSize_sourcesOnly_emptyTree() {
        Folder empty = new Folder("empty", null);
        ComputeSizeVisitor v = new ComputeSizeVisitor(false);
        empty.accept(v);
        assertEquals(0, v.getSize());
    }

    @Test
    void computeSize_withBinary_includeBinaryTrue() {
        root.accept(new CompileVisitor());

        ComputeSizeVisitor v = new ComputeSizeVisitor(true);
        root.accept(v);

        assertEquals(1050, v.getSize());
    }

    @Test
    void computeSize_withBinary_includeBinaryFalse() {
        root.accept(new CompileVisitor());

        ComputeSizeVisitor v = new ComputeSizeVisitor(false);
        root.accept(v);
        assertEquals(350, v.getSize());
    }

    @Test
    void computeSize_singleFile() {
        Folder single = new Folder("single", null);
        single.getChildren().add(new SourceFile("only.java", single, 42));

        ComputeSizeVisitor v = new ComputeSizeVisitor(false);
        single.accept(v);
        assertEquals(42, v.getSize());
    }

    @Test
    void computeSize_getSize_initiallyZero() {
        ComputeSizeVisitor v = new ComputeSizeVisitor(true);
        assertEquals(0, v.getSize());
    }

    @Test
    void equals_sameNameSameParent_areEqual() {
        SourceFile a = new SourceFile("A.java", src, 10);
        SourceFile b = new SourceFile("A.java", src, 99);
        assertEquals(a, b);
    }

    @Test
    void equals_differentName_notEqual() {
        SourceFile a = new SourceFile("A.java", src, 10);
        SourceFile b = new SourceFile("B.java", src, 10);
        assertNotEquals(a, b);
    }

    @Test
    void equals_differentParent_notEqual() {
        SourceFile a = new SourceFile("A.java", src, 10);
        SourceFile b = new SourceFile("A.java", lib, 10);
        assertNotEquals(a, b);
    }

    @Test
    void equals_rootFolders_sameNameNoParent_areEqual() {
        Folder r1 = new Folder("root", null);
        Folder r2 = new Folder("root", null);
        assertEquals(r1, r2);
    }
}