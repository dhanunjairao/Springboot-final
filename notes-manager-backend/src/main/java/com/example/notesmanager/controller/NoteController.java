package com.example.notesmanager.controller;

import com.example.notesmanager.dto.NoteRequest;
import com.example.notesmanager.entity.Note;
import com.example.notesmanager.entity.User;
import com.example.notesmanager.service.NoteService;
import com.example.notesmanager.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;
    private final UserService userService;

    public NoteController(NoteService noteService, UserService userService) {
        this.noteService = noteService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<Note> createNote(@RequestBody NoteRequest request, Principal principal) {
        User user = userService.getByUsername(principal.getName());
        Note createdNote = noteService.createNote(request, user);
        return ResponseEntity.ok(createdNote);
    }

    @GetMapping
    public ResponseEntity<List<Note>> getAllNotes(Principal principal) {
        User user = userService.getByUsername(principal.getName());
        List<Note> notes = noteService.getUserNotes(user.getId());
        return ResponseEntity.ok(notes);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Note> updateNote(@PathVariable Long id, @RequestBody NoteRequest request, Principal principal) {
        User user = userService.getByUsername(principal.getName());
        Note updatedNote = noteService.updateNote(id, request, user.getId());
        return ResponseEntity.ok(updatedNote);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long id, Principal principal) {
        User user = userService.getByUsername(principal.getName());
        noteService.deleteNote(id, user.getId());
        return ResponseEntity.noContent().build();
    }
}
