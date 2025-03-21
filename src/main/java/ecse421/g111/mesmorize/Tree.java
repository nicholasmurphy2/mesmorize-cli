package ecse421.g111.mesmorize;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Tree {
    private final API api;
    private final boolean includeStudyItems;
    
    private Map<Integer, List<Folder>> folderMap = new HashMap<>();
    private Map<Integer, List<StudyItem>> studyItemMap = new HashMap<>();
    private List<Folder> rootFolders = new ArrayList<>();

    public Tree(API api, boolean includeStudyItems) {
        this.api = api;
        this.includeStudyItems = includeStudyItems;
        buildTree();
    }

    private void buildTree() {
        List<Folder> folders = api.getFoldersForUser();
        List<StudyItem> studyItems = includeStudyItems ? api.getStudyItemsForUser() : new ArrayList<>();

        for (Folder folder : folders) {
            folderMap.computeIfAbsent(folder.getParentId(), k -> new ArrayList<>()).add(folder);
            if (folder.getParentId() == null) {
                rootFolders.add(folder);
            }
        }
        for (StudyItem item : studyItems) {
            studyItemMap.computeIfAbsent(item.getFolderId(), k -> new ArrayList<>()).add(item);
        }
    }

    public void printTree() {
        System.out.println("My Folders: ");
        for (Folder folder : rootFolders) {
            printFolderRecursive(folder, "");
        }
    }

    private void printFolderRecursive(Folder folder, String indent) {
        System.out.println(indent + "|-- " + folder.getId() + " " + folder.getName());

        if (includeStudyItems) {
            List<StudyItem> studyItems = studyItemMap.get(folder.getId());
            if (studyItems != null) {
                for (StudyItem item : studyItems) {
                    System.out.println(indent + "    |- [Item] " + item.getId() + " " + item.getName());
                }
            }
        }

        List<Folder> children = folderMap.get(folder.getId());
        if (children != null) {
            for (Folder child : children) {
                printFolderRecursive(child, indent + "    ");
            }
        }
    }
}
