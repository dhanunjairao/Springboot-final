import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { createNote, deleteNote, getNotes, updateNote, getFolders, createFolder, deleteFolder } from '../services/api';
import AddNote from '../components/AddNote';
import NoteList from '../components/NoteList';

function Notes() {
  const [notes, setNotes] = useState([]);
  const [folders, setFolders] = useState([]);
  const [editingNote, setEditingNote] = useState(null);
  const [showComposer, setShowComposer] = useState(false);
  const [newFolderName, setNewFolderName] = useState('');
  const [error, setError] = useState('');
  const navigate = useNavigate();
  const username = localStorage.getItem('username');

  const fetchData = async () => {
    try {
      setError('');
      const notesRes = await getNotes();
      const foldersRes = await getFolders();
      
      const sortedNotes = [...notesRes.data].sort(
        (a, b) => new Date(b.createdAt) - new Date(a.createdAt),
      );
      setNotes(sortedNotes);
      setFolders(foldersRes.data);
    } catch (err) {
      setError('Session expired. Please login again.');
      localStorage.removeItem('basicAuth');
      localStorage.removeItem('username');
      navigate('/login');
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const handleSaveNote = async (note) => {
    if (!note.title || !note.content) return;
    try {
      // Preserve folder if it exists and we're just editing
      let folderIdToSave = note.folder ? note.folder.id : (note.folderId || null);
      if (editingNote && editingNote.folder && !note.folderId) {
         folderIdToSave = editingNote.folder.id;
      }

      const notePayload = { ...note, folderId: folderIdToSave };

      if (note.id) {
        await updateNote(note.id, notePayload);
        setEditingNote(null);
        setShowComposer(false);
      } else {
        await createNote(notePayload);
        setShowComposer(false);
      }
      fetchData();
    } catch (err) {
      setError('Unable to save note');
    }
  };

  const handleDeleteNote = async (id) => {
    try {
      await deleteNote(id);
      fetchData();
    } catch (err) {
      setError('Unable to delete note');
    }
  };

  const handleCreateFolder = async () => {
    if (!newFolderName.trim()) return;
    try {
      await createFolder({ name: newFolderName });
      setNewFolderName('');
      fetchData();
    } catch (err) {
      setError('Unable to create folder');
    }
  };

  const handleDeleteFolder = async (id) => {
    try {
      await deleteFolder(id);
      fetchData();
    } catch (err) {
      setError('Unable to delete folder');
    }
  };

  const handleDropIntoFolder = async (e, folderId) => {
    e.preventDefault();
    const noteId = e.dataTransfer.getData('noteId');
    if (!noteId) return;

    const note = notes.find((n) => n.id === parseInt(noteId, 10));
    if (!note) return;

    // Don't update if it's already in this folder
    const currentFolderId = note.folder ? note.folder.id : -1;
    if (currentFolderId === folderId) return;

    try {
      await updateNote(note.id, {
        title: note.title,
        content: note.content,
        folderId: folderId // -1 unsets the folder in backend
      });
      fetchData();
    } catch (err) {
      setError('Unable to move note');
    }
  };

  const logout = () => {
    localStorage.removeItem('basicAuth');
    localStorage.removeItem('username');
    navigate('/login');
  };

  const openCreate = () => {
    setEditingNote(null);
    setShowComposer(true);
  };

  const openEdit = (note) => {
    setEditingNote(note);
    setShowComposer(true);
  };

  const cancelComposer = () => {
    setEditingNote(null);
    setShowComposer(false);
  };

  const uncategorizedNotes = notes.filter((n) => !n.folder);

  return (
    <div className="app-container">
      <header className="top-header">
        <div>
          <h1>Notes Manager</h1>
          <p>{username ? `Welcome back, ${username}` : 'Your notes workspace'}</p>
        </div>
        <div className="header-actions">
          <div className="folder-create-group">
            <input 
              type="text" 
              placeholder="New folder name" 
              value={newFolderName}
              onChange={(e) => setNewFolderName(e.target.value)}
              className="folder-input"
            />
            <button type="button" className="btn btn-secondary inline-btn" onClick={handleCreateFolder}>
              + Create Folder
            </button>
          </div>
          <button type="button" className="btn btn-primary inline-btn" onClick={openCreate}>
            + Create Note
          </button>
          <button type="button" className="btn outline-btn inline-btn" onClick={logout}>
            Logout
          </button>
        </div>
      </header>

      {error && <p className="error-text">{error}</p>}

      {showComposer && (
        <div className="composer-overlay">
          <div className="composer-modal">
            <AddNote onSave={handleSaveNote} editingNote={editingNote} onCancelEdit={cancelComposer} />
          </div>
        </div>
      )}

      <main className="dashboard-layout">
        <div className="folders-grid">
          {folders.map(folder => (
            <div 
              key={folder.id}
              className="dropzone-folder"
              onDragOver={(e) => e.preventDefault()}
              onDrop={(e) => handleDropIntoFolder(e, folder.id)}
            >
              <div className="folder-header">
                <h3>📁 {folder.name}</h3>
                <button className="delete-folder-btn" onClick={() => handleDeleteFolder(folder.id)}>Delete</button>
              </div>
              <NoteList notes={notes.filter(n => n.folder && n.folder.id === folder.id)} onEdit={openEdit} onDelete={handleDeleteNote} />
            </div>
          ))}

          <div 
            className="dropzone-folder uncategorized-zone"
            onDragOver={(e) => e.preventDefault()}
            onDrop={(e) => handleDropIntoFolder(e, -1)}
          >
            <div className="folder-header">
              <h3>📄 Uncategorized Notes</h3>
            </div>
            <NoteList notes={uncategorizedNotes} onEdit={openEdit} onDelete={handleDeleteNote} />
          </div>
        </div>
      </main>
    </div>
  );
}

export default Notes;
