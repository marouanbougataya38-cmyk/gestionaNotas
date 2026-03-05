package view;

import util.PersistenceUtil;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import model.Note;
import model.User;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;
import java.util.Vector;
import java.util.stream.Collectors;

/**
 * Main frame for note management.
 */
public class MainFrame extends JFrame {
    private User currentUser;
    
    private JTable notesTable;
    private DefaultTableModel tableModel;
    private JTextField titleField;
    private JTextArea contentArea;
    private JTextField searchField;
    private JButton createButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;
    private JButton deleteAllButton;
    private JButton exportButton;
    private JButton logoutButton;
    private JLabel statusLabel;
    private JLabel noteCountLabel;
    private JLabel saveStatusLabel;
    
    private Note selectedNote;
    private List<Note> allNotes;
    
    public MainFrame(User user) {
        this.currentUser = user;
        this.allNotes = new java.util.ArrayList<>(user.getNotes());
        initComponents();
        setLocationRelativeTo(null);
        refreshNotesList();
        updateNoteCount();
    }
    
    private void initComponents() {
        setTitle("Gestor de Notas - " + currentUser.getUsername());
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        
        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplit.setDividerLocation(350);
        mainSplit.setResizeWeight(0.4);
        mainSplit.setBorder(null);
        
        JPanel leftPanel = createLeftPanel();
        
        JPanel rightPanel = createRightPanel();
        
        mainSplit.setLeftComponent(leftPanel);
        mainSplit.setRightComponent(rightPanel);
        
        add(mainSplit);
        
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }
    
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(Color.WHITE);
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        
        JLabel userLabel = new JLabel("Usuario: " + currentUser.getUsername());
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userLabel.setForeground(new Color(70, 130, 180));
        
        logoutButton = new JButton("Cerrar Sesion");
        logoutButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        logoutButton.setBackground(new Color(220, 220, 220));
        logoutButton.setForeground(Color.DARK_GRAY);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        logoutButton.addActionListener(e -> handleLogout());
        
        headerPanel.add(userLabel, BorderLayout.WEST);
        headerPanel.add(logoutButton, BorderLayout.EAST);
        
        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setBackground(Color.WHITE);
        
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        
        JLabel searchPlaceholder = new JLabel("Buscar por titulo...");
        searchPlaceholder.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        searchPlaceholder.setForeground(new Color(150, 150, 150));
        searchPlaceholder.setBounds(10, 0, 200, 30);
        searchField.add(searchPlaceholder);
        
        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                searchPlaceholder.setVisible(false);
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchPlaceholder.setVisible(true);
                }
            }
        });
        
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterNotes();
            }
            
            @Override
            public void removeUpdate(DocumentEvent e) {
                filterNotes();
            }
            
            @Override
            public void changedUpdate(DocumentEvent e) {
                filterNotes();
            }
        });
        
        searchPanel.add(searchField, BorderLayout.CENTER);
        
        String[] columnNames = {"Titulo", "Fecha"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        notesTable = new JTable(tableModel);
        notesTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        notesTable.setRowHeight(30);
        notesTable.getColumnModel().getColumn(0).setPreferredWidth(250);
        notesTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        notesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        notesTable.setGridColor(new Color(230, 230, 230));
        notesTable.setRowSelectionAllowed(true);
        notesTable.setColumnSelectionAllowed(false);
        
        notesTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = notesTable.getSelectedRow();
                if (selectedRow >= 0) {
                    loadNoteFromTable(selectedRow);
                }
            }
        });
        
        JScrollPane tableScroll = new JScrollPane(notesTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        JPanel bottomPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        bottomPanel.setBackground(Color.WHITE);
        
        createButton = new JButton("Nueva Nota");
        createButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        createButton.setBackground(new Color(70, 130, 180));
        createButton.setForeground(Color.WHITE);
        createButton.setFocusPainted(false);
        createButton.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        createButton.addActionListener(e -> handleCreateNote());
        
        deleteButton = new JButton("Eliminar");
        deleteButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        deleteButton.setBackground(new Color(220, 80, 80));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFocusPainted(false);
        deleteButton.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        deleteButton.addActionListener(e -> handleDeleteNote());
        
        deleteAllButton = new JButton("Borrar Todo");
        deleteAllButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        deleteAllButton.setBackground(new Color(180, 60, 60));
        deleteAllButton.setForeground(Color.WHITE);
        deleteAllButton.setFocusPainted(false);
        deleteAllButton.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        deleteAllButton.addActionListener(e -> handleDeleteAllNotes());
        
        bottomPanel.add(createButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(deleteAllButton);
        
        // Note count label
        noteCountLabel = new JLabel("Notas: 0");
        noteCountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        noteCountLabel.setForeground(Color.GRAY);
        
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(searchPanel, BorderLayout.CENTER);
        panel.add(tableScroll, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(Color.WHITE);
        
        JPanel titlePanel = new JPanel(new BorderLayout(5, 5));
        titlePanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Titulo:");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        titleField = new JTextField();
        titleField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        titleField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(titleField, BorderLayout.CENTER);
        
        JPanel contentPanel = new JPanel(new BorderLayout(5, 5));
        contentPanel.setBackground(Color.WHITE);
        
        JLabel contentLabel = new JLabel("Contenido:");
        contentLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        contentArea = new JTextArea();
        contentArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        contentPanel.add(contentLabel, BorderLayout.NORTH);
        contentPanel.add(contentScroll, BorderLayout.CENTER);
        
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionPanel.setBackground(Color.WHITE);
        
        updateButton = new JButton("Guardar Cambios");
        updateButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        updateButton.setBackground(new Color(80, 150, 80));
        updateButton.setForeground(Color.WHITE);
        updateButton.setFocusPainted(false);
        updateButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        updateButton.addActionListener(e -> handleUpdateNote());
        
        clearButton = new JButton("Limpiar Campos");
        clearButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        clearButton.setBackground(new Color(240, 240, 240));
        clearButton.setForeground(Color.DARK_GRAY);
        clearButton.setFocusPainted(false);
        clearButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        clearButton.addActionListener(e -> handleClearFields());
        
        exportButton = new JButton("Exportar Notas");
        exportButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        exportButton.setBackground(new Color(100, 100, 180));
        exportButton.setForeground(Color.WHITE);
        exportButton.setFocusPainted(false);
        exportButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        exportButton.addActionListener(e -> handleExportNotes());
        
        actionPanel.add(updateButton);
        actionPanel.add(clearButton);
        actionPanel.add(exportButton);
        
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(Color.WHITE);
        
        statusLabel = new JLabel("Listo");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(Color.GRAY);
        
        saveStatusLabel = new JLabel("");
        saveStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        saveStatusLabel.setForeground(new Color(80, 150, 80));
        saveStatusLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        
        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(saveStatusLabel, BorderLayout.EAST);
        
        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);
        panel.add(statusPanel, BorderLayout.AFTER_LAST_LINE);
        
        return panel;
    }
    
    
    private void handleCreateNote() {
        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();
        
        if (title.isEmpty() && content.isEmpty()) {
            showStatus("Error: Introduce un titulo o contenido para la nota");
            return;
        }
        
        if (title.isEmpty()) {
            title = "Sin titulo";
        }
        
        Note newNote = new Note(title, content);
        allNotes.add(newNote);
        
        saveNotes();
        refreshNotesList();
        clearFields();
        
        showStatus("Nota creada correctamente");
        showSaveStatus("Guardado");
        
        selectNoteById(newNote.getId());
    }
    
    private void handleUpdateNote() {
        if (selectedNote == null) {
            showStatus("Error: Selecciona una nota para editar");
            return;
        }
        
        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();
        
        if (title.isEmpty() && content.isEmpty()) {
            showStatus("Error: El titulo y contenido no pueden estar vacios");
            return;
        }
        
        if (title.isEmpty()) {
            title = "Sin titulo";
        }
        
        selectedNote.setTitle(title);
        selectedNote.setContent(content);
        
        saveNotes();
        refreshNotesList();
        
        showStatus("Nota actualizada correctamente");
        showSaveStatus("Guardado");
    }
    
    private void handleDeleteNote() {
        if (selectedNote == null) {
            showStatus("Error: Selecciona una nota para eliminar");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Estas seguro de que quieres eliminar esta nota?\n\"" + selectedNote.getTitle() + "\"",
                "Confirmar Eliminacion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            String noteTitle = selectedNote.getTitle();
            allNotes.remove(selectedNote);
            
            saveNotes();
            refreshNotesList();
            clearFields();
            
            showStatus("Nota '" + noteTitle + "' eliminada correctamente");
        }
    }
    
    private void handleDeleteAllNotes() {
        if (allNotes.isEmpty()) {
            showStatus("No hay notas para eliminar");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "⚠️ ATENCION: Se van a eliminar TODAS las notas.\nEsta accion no se puede deshacer.\n\n¿Estas seguro de continuar?",
                "CONFIRMAR ELIMINAR TODAS LAS NOTAS",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.ERROR_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            int confirm2 = JOptionPane.showConfirmDialog(this,
                    "Ultima confirmacion:\n¿Realmente quieres eliminar las " + allNotes.size() + " notas?",
                    "Confirmacion Final",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            
            if (confirm2 == JOptionPane.YES_OPTION) {
                allNotes.clear();
                
                saveNotes();
                refreshNotesList();
                clearFields();
                
                showStatus("Todas las notas han sido eliminadas");
            }
        }
    }
    
    private void handleClearFields() {
        clearFields();
        notesTable.clearSelection();
        selectedNote = null;
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        showStatus("Campos limpiados");
    }
    
    private void handleExportNotes() {
        if (allNotes.isEmpty()) {
            showStatus("No hay notas para exportar");
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Exportar Notas");
        fileChooser.setSelectedFile(new File(currentUser.getUsername() + "_notas.txt"));
        
        int result = fileChooser.showSaveDialog(this);
        
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                File file = fileChooser.getSelectedFile();
                PrintWriter writer = new PrintWriter(new FileWriter(file));
                
                writer.println(" Mis Notas ");
                writer.println("Usuario: " + currentUser.getUsername());
                writer.println("Fecha de exportacion: " + java.time.LocalDateTime.now());
                
                for (int i = 0; i < allNotes.size(); i++) {
                    Note note = allNotes.get(i);
                    writer.println("--- Nota #" + (i + 1) + " ---");
                    writer.println("Titulo: " + note.getTitle());
                    writer.println("Contenido: " + note.getContent());
                    writer.println("Creada: " + note.getCreatedAt());
                    writer.println("Actualizada: " + note.getUpdatedAt());
                    writer.println();
                }
                
                writer.close();
                
                showStatus("Notas exportadas a: " + file.getName());
                JOptionPane.showMessageDialog(this,
                        "Notas exportadas correctamente a:\n" + file.getAbsolutePath(),
                        "Exportacion Exitosa",
                        JOptionPane.INFORMATION_MESSAGE);
                
            } catch (Exception ex) {
                showStatus("Error al exportar: " + ex.getMessage());
                JOptionPane.showMessageDialog(this,
                        "Error al exportar las notas: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Cerrar sesion?",
                "Cerrar Sesion",
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            saveNotes();
            
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
            this.dispose();
        }
    }
    
    
    private void loadNoteFromTable(int row) {
        String searchText = searchField.getText().trim().toLowerCase();
        List<Note> filteredNotes = getFilteredNotes(searchText);
        
        if (row >= 0 && row < filteredNotes.size()) {
            selectedNote = filteredNotes.get(row);
            titleField.setText(selectedNote.getTitle());
            contentArea.setText(selectedNote.getContent());
            
            updateButton.setEnabled(true);
            deleteButton.setEnabled(true);
            
            showStatus("Nota cargada: " + selectedNote.getTitle());
        }
    }
    
    private void filterNotes() {
        refreshNotesList();
    }
    
    private List<Note> getFilteredNotes(String searchText) {
        if (searchText.isEmpty()) {
            return allNotes;
        }
        return allNotes.stream()
                .filter(note -> note.getTitle().toLowerCase().contains(searchText))
                .collect(Collectors.toList());
    }
    
    private void refreshNotesList() {
        tableModel.setRowCount(0);
        
        String searchText = searchField.getText().trim().toLowerCase();
        List<Note> filteredNotes = getFilteredNotes(searchText);
        
        for (Note note : filteredNotes) {
            Vector<Object> row = new Vector<>();
            row.add(note.getDisplayTitle());
            row.add(formatDate(note.getUpdatedAt()));
            tableModel.addRow(row);
        }
        
        updateNoteCount();
    }
    
    private void selectNoteById(String noteId) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String searchText = searchField.getText().trim().toLowerCase();
            List<Note> filteredNotes = getFilteredNotes(searchText);
            
            if (i < filteredNotes.size() && filteredNotes.get(i).getId().equals(noteId)) {
                notesTable.setRowSelectionInterval(i, i);
                loadNoteFromTable(i);
                break;
            }
        }
    }
    
    private void clearFields() {
        titleField.setText("");
        contentArea.setText("");
        selectedNote = null;
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        saveStatusLabel.setText("");
    }
    
    private void saveNotes() {
        PersistenceUtil.saveUserNotes(currentUser.getUsername(), allNotes);
    }
    
    private void updateNoteCount() {
        int count = allNotes.size();
        noteCountLabel.setText("Notas: " + count);
    }
    
    private void showStatus(String message) {
        statusLabel.setText(message);
    }
    
    private void showSaveStatus(String message) {
        saveStatusLabel.setText(message);
        // Clear after 3 seconds
        Timer timer = new Timer(3000, e -> saveStatusLabel.setText(""));
        timer.setRepeats(false);
        timer.start();
    }
    
    private String formatDate(String dateTime) {
        if (dateTime == null || dateTime.isEmpty()) {
            return "";
        }
        try {
            return dateTime.substring(0, 10);
        } catch (Exception e) {
            return dateTime;
        }
    }
}

