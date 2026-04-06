package com.example.notesmanager.service;

import com.example.notesmanager.dto.FolderRequest;
import com.example.notesmanager.entity.Folder;
import com.example.notesmanager.entity.Note;
import com.example.notesmanager.entity.User;
import com.example.notesmanager.repository.FolderRepository;
import com.example.notesmanager.repository.NoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class FolderService {

    private final FolderRepository folderRepository;
    private final NoteRepository noteRepository;

    public FolderService(FolderRepository folderRepository, NoteRepository noteRepository) {
        this.folderRepository = folderRepository;
        this.noteRepository = noteRepository;
    }

    public Folder createFolder(FolderRequest request, User user) {
        Folder folder = new Folder();
        folder.setName(request.getName());
        folder.setUser(user);
        return folderRepository.save(folder);
    }

    public List<Folder> getUserFolders(Long userId) {
        return folderRepository.findByUserId(userId);
    }

    public void deleteFolder(Long id, Long userId) {
        Folder existingFolder = folderRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Folder not found"));
        
        List<Note> notes = noteRepository.findByUserId(userId);
        for (Note note : notes) {
            if (note.getFolder() != null && note.getFolder().getId().equals(id)) {
                note.setFolder(null);
                noteRepository.save(note);
            }
        }
        
        folderRepository.delete(existingFolder);
    }
}
