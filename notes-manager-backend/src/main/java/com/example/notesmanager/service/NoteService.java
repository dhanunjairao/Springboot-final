package com.example.notesmanager.service;

import com.example.notesmanager.dto.NoteRequest;
import com.example.notesmanager.entity.Note;
import com.example.notesmanager.entity.User;
import com.example.notesmanager.repository.NoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class NoteService {

    private final NoteRepository noteRepository;
    private final com.example.notesmanager.repository.FolderRepository folderRepository;

    public NoteService(NoteRepository noteRepository, com.example.notesmanager.repository.FolderRepository folderRepository) {
        this.noteRepository = noteRepository;
        this.folderRepository = folderRepository;
    }

    public Note createNote(NoteRequest request, User user) {
        Note note = new Note();
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        note.setUser(user);
        if (request.getFolderId() != null) {
            com.example.notesmanager.entity.Folder folder = folderRepository.findByIdAndUserId(request.getFolderId(), user.getId())
                    .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Folder not found"));
            note.setFolder(folder);
        }
        return noteRepository.save(note);
    }

    public List<Note> getUserNotes(Long userId) {
        return noteRepository.findByUserId(userId);
    }

    public Note updateNote(Long id, NoteRequest request, Long userId) {
        Note existingNote = noteRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Note not found"));
        existingNote.setTitle(request.getTitle());
        existingNote.setContent(request.getContent());
        if (request.getFolderId() != null) {
            if (request.getFolderId() == -1L) {
                existingNote.setFolder(null);
            } else {
                com.example.notesmanager.entity.Folder folder = folderRepository.findByIdAndUserId(request.getFolderId(), userId)
                        .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Folder not found"));
                existingNote.setFolder(folder);
            }
        }
        return noteRepository.save(existingNote);
    }

    public void deleteNote(Long id, Long userId) {
        Note existingNote = noteRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Note not found"));
        noteRepository.delete(existingNote);
    }
}
