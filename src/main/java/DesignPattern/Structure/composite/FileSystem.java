package DesignPattern.Structure.composite;

import java.security.Signature;
import java.util.ArrayList;
import java.util.List;

interface FileSystem {
    int getSize();
    void showDetails();
}

class File implements FileSystem{


    String name;
    int size;

    public File(String name, int size) {
        this.name = name;
        this.size = size;
    }

    @Override
    public int getSize() {
        return 0;
    }

    @Override
    public void showDetails() {
        System.out.println(this.name+"(f)");
    }
}


class Directory implements FileSystem{
    String name;
    int size;
    List<FileSystem> fileSystemList;

    public Directory(String name) {
        this.name = name;
        this.size = 0;
        fileSystemList = new ArrayList<>();
    }


    public void addFile(FileSystem fileSystem){
        fileSystemList.add(fileSystem);
    }

    public void deleteFile(FileSystem fileSystem){
        fileSystemList.remove(fileSystem);
    }

    @Override
    public int getSize() {
        return fileSystemList.stream().mapToInt(fileSystem -> fileSystem.getSize()).sum();
    }

    @Override
    public void showDetails() {
        System.out.println(this.name+"(d)");
        System.out.println("{");
        this.fileSystemList.stream().forEach(fs -> {
            fs.showDetails();
        });
        System.out.println("}");
    }
}

class Main{
    // This way, client code doesn’t care whether it’s dealing with a file or a directory — it just calls showDetails() or getSize().
    // That’s the beauty of the Composite Pattern.
    public static void main(String[] args) {
        Directory root = new Directory("root");

        FileSystem file = new File("a.txt", 20);

        Directory pictures = new Directory("pictures");
        Directory music = new Directory("a");

        File song = new File("my.mp3", 1000);
        File image = new File("my.jpeg", 1000);

        pictures.addFile(image);
        music.addFile(song);

        root.addFile(file);
        root.addFile(pictures);
        root.addFile(music);

        root.showDetails();

    }
}