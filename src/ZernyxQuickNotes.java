/*
 * ============================================================
 * ZERNYX QUICK NOTES
 * ============================================================
 *
 * Creado por: Matias Frutos
 * Proyecto: ZERNYX Quick Notes
 * Version: 1.0.2
 * Tipo: Aplicacion Java Swing de escritorio
 *
 * ------------------------------------------------------------
 * PARA QUE SIRVE
 * ------------------------------------------------------------
 * Esta herramienta sirve para guardar notas tecnicas locales
 * de clientes, equipos, redes, camaras, routers, PCs, impresoras
 * o cualquier intervencion tecnica.
 *
 * Permite:
 * - Crear notas
 * - Editar notas
 * - Eliminar notas
 * - Buscar por texto
 * - Exportar una nota a TXT
 * - Exportar todas las notas a TXT
 * - Copiar una nota al portapapeles
 * - Guardar informacion localmente sin base de datos externa
 *
 * ------------------------------------------------------------
 * ESTILO VISUAL
 * ------------------------------------------------------------
 * Interfaz clara:
 * - Fondo blanco
 * - Letras negras
 * - Bordes negros
 * - Botones negros con texto blanco visible
 * - Diseño simple, tecnico y legible
 *
 * ------------------------------------------------------------
 * IMPORTANTE
 * ------------------------------------------------------------
 * Los datos se guardan localmente en:
 * data/quick-notes.db
 *
 * No guardar contrasenas sensibles sin cifrado.
 * Para datos criticos, usar una herramienta segura dedicada.
 *
 * ============================================================
 */

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class ZernyxQuickNotes extends JFrame {

    private static final String APP_NAME = "ZERNYX Quick Notes";
    private static final String APP_VERSION = "1.0.2";
    private static final String AUTHOR = "Matias Frutos";

    private static final Path DATA_DIR = Paths.get("data");
    private static final Path EXPORT_DIR = Paths.get("exports");
    private static final Path DB_FILE = DATA_DIR.resolve("quick-notes.db");

    private static final Color COLOR_BG = Color.WHITE;
    private static final Color COLOR_PANEL = Color.WHITE;
    private static final Color COLOR_TEXT = Color.BLACK;
    private static final Color COLOR_MUTED = new Color(60, 60, 60);
    private static final Color COLOR_BORDER = Color.BLACK;

    private static final Color COLOR_BUTTON = Color.BLACK;
    private static final Color COLOR_BUTTON_HOVER = new Color(35, 35, 35);
    private static final Color COLOR_BUTTON_TEXT = Color.WHITE;

    private static final Color COLOR_SELECTION = new Color(230, 230, 230);

    private final List<Note> notes = new ArrayList<>();

    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField searchField;
    private JTextField clientField;
    private JTextField titleField;
    private JTextField categoryField;
    private JTextField priorityField;
    private JTextField deviceField;
    private JTextField contactField;
    private JTextArea noteArea;

    private JLabel statusLabel;

    private String selectedId = null;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());

                UIManager.put("OptionPane.background", Color.WHITE);
                UIManager.put("Panel.background", Color.WHITE);
                UIManager.put("OptionPane.messageForeground", Color.BLACK);

                UIManager.put("Button.background", Color.BLACK);
                UIManager.put("Button.foreground", Color.WHITE);
                UIManager.put("Button.disabledText", new Color(110, 110, 110));

                UIManager.put("TextField.background", Color.WHITE);
                UIManager.put("TextField.foreground", Color.BLACK);
                UIManager.put("TextArea.background", Color.WHITE);
                UIManager.put("TextArea.foreground", Color.BLACK);
            } catch (Exception ignored) {
            }

            ZernyxQuickNotes app = new ZernyxQuickNotes();
            app.setVisible(true);
        });
    }

    public ZernyxQuickNotes() {
        ensureDirectories();
        loadNotes();

        setTitle(APP_NAME + " v" + APP_VERSION);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 720));
        setLocationRelativeTo(null);

        buildUI();
        refreshTable();
        updateStatus("Aplicacion iniciada correctamente. Notas cargadas: " + notes.size());
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(COLOR_BG);
        root.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 2));
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildMainContent(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_PANEL);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, COLOR_BORDER),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JLabel title = new JLabel(APP_NAME);
        title.setForeground(COLOR_TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JLabel subtitle = new JLabel("Notas tecnicas locales · Clientes · Equipos · Redes · CCTV · Soporte");
        subtitle.setForeground(COLOR_MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        titleBox.add(title);
        titleBox.add(subtitle);

        JLabel author = new JLabel("Creado por " + AUTHOR);
        author.setForeground(COLOR_TEXT);
        author.setFont(new Font("Segoe UI", Font.BOLD, 13));

        header.add(titleBox, BorderLayout.WEST);
        header.add(author, BorderLayout.EAST);

        return header;
    }

    private JPanel buildMainContent() {
        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBackground(COLOR_BG);
        main.setBorder(new EmptyBorder(14, 14, 14, 14));

        main.add(buildLeftPanel(), BorderLayout.WEST);
        main.add(buildRightPanel(), BorderLayout.CENTER);

        return main;
    }

    private JPanel buildLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 2),
                new EmptyBorder(12, 12, 12, 12)
        ));
        panel.setPreferredSize(new Dimension(540, 0));

        JLabel label = new JLabel("Notas guardadas");
        label.setForeground(COLOR_TEXT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 17));

        searchField = createTextField();
        searchField.setToolTipText("Buscar por cliente, titulo, categoria, equipo o nota...");

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                filterTable();
            }

            public void removeUpdate(DocumentEvent e) {
                filterTable();
            }

            public void changedUpdate(DocumentEvent e) {
                filterTable();
            }
        });

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);
        top.add(label, BorderLayout.NORTH);
        top.add(searchField, BorderLayout.CENTER);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Cliente", "Titulo", "Categoria", "Prioridad", "Equipo/IP", "Actualizado"},
                0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(29);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(COLOR_BORDER);
        table.setShowGrid(true);
        table.setBackground(Color.WHITE);
        table.setForeground(Color.BLACK);
        table.setSelectionBackground(COLOR_SELECTION);
        table.setSelectionForeground(Color.BLACK);
        table.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1));
        table.setFillsViewportHeight(true);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setBackground(Color.WHITE);
        cellRenderer.setForeground(Color.BLACK);
        cellRenderer.setBorder(new EmptyBorder(0, 6, 0, 6));

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(Color.WHITE);
        header.setForeground(Color.BLACK);
        header.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1));
        header.setReorderingAllowed(false);

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);

        table.getColumnModel().getColumn(1).setPreferredWidth(95);
        table.getColumnModel().getColumn(2).setPreferredWidth(135);
        table.getColumnModel().getColumn(3).setPreferredWidth(85);
        table.getColumnModel().getColumn(4).setPreferredWidth(75);
        table.getColumnModel().getColumn(5).setPreferredWidth(95);
        table.getColumnModel().getColumn(6).setPreferredWidth(130);

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                loadSelectedNote();
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 2));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);

        JButton newButton = createButton("Nueva nota");
        JButton deleteButton = createButton("Eliminar");
        JButton exportButton = createButton("Exportar nota");
        JButton exportAllButton = createButton("Exportar todo");

        newButton.addActionListener(e -> clearForm());
        deleteButton.addActionListener(e -> deleteSelectedNote());
        exportButton.addActionListener(e -> exportSelectedNote());
        exportAllButton.addActionListener(e -> exportAllNotes());

        buttons.add(newButton);
        buttons.add(deleteButton);
        buttons.add(exportButton);
        buttons.add(exportAllButton);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 2),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel label = new JLabel("Detalle de la nota tecnica");
        label.setForeground(COLOR_TEXT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 17));

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.BOTH;
        c.gridy = 0;

        JPanel formPanel = buildFormPanel();
        c.gridx = 0;
        c.weightx = 0.34;
        c.weighty = 1;
        content.add(formPanel, c);

        JPanel notePanel = buildNotePanel();
        c.gridx = 1;
        c.weightx = 0.66;
        c.weighty = 1;
        content.add(notePanel, c);

        panel.add(label, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buildFormPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 2),
                new EmptyBorder(14, 14, 14, 14)
        ));
        wrapper.setMinimumSize(new Dimension(330, 420));
        wrapper.setPreferredSize(new Dimension(380, 500));

        JLabel formTitle = new JLabel("Datos principales");
        formTitle.setForeground(COLOR_TEXT);
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        clientField = createTextField();
        titleField = createTextField();
        categoryField = createTextField();
        priorityField = createTextField();
        deviceField = createTextField();
        contactField = createTextField();

        form.add(createFieldBlock("Cliente", clientField));
        form.add(Box.createVerticalStrut(10));

        form.add(createFieldBlock("Titulo", titleField));
        form.add(Box.createVerticalStrut(10));

        form.add(createFieldBlock("Categoria", categoryField));
        form.add(Box.createVerticalStrut(10));

        form.add(createFieldBlock("Prioridad", priorityField));
        form.add(Box.createVerticalStrut(10));

        form.add(createFieldBlock("Equipo / IP", deviceField));
        form.add(Box.createVerticalStrut(10));

        form.add(createFieldBlock("Contacto", contactField));
        form.add(Box.createVerticalGlue());

        wrapper.add(formTitle, BorderLayout.NORTH);
        wrapper.add(form, BorderLayout.CENTER);

        return wrapper;
    }

    private JPanel buildNotePanel() {
        JPanel noteBox = new JPanel(new BorderLayout(8, 8));
        noteBox.setOpaque(false);

        JLabel noteLabel = new JLabel("Nota / Observaciones");
        noteLabel.setForeground(COLOR_TEXT);
        noteLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        noteArea = new JTextArea();
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        noteArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        noteArea.setBackground(Color.WHITE);
        noteArea.setForeground(Color.BLACK);
        noteArea.setCaretColor(Color.BLACK);
        noteArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane noteScroll = new JScrollPane(noteArea);
        noteScroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 2));
        noteScroll.getViewport().setBackground(Color.WHITE);

        JPanel actions = new JPanel(new GridLayout(1, 3, 8, 0));
        actions.setOpaque(false);

        JButton clearButton = createButton("Limpiar");
        JButton copyButton = createButton("Copiar nota");
        JButton saveButton = createButton("Guardar");

        clearButton.addActionListener(e -> clearForm());
        copyButton.addActionListener(e -> copyCurrentNoteToClipboard());
        saveButton.addActionListener(e -> saveNote());

        actions.add(clearButton);
        actions.add(copyButton);
        actions.add(saveButton);

        noteBox.add(noteLabel, BorderLayout.NORTH);
        noteBox.add(noteScroll, BorderLayout.CENTER);
        noteBox.add(actions, BorderLayout.SOUTH);

        return noteBox;
    }

    private JPanel createFieldBlock(String labelText, JTextField field) {
        JPanel block = new JPanel(new BorderLayout(0, 5));
        block.setOpaque(false);
        block.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        JLabel label = new JLabel(labelText);
        label.setForeground(COLOR_TEXT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));

        block.add(label, BorderLayout.NORTH);
        block.add(field, BorderLayout.CENTER);

        return block;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(COLOR_PANEL);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, COLOR_BORDER),
                new EmptyBorder(9, 14, 9, 14)
        ));

        statusLabel = new JLabel("Listo.");
        statusLabel.setForeground(COLOR_TEXT);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel version = new JLabel(APP_NAME + " v" + APP_VERSION);
        version.setForeground(COLOR_TEXT);
        version.setFont(new Font("Segoe UI", Font.BOLD, 12));

        footer.add(statusLabel, BorderLayout.WEST);
        footer.add(version, BorderLayout.EAST);

        return footer;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBackground(Color.WHITE);
        field.setForeground(Color.BLACK);
        field.setCaretColor(Color.BLACK);
        field.setDisabledTextColor(new Color(110, 110, 110));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 2),
                new EmptyBorder(8, 8, 8, 8)
        ));
        field.setMinimumSize(new Dimension(260, 40));
        field.setPreferredSize(new Dimension(300, 40));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return field;
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);

        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setFocusable(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);

        button.setBackground(COLOR_BUTTON);
        button.setForeground(COLOR_BUTTON_TEXT);

        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 2),
                new EmptyBorder(10, 12, 10, 12)
        ));

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 44));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(COLOR_BUTTON_HOVER);
                    button.setForeground(COLOR_BUTTON_TEXT);
                }
            }

            public void mouseExited(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(COLOR_BUTTON);
                    button.setForeground(COLOR_BUTTON_TEXT);
                }
            }
        });

        return button;
    }

    private void ensureDirectories() {
        try {
            Files.createDirectories(DATA_DIR);
            Files.createDirectories(EXPORT_DIR);
        } catch (IOException e) {
            showError("No se pudieron crear las carpetas del sistema: " + e.getMessage());
        }
    }

    private void loadNotes() {
        notes.clear();

        if (!Files.exists(DB_FILE)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(DB_FILE, StandardCharsets.UTF_8)) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split("\\|", -1);

                if (parts.length < 10) continue;

                Note note = new Note();
                note.id = decode(parts[0]);
                note.client = decode(parts[1]);
                note.title = decode(parts[2]);
                note.category = decode(parts[3]);
                note.priority = decode(parts[4]);
                note.device = decode(parts[5]);
                note.contact = decode(parts[6]);
                note.content = decode(parts[7]);
                note.createdAt = decode(parts[8]);
                note.updatedAt = decode(parts[9]);

                notes.add(note);
            }
        } catch (IOException e) {
            showError("No se pudieron cargar las notas: " + e.getMessage());
        }
    }

    private void saveNotesToDisk() {
        try (BufferedWriter writer = Files.newBufferedWriter(DB_FILE, StandardCharsets.UTF_8)) {
            for (Note note : notes) {
                writer.write(String.join("|",
                        encode(note.id),
                        encode(note.client),
                        encode(note.title),
                        encode(note.category),
                        encode(note.priority),
                        encode(note.device),
                        encode(note.contact),
                        encode(note.content),
                        encode(note.createdAt),
                        encode(note.updatedAt)
                ));
                writer.newLine();
            }
        } catch (IOException e) {
            showError("No se pudieron guardar las notas: " + e.getMessage());
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);

        for (Note note : notes) {
            tableModel.addRow(new Object[]{
                    note.id,
                    note.client,
                    note.title,
                    note.category,
                    note.priority,
                    note.device,
                    note.updatedAt
            });
        }

        filterTable();
    }

    private void filterTable() {
        String text = searchField == null ? "" : searchField.getText().trim();

        if (sorter == null) return;

        if (text.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text)));
        }
    }

    private void loadSelectedNote() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) return;

        int modelRow = table.convertRowIndexToModel(selectedRow);
        String id = String.valueOf(tableModel.getValueAt(modelRow, 0));

        Note note = findNoteById(id);
        if (note == null) return;

        selectedId = note.id;

        clientField.setText(note.client);
        titleField.setText(note.title);
        categoryField.setText(note.category);
        priorityField.setText(note.priority);
        deviceField.setText(note.device);
        contactField.setText(note.contact);
        noteArea.setText(note.content);

        updateStatus("Nota seleccionada: " + note.title);
    }

    private void saveNote() {
        String client = clientField.getText().trim();
        String title = titleField.getText().trim();
        String category = categoryField.getText().trim();
        String priority = priorityField.getText().trim();
        String device = deviceField.getText().trim();
        String contact = contactField.getText().trim();
        String content = noteArea.getText().trim();

        if (title.isEmpty()) {
            showWarning("El campo Titulo es obligatorio.");
            titleField.requestFocus();
            return;
        }

        if (client.isEmpty()) {
            client = "Sin cliente";
        }

        if (category.isEmpty()) {
            category = "General";
        }

        if (priority.isEmpty()) {
            priority = "Normal";
        }

        String now = now();

        if (selectedId == null) {
            Note note = new Note();
            note.id = UUID.randomUUID().toString();
            note.client = client;
            note.title = title;
            note.category = category;
            note.priority = priority;
            note.device = device;
            note.contact = contact;
            note.content = content;
            note.createdAt = now;
            note.updatedAt = now;

            notes.add(note);
            selectedId = note.id;

            updateStatus("Nota creada correctamente.");
        } else {
            Note note = findNoteById(selectedId);

            if (note == null) {
                showWarning("No se encontro la nota seleccionada.");
                return;
            }

            note.client = client;
            note.title = title;
            note.category = category;
            note.priority = priority;
            note.device = device;
            note.contact = contact;
            note.content = content;
            note.updatedAt = now;

            updateStatus("Nota actualizada correctamente.");
        }

        saveNotesToDisk();
        refreshTable();
        selectRowById(selectedId);
    }

    private void deleteSelectedNote() {
        if (selectedId == null) {
            showWarning("Selecciona una nota para eliminar.");
            return;
        }

        Note note = findNoteById(selectedId);
        if (note == null) {
            showWarning("No se encontro la nota seleccionada.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Eliminar la nota:\n\n" + note.title + "\n\nEsta accion no se puede deshacer.",
                "Confirmar eliminacion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        notes.removeIf(n -> n.id.equals(selectedId));
        selectedId = null;

        saveNotesToDisk();
        refreshTable();
        clearForm();

        updateStatus("Nota eliminada correctamente.");
    }

    private void clearForm() {
        selectedId = null;
        clientField.setText("");
        titleField.setText("");
        categoryField.setText("");
        priorityField.setText("");
        deviceField.setText("");
        contactField.setText("");
        noteArea.setText("");
        table.clearSelection();
        updateStatus("Formulario limpio. Lista para nueva nota.");
    }

    private void exportSelectedNote() {
        if (selectedId == null) {
            showWarning("Selecciona una nota para exportar.");
            return;
        }

        Note note = findNoteById(selectedId);
        if (note == null) {
            showWarning("No se encontro la nota seleccionada.");
            return;
        }

        try {
            Files.createDirectories(EXPORT_DIR);

            String safeTitle = sanitizeFileName(note.title);
            Path file = EXPORT_DIR.resolve("nota_" + safeTitle + "_" + timestampForFile() + ".txt");

            Files.writeString(file, buildNoteText(note), StandardCharsets.UTF_8);

            updateStatus("Nota exportada: " + file.toAbsolutePath());
            JOptionPane.showMessageDialog(this, "Nota exportada correctamente:\n\n" + file.toAbsolutePath());
        } catch (IOException e) {
            showError("No se pudo exportar la nota: " + e.getMessage());
        }
    }

    private void exportAllNotes() {
        if (notes.isEmpty()) {
            showWarning("No hay notas para exportar.");
            return;
        }

        try {
            Files.createDirectories(EXPORT_DIR);

            Path file = EXPORT_DIR.resolve("zernyx_quick_notes_export_" + timestampForFile() + ".txt");

            StringBuilder sb = new StringBuilder();
            sb.append("============================================================\n");
            sb.append("ZERNYX QUICK NOTES - EXPORTACION GENERAL\n");
            sb.append("Creado por: ").append(AUTHOR).append("\n");
            sb.append("Fecha: ").append(now()).append("\n");
            sb.append("Total de notas: ").append(notes.size()).append("\n");
            sb.append("============================================================\n\n");

            for (Note note : notes) {
                sb.append(buildNoteText(note));
                sb.append("\n\n");
            }

            Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);

            updateStatus("Exportacion general realizada: " + file.toAbsolutePath());
            JOptionPane.showMessageDialog(this, "Exportacion generada correctamente:\n\n" + file.toAbsolutePath());
        } catch (IOException e) {
            showError("No se pudo exportar: " + e.getMessage());
        }
    }

    private void copyCurrentNoteToClipboard() {
        String title = titleField.getText().trim();

        if (title.isEmpty() && noteArea.getText().trim().isEmpty()) {
            showWarning("No hay contenido para copiar.");
            return;
        }

        Note temp = new Note();
        temp.id = selectedId == null ? "SIN_GUARDAR" : selectedId;
        temp.client = clientField.getText().trim();
        temp.title = title;
        temp.category = categoryField.getText().trim();
        temp.priority = priorityField.getText().trim();
        temp.device = deviceField.getText().trim();
        temp.contact = contactField.getText().trim();
        temp.content = noteArea.getText().trim();
        temp.createdAt = "";
        temp.updatedAt = now();

        StringSelection selection = new StringSelection(buildNoteText(temp));
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);

        updateStatus("Nota copiada al portapapeles.");
    }

    private String buildNoteText(Note note) {
        StringBuilder sb = new StringBuilder();

        sb.append("============================================================\n");
        sb.append("ZERNYX QUICK NOTES\n");
        sb.append("============================================================\n");
        sb.append("Cliente: ").append(value(note.client)).append("\n");
        sb.append("Titulo: ").append(value(note.title)).append("\n");
        sb.append("Categoria: ").append(value(note.category)).append("\n");
        sb.append("Prioridad: ").append(value(note.priority)).append("\n");
        sb.append("Equipo / IP: ").append(value(note.device)).append("\n");
        sb.append("Contacto: ").append(value(note.contact)).append("\n");
        sb.append("Creado: ").append(value(note.createdAt)).append("\n");
        sb.append("Actualizado: ").append(value(note.updatedAt)).append("\n");
        sb.append("============================================================\n");
        sb.append("NOTA / OBSERVACIONES\n");
        sb.append("============================================================\n");
        sb.append(value(note.content)).append("\n");

        return sb.toString();
    }

    private Note findNoteById(String id) {
        for (Note note : notes) {
            if (note.id.equals(id)) return note;
        }
        return null;
    }

    private void selectRowById(String id) {
        if (id == null) return;

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String rowId = String.valueOf(tableModel.getValueAt(i, 0));
            if (rowId.equals(id)) {
                int viewRow = table.convertRowIndexToView(i);
                if (viewRow >= 0) {
                    table.setRowSelectionInterval(viewRow, viewRow);
                    table.scrollRectToVisible(table.getCellRect(viewRow, 0, true));
                }
                break;
            }
        }
    }

    private String encode(String value) {
        String safe = value == null ? "" : value;
        return Base64.getEncoder().encodeToString(safe.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String value) {
        try {
            byte[] bytes = Base64.getDecoder().decode(value);
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "";
        }
    }

    private String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }

    private String timestampForFile() {
        return new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
    }

    private String sanitizeFileName(String value) {
        String cleaned = value == null ? "nota" : value.trim();
        if (cleaned.isEmpty()) cleaned = "nota";
        return cleaned.replaceAll("[^a-zA-Z0-9-_\\.]", "_");
    }

    private String value(String input) {
        if (input == null || input.trim().isEmpty()) return "-";
        return input;
    }

    private void updateStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Atencion", JOptionPane.WARNING_MESSAGE);
        updateStatus(message);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
        updateStatus(message);
    }

    private static class Note {
        String id;
        String client;
        String title;
        String category;
        String priority;
        String device;
        String contact;
        String content;
        String createdAt;
        String updatedAt;
    }
}