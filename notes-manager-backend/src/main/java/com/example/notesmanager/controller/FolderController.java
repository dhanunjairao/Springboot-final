package com.example.notesmanager.controller;

import com.example.notesmanager.dto.FolderRequest;
import com.example.notesmanager.entity.Folder;
import com.example.notesmanager.entity.User;
import com.example.notesmanager.service.FolderService;
import com.example.notesmanager.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/folders")
public class FolderController {

    private final FolderService folderService;
    private final UserService userService;

    public FolderController(FolderService folderService, UserService userService) {
        this.folderService = folderService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<Folder> createFolder(@RequestBody FolderRequest request, Principal principal) {
        User user = userService.getByUsername(principal.getName());
        Folder createdFolder = folderService.createFolder(request, user);
        return ResponseEntity.ok(createdFolder);
    }

    @GetMapping
    public ResponseEntity<List<Folder>> getAllFolders(Principal principal) {
        User user = userService.getByUsername(principal.getName());
        List<Folder> folders = folderService.getUserFolders(user.getId());
        return ResponseEntity.ok(folders);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFolder(@PathVariable Long id, Principal principal) {
        User user = userService.getByUsername(principal.getName());
        folderService.deleteFolder(id, user.getId());
        return ResponseEntity.noContent().build();
    }
}
