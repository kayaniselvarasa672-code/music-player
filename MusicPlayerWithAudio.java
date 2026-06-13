import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.border.EmptyBorder;
import javazoom.jl.player.Player;
import java.nio.channels.FileChannel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.dnd.*;
import java.util.List;

public class MusicPlayerWithAudio extends JFrame {
    
    private HashMap<String, LinkedList<String>> playlists;
    private HashMap<String, String> songImages;
    private DefaultListModel<String> listModel;

    private JComboBox<String> playlistSelector;
    private JList<String> songList;
    private JLabel albumArtLabel, currentSongLabel, songDurationLabel;
    
    private JButton playButton, nextButton, prevButton, addButton, removeButton, newPlaylistButton, arrangeButton; 
    private JButton sequenceButton, shuffleButton; 
    private JButton removePlaylistButton; 
    private JSlider progressSlider; 

    private Player player;
    private Thread playThread;
    private boolean isPlaying = false;
    private boolean isPaused = false;
    private boolean isDraggingSlider = false; 
    private int currentSongIndex = 0;
    private String currentPlaylistName = "Melody";
    
    
    private boolean isShuffleMode = false; 
    private Queue<Integer> shuffleQueue; 
    
    
    
    private long pauseLocation = 0;
    private long totalFileSize = 0; 
    private FileInputStream fis; 
    private BufferedInputStream bis;
    

    
    private static final String PLAYLISTS_FILE = "playlists.dat";
    private static final String IMAGES_FILE = "songImages.dat";

    
    private static final Color PRIMARY_BG = new Color(20, 30, 40); 
    private static final Color SECONDARY_BG = new Color(230, 230, 250); 
    private static final Color ACCENT_COLOR = new Color(255, 105, 180); 
    private static final Color TEXT_LIGHT = Color.WHITE;
    private static final Color BUTTON_ACTION = new Color(0, 150, 136); 
    private static final Color BUTTON_WARNING = new Color(255, 69, 0);
    private static final Color BUTTON_INFO = new Color(65, 105, 225);
    private static final Font FONT_LARGE = new Font("Segoe UI", Font.BOLD, 10);
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 10);
    private static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 10);

    public MusicPlayerWithAudio() {
        setTitle(" Modern Tamil Music Player ");
        setSize(850, 700); 
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(PRIMARY_BG);

        
        if (!loadData()) {
            initializeData();
        }

        JPanel managementPanel = createManagementPanel();
        JPanel playerPanel = createPlayerPanel(); 

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, managementPanel, playerPanel);
        splitPane.setDividerLocation(350); 
        splitPane.setDividerSize(5);
        splitPane.setForeground(PRIMARY_BG);
        splitPane.setBorder(null);

        add(splitPane, BorderLayout.CENTER);

        setupListeners();
        loadPlaylist(); 

        if (listModel.size() > 0) {
            currentSongIndex = 0;
            updateSongDisplay();
        }

        setVisible(true);
    }

    private void initializeData() {
        playlists = new HashMap<>();
        songImages = new HashMap<>();
        listModel = new DefaultListModel<>();
        shuffleQueue = new LinkedList<>(); 

        
        playlists.put("Melody", new LinkedList<>(Arrays.asList(
            "C:/Users/HP/Desktop/assignements/DSA/songs/marakkavillaye.mp3",
            "C:/Users/HP/Desktop/assignements/DSA/songs/raja raja.mp3",
            "C:/Users/HP/Desktop/assignements/DSA/songs/koondukulla.mp3",
            "C:/Users/HP/Desktop/assignements/DSA/songs/vaa vennila.mp3",
            "C:/Users/HP/Desktop/assignements/DSA/songs/poddu vaitha.mp3"
        )));
        playlists.put("Kuthu", new LinkedList<>(Arrays.asList(
            "C:/Users/HP/Desktop/assignements/DSA/songs/kolaveri.mp3",
            "C:/Users/HP/Desktop/assignements/DSA/songs/kannitheevu.mp3",
            "C:/Users/HP/Desktop/assignements/DSA/songs/machii.mp3",
            "C:/Users/HP/Desktop/assignements/DSA/songs/padichupathan.mp3",
            "C:/Users/HP/Desktop/assignements/DSA/songs/ohhpriya.mp3"
        )));
        playlists.put("Love", new LinkedList<>(Arrays.asList(
            "C:/Users/HP/Desktop/assignements/DSA/songs/thankapoovey.mp3",
            "C:/Users/HP/Desktop/assignements/DSA/songs/usurepokuthu.mp3",
            "C:/Users/HP/Desktop/assignements/DSA/songs/unvilikalil.mp3",
            "C:/Users/HP/Desktop/assignements/DSA/songs/aaruyire.mp3",
            "C:/Users/HP/Desktop/assignements/DSA/songs/anbe en anbe.mp3"
        )));

        
        songImages.put("C:/Users/HP/Desktop/assignements/DSA/songs/raja raja.mp3", "C:/Users/HP/Desktop/assignements/DSA/image/raja.jpeg");
        songImages.put("C:/Users/HP/Desktop/assignements/DSA/songs/koondukulla.mp3", "C:/Users/HP/Desktop/assignements/DSA/image/koondukulla.jpeg");
        songImages.put("C:/Users/HP/Desktop/assignements/DSA/songs/poddu vaitha.mp3", "C:/Users/HP/Desktop/assignements/DSA/image/poddu vaitha.jpeg");
        songImages.put("C:/Users/HP/Desktop/assignements/DSA/songs/vaa vennila.mp3", "C:/Users/HP/Desktop/assignements/DSA/image/spb.jpeg");
        songImages.put("C:/Users/HP/Desktop/assignements/DSA/songs/marakkavillaye.mp3", "C:/Users/HP/Desktop/assignements/DSA/image/tippu.jpeg");
        songImages.put("C:/Users/HP/Desktop/assignements/DSA/songs/kolaveri.mp3", "C:/Users/HP/Desktop/assignements/DSA/image/thanush.jpeg");
        songImages.put("C:/Users/HP/Desktop/assignements/DSA/songs/machii.mp3", "C:/Users/HP/Desktop/assignements/DSA/image/thanush.jpeg");
        songImages.put("C:/Users/HP/Desktop/assignements/DSA/songs/padichupathan.mp3", "C:/Users/HP/Desktop/assignements/DSA/image/shankar.jpeg");
        songImages.put("C:/Users/HP/Desktop/assignements/DSA/songs/ohhpriya.mp3", "C:/Users/HP/Desktop/assignements/DSA/image/vijay.jpeg");
        songImages.put("C:/Users/HP/Desktop/assignements/DSA/songs/kannitheevu.mp3", "C:/Users/HP/Desktop/assignements/DSA/image/kannitheevu.jpeg");
        songImages.put("C:/Users/HP/Desktop/assignements/DSA/songs/thankapoovey.mp3", "C:/Users/HP/Desktop/assignements/DSA/image/Aniruth.jpeg");
        songImages.put("C:/Users/HP/Desktop/assignements/DSA/songs/unvilikalil.mp3", "C:/Users/HP/Desktop/assignements/DSA/image/Aniruth.jpeg");
        songImages.put("C:/Users/HP/Desktop/assignements/DSA/songs/aaruyire.mp3", "C:/Users/HP/Desktop/assignements/DSA/image/aaruyire.jpeg");
        songImages.put("C:/Users/HP/Desktop/assignements/DSA/songs/anbe en anbe.mp3", "C:/Users/HP/Desktop/assignements/DSA/image/anbe en anbe.jpeg");
        songImages.put("C:/Users/HP/Desktop/assignements/DSA/songs/usurepokuthu.mp3", "C:/Users/HP/Desktop/assignements/DSA/image/usurepokuthu.jpeg");

         listModel = new DefaultListModel<>();
        shuffleQueue = new LinkedList<>();

        
        saveData();
    }

    private JPanel createManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(SECONDARY_BG);
        panel.setBorder(new EmptyBorder(15, 10, 10, 10));

          JPanel topControls = new JPanel(new GridLayout(1, 3, 5, 5)); 
          topControls.setBackground(SECONDARY_BG);

        
        playlistSelector = new JComboBox<>(playlists.keySet().toArray(new String[0]));
        playlistSelector.setBackground(ACCENT_COLOR);
        playlistSelector.setForeground(PRIMARY_BG.darker());
        playlistSelector.setFont(FONT_BUTTON);
        topControls.add(playlistSelector);

        
        newPlaylistButton = createUtilityButton("➕ New List", BUTTON_ACTION, TEXT_LIGHT);
        topControls.add(newPlaylistButton);

       
        removePlaylistButton = createUtilityButton("➖ Remove List", new Color(178, 34, 34), TEXT_LIGHT); 
        topControls.add(removePlaylistButton); 

        panel.add(topControls, BorderLayout.NORTH);

        
        songList = new JList<>(listModel);
        songList.setBackground(SECONDARY_BG.brighter());
        songList.setForeground(Color.black);
        songList.setFont(FONT_BUTTON);
        songList.setSelectionBackground(ACCENT_COLOR.darker());
        songList.setSelectionForeground(TEXT_LIGHT);
        
        
        songList.setDragEnabled(true);
        songList.setDropMode(DropMode.INSERT);
        songList.setTransferHandler(new ListTransferHandler());
        
        JScrollPane scrollPane = new JScrollPane(songList);
        scrollPane.setBorder(BorderFactory.createLineBorder(PRIMARY_BG, 2));
        panel.add(scrollPane, BorderLayout.CENTER);

        
        JPanel bottomControls = new JPanel(new GridLayout(5, 1, 5, 5)); 
        bottomControls.setBackground(SECONDARY_BG);
        
        
        addButton = createUtilityButton(" Add New Song", BUTTON_ACTION.darker(), TEXT_LIGHT);
        bottomControls.add(addButton);
        
        
        removeButton = createUtilityButton(" Remove Selected Song", BUTTON_WARNING, TEXT_LIGHT);
        bottomControls.add(removeButton);

        
        arrangeButton = createUtilityButton("↕ Rearrange Songs (Drag & Drop)", BUTTON_INFO, TEXT_LIGHT); 
        bottomControls.add(arrangeButton);
        
        
        sequenceButton = createUtilityButton(" SEQUENCE ACTIVE (Next in Order)", new Color(0, 191, 255), TEXT_LIGHT);
        bottomControls.add(sequenceButton);

        
        shuffleButton = createUtilityButton(" SHUFFLE MODE", new Color(150, 50, 150), TEXT_LIGHT);
        bottomControls.add(shuffleButton);

        panel.add(bottomControls, BorderLayout.SOUTH);
        
        return panel;
    }

    /**
     * Helper to create styled buttons for the main list controls.
     */
    private JButton createUtilityButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setFont(FONT_BUTTON);
        button.setPreferredSize(new Dimension(300, 40)); 
        return button;
    }

    private JPanel createPlayerPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(PRIMARY_BG);
        panel.setBorder(new EmptyBorder(15, 30, 10, 30));

        JLabel titleLabel = new JLabel("NOW PLAYING MUSIC");
        titleLabel.setForeground(new Color(170, 170, 170));
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(15));

        
        albumArtLabel = new JLabel();
        albumArtLabel.setPreferredSize(new Dimension(400, 400)); 
        albumArtLabel.setHorizontalAlignment(SwingConstants.CENTER);
        albumArtLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        albumArtLabel.setBorder(BorderFactory.createLineBorder(SECONDARY_BG, 5));
        panel.add(albumArtLabel);
        panel.add(Box.createVerticalStrut(20));

        
        currentSongLabel = new JLabel("Select a song to play", SwingConstants.CENTER);
        currentSongLabel.setForeground(TEXT_LIGHT);
        currentSongLabel.setFont(FONT_LARGE);
        currentSongLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(currentSongLabel);

        
        songDurationLabel = new JLabel("", SwingConstants.CENTER);
        songDurationLabel.setForeground(new Color(0, 191, 255));
        songDurationLabel.setFont(FONT_SMALL);
        songDurationLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(songDurationLabel);
        panel.add(Box.createVerticalStrut(20));

        
        progressSlider = new JSlider(0, 100, 0);
        progressSlider.setBackground(PRIMARY_BG);
        progressSlider.setForeground(ACCENT_COLOR);
        progressSlider.setAlignmentX(Component.CENTER_ALIGNMENT);
        progressSlider.setMaximumSize(new Dimension(400, 20));
        panel.add(progressSlider);
        panel.add(Box.createVerticalStrut(20));

       
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        buttonPanel.setBackground(PRIMARY_BG);
        
        
        playButton = createPlayerButton("▶ Play"); 
        nextButton = createPlayerButton("⏭ Next");
        prevButton = createPlayerButton("⏮ Prev");
        buttonPanel.add(prevButton);
        buttonPanel.add(playButton);
        buttonPanel.add(nextButton);
        panel.add(buttonPanel);

        return panel;
    }
    
    /**
     * Helper to create styled buttons for the playback controls (Play, Prev, Next).
     */
    private JButton createPlayerButton(String text) {
        JButton button = new JButton(text);
        
        button.setBackground(new Color(0, 191, 255)); 
        
        button.setForeground(Color.BLACK); 
        button.setFocusPainted(false);
        button.setFont(FONT_BUTTON.deriveFont(20f)); 
        return button;
    }

    private void setupListeners() {
        playlistSelector.addActionListener(e -> {
            String sel = (String) playlistSelector.getSelectedItem();
            if (sel != null) {
                currentPlaylistName = sel;
                loadPlaylist();
            }
        });
        
        
        removePlaylistButton.addActionListener(e -> removePlaylist());

        songList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    currentSongIndex = songList.getSelectedIndex();
                    if (currentSongIndex != -1) togglePlayPause(true);
                }
            }
        });

        playButton.addActionListener(e -> togglePlayPause(false));
        nextButton.addActionListener(e -> nextSong());
        prevButton.addActionListener(e -> previousSong());
        addButton.addActionListener(e -> addSong());
        removeButton.addActionListener(e -> removeSong());
        
        sequenceButton.addActionListener(e -> setPlaybackMode(false)); 
        shuffleButton.addActionListener(e -> setPlaybackMode(true));  
        
        newPlaylistButton.addActionListener(e -> createNewPlaylist());
        
        
        arrangeButton.addActionListener(e -> showArrangeInstructions());
        
        
        progressSlider.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                isDraggingSlider = true;
                if (isPlaying) stopMusic(false); 
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isDraggingSlider = false;
                
                if (progressSlider.getValue() >= progressSlider.getMaximum() - 50000) { 
                    stopMusic(true); 
                    playButton.setText("▶ Play");
                    nextSong();
                } else if (listModel.size() > 0 && (isPlaying || isPaused)) {
                    pauseLocation = progressSlider.getValue();
                    togglePlayPause(true); 
                }
            }
        });
        
        progressSlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (progressSlider.getValueIsAdjusting()) {
                    isDraggingSlider = true;
                } else if (isDraggingSlider) {
                    isDraggingSlider = false;
                }
            }
        });
    }
    
    /**
     * Shows instructions on how to rearrange songs using Drag and Drop.
     */
    private void showArrangeInstructions() {
        JOptionPane.showMessageDialog(this, 
            "To rearrange the order of songs:\n" +
            "1. Click and hold the song you want to move.\n" +
            "2. Drag it to the desired position in the list.\n" +
            "3. Release the mouse button.\n\n" +
            "The playlist will be instantly updated!", 
            "Rearrange Songs (Drag & Drop)", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
     private class ListTransferHandler extends TransferHandler {
        private final DataFlavor songFlavor = new DataFlavor(Integer.class, "Song Index");
        private int[] indices = null;

        @Override
        public int getSourceActions(JComponent c) {
            return MOVE; 
        }

        @Override
        protected Transferable createTransferable(JComponent c) {
            indices = songList.getSelectedIndices();
            if (indices == null || indices.length == 0) return null;
            
            final int indexToTransfer = indices[0];

            return new Transferable() {
                @Override
                public DataFlavor[] getTransferDataFlavors() {
                    return new DataFlavor[]{songFlavor};
                }

                @Override
                public boolean isDataFlavorSupported(DataFlavor flavor) {
                    return songFlavor.equals(flavor);
                }

                @Override
                public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException, IOException {
                     if (songFlavor.equals(flavor)) {
                        return indexToTransfer;
                    }
                    throw new UnsupportedFlavorException(flavor);
                }
            };
        }

        @Override
        protected void exportDone(JComponent c, Transferable data, int action) {
            indices = null;
        }
        
        @Override
        public boolean canImport(TransferSupport support) {
            return support.isDataFlavorSupported(songFlavor);
        }

        @Override
        public boolean importData(TransferSupport support) {
            if (!canImport(support)) return false;

            JList.DropLocation dl = (JList.DropLocation) support.getDropLocation();
            int dropIndex = dl.getIndex();
            
            try {
                int dragIndex = (Integer) support.getTransferable().getTransferData(songFlavor);
                
                if (dragIndex == dropIndex || dragIndex == dropIndex - 1) return true;
                
                LinkedList<String> songs = playlists.get(currentPlaylistName);
                if (songs == null) return false;
                
                String movedSongPath = songs.get(dragIndex);
                
                int playingIndexBeforeMove = currentSongIndex;
                boolean wasPlaying = (dragIndex == currentSongIndex);
                
                if (wasPlaying) stopMusic(true); 

                songs.remove(dragIndex);
                
                int newIndex = dropIndex;
                if (dragIndex < dropIndex) {
                     newIndex = dropIndex - 1; 
                }
                
                songs.add(newIndex, movedSongPath);
                
                listModel.clear();
                for (String songPath : songs) {
                    listModel.addElement(new File(songPath).getName().replace(".mp3", ""));
                }
                
                if (wasPlaying) {
                    currentSongIndex = newIndex;
                    togglePlayPause(true); 
                } else {
                    if (dragIndex < playingIndexBeforeMove && newIndex <= playingIndexBeforeMove) {
                        currentSongIndex = playingIndexBeforeMove - 1;
                    } else if (dragIndex > playingIndexBeforeMove && newIndex >= playingIndexBeforeMove) {
                        currentSongIndex = playingIndexBeforeMove + 1;
                    } 
                }

                songList.setSelectedIndex(currentSongIndex);
                updateSongDisplay();

                saveData();
                
                return true;
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Drag and Drop Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
                return false;
            }
        }
    }
    
    private void loadPlaylist() {
        listModel.clear();
        LinkedList<String> songs = playlists.get(currentPlaylistName);
        if (songs != null) {
            for (String songPath : songs) {
                listModel.addElement(new File(songPath).getName().replace(".mp3", ""));
            }
        }
        if (!listModel.isEmpty()) {
            songList.setSelectedIndex(0);
            currentSongIndex = 0;
            updateSongDisplay();
        } else {
             updateSongDisplay();
        }
        
        stopMusic(true);
        pauseLocation = 0;
        
        setPlaybackMode(isShuffleMode); 
    }

    private void updateSongDisplay() {
        if (listModel.isEmpty()) {
            currentSongLabel.setText("No songs in playlist");
            albumArtLabel.setIcon(null);
            albumArtLabel.setText("Select Playlist");
            albumArtLabel.setForeground(TEXT_LIGHT);
            return;
        }

        
        if (currentSongIndex < 0 || currentSongIndex >= playlists.get(currentPlaylistName).size()) {
            currentSongIndex = 0;
        }

        String songPath = playlists.get(currentPlaylistName).get(currentSongIndex);
        String songName = new File(songPath).getName().replace(".mp3", "");
        currentSongLabel.setText(songName);
        
        String mode = isShuffleMode ? "Random Next (Shuffle)" : "Sequence Play";
        songDurationLabel.setText("Playlist: " + currentPlaylistName + " | Mode: " + mode);
        
        songList.setSelectedIndex(currentSongIndex);
        songList.ensureIndexIsVisible(currentSongIndex); 

        String imgPath = songImages.get(songPath);
        if (imgPath != null && new File(imgPath).exists()) {
            ImageIcon icon = new ImageIcon(new ImageIcon(imgPath).getImage().getScaledInstance(400, 400, Image.SCALE_SMOOTH));
            albumArtLabel.setIcon(icon);
            albumArtLabel.setText(null);
        } else {
            albumArtLabel.setIcon(null);
            albumArtLabel.setText("No Album Art");
            albumArtLabel.setForeground(TEXT_LIGHT);
        }
    }

    private void togglePlayPause(boolean forcePlay) {
        if (listModel.isEmpty()) return;
        
        if (forcePlay || (!isPlaying && !isPaused)) { 
            String songPath = playlists.get(currentPlaylistName).get(currentSongIndex);
            playSong(songPath);
            playButton.setText("⏸ Pause");
        } else if (isPlaying) { 
            stopMusic(false); 
            playButton.setText("▶ Play");
        } else if (isPaused) { 
            String songPath = playlists.get(currentPlaylistName).get(currentSongIndex);
            playSong(songPath);
            playButton.setText("⏸ Pause");
        } 
        updateSongDisplay();
    }

    private void playSong(String songPath) {
        if (player != null) player.close();
        if (playThread != null && playThread.isAlive()) playThread.interrupt();
        
        isPaused = false;

        playThread = new Thread(() -> {
            try {
                File songFile = new File(songPath);
                totalFileSize = songFile.length(); 
                
                fis = new FileInputStream(songFile);
                bis = new BufferedInputStream(fis);
                
                if (pauseLocation > 0) {
                    fis.getChannel().position(pauseLocation);  
                } else {
                    fis.getChannel().position(0);
                }
                
                player = new Player(bis);
                isPlaying = true;

                SwingUtilities.invokeLater(() -> {
                    
                    int max = totalFileSize > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) totalFileSize;
                    progressSlider.setMaximum(max);
                    int startVal = pauseLocation > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) pauseLocation;
                    progressSlider.setValue(startVal);
                });

                Thread progressThread = new Thread(() -> {
                    while (isPlaying) {
                        try {
                            Thread.sleep(100);
                            long currentPosition = fis.getChannel().position();
                            
                            if (!isDraggingSlider) { 
                                final int val = currentPosition > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) currentPosition;
                                SwingUtilities.invokeLater(() -> progressSlider.setValue(val));
                            }

                            if (currentPosition >= totalFileSize) break;

                        } catch (InterruptedException | IOException ex) {
                            break;
                        }
                    }
                });
                progressThread.start();

                player.play();

                if (isPlaying) { 
                    isPlaying = false;
                    isPaused = false;
                    pauseLocation = 0;
                    SwingUtilities.invokeLater(() -> progressSlider.setValue(progressSlider.getMaximum()));
                    SwingUtilities.invokeLater(this::nextSong); 
                }

                if (progressThread != null && progressThread.isAlive()) {
                    progressThread.interrupt();
                }

            } catch (Exception ex) {
                if (isPlaying) { 
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Error playing song: " + ex.getMessage()));
                }
                isPlaying = false;
                isPaused = false;
                pauseLocation = 0;
                playButton.setText("▶ Play");
            }
        });
        playThread.start();
    }
    
    private void stopMusic(boolean fullStop) {
        if (isPlaying) {
            isPlaying = false;
            
            if (!fullStop) { 
                try {
                    pauseLocation = fis.getChannel().position();  
                    isPaused = true;
                } catch (Exception e) {
                    pauseLocation = 0;  
                    isPaused = false;
                }
            } else { 
                pauseLocation = 0;
                isPaused = false;
            }

            if (player != null) player.close();
            if (playThread != null && playThread.isAlive()) playThread.interrupt();
        } 
        else if (fullStop) { 
            pauseLocation = 0;
            isPaused = false;
            if (player != null) player.close();
            if (playThread != null && playThread.isAlive()) playThread.interrupt();
        }
    }
    
    private void setPlaybackMode(boolean shuffle) {
        isShuffleMode = shuffle;
        shuffleQueue.clear(); 
        
        if (shuffle) {
            sequenceButton.setBackground(new Color(0, 191, 255).darker());
            shuffleButton.setBackground(new Color(255, 0, 0)); 
            shuffleButton.setText("🔀 SHUFFLE ACTIVE (Next is Random)");
            sequenceButton.setText("Sequence Mode");
        } else {
            sequenceButton.setBackground(new Color(0, 191, 255)); 
            shuffleButton.setBackground(new Color(150, 50, 150)); 
            sequenceButton.setText("✅ SEQUENCE ACTIVE (Next in Order)");
            shuffleButton.setText("Shuffle Mode");
        }
        updateSongDisplay(); 
    }

    private void nextSong() {
        stopMusic(true);
        int listSize = listModel.size();
        if (listSize == 0) return;

        if (isShuffleMode) {
            if (shuffleQueue.isEmpty()) {
                java.util.List<Integer> indices = new java.util.ArrayList<>();
                for (int i = 0; i < listSize; i++) {
                    indices.add(i);
                }
                Collections.shuffle(indices);
                
                for (int index : indices) {
                    shuffleQueue.offer(index);
                }
                
                if (listSize > 1) {
                    if (shuffleQueue.peek() == currentSongIndex) {
                        int skipIndex = shuffleQueue.poll();
                        shuffleQueue.offer(skipIndex);
                    }
                }
                
                currentSongIndex = shuffleQueue.poll();
                
            } else {
                currentSongIndex = shuffleQueue.poll(); 
            }
        } else {
            currentSongIndex++;
            if (currentSongIndex >= listSize) currentSongIndex = 0;
        }

        togglePlayPause(true);  
    }
    
    private void previousSong() {
        stopMusic(true);
        currentSongIndex--;
        if (currentSongIndex < 0) currentSongIndex = listModel.size() - 1;
        togglePlayPause(true);
    }
    
    private void addSong() {
        JComboBox<String> listOptions = new JComboBox<>(playlists.keySet().toArray(new String[0]));
        
        int playlistSelection = JOptionPane.showConfirmDialog(
            this,
            listOptions,  
            "Select Playlist to Add Song To", 
            JOptionPane.OK_CANCEL_OPTION,  
            JOptionPane.QUESTION_MESSAGE
        );

        if (playlistSelection != JOptionPane.OK_OPTION) return;

        String targetPlaylistName = (String) listOptions.getSelectedItem();
        if (targetPlaylistName == null) return; 

        JFileChooser mp3Chooser = new JFileChooser();
        mp3Chooser.setDialogTitle("Select MP3 File to Add to " + targetPlaylistName);
        mp3Chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("MP3 Files", "mp3"));
        
        if (mp3Chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File mp3File = mp3Chooser.getSelectedFile();
        
        playlists.get(targetPlaylistName).add(mp3File.getAbsolutePath());
        
        songImages.put(mp3File.getAbsolutePath(), "C:/Users/HP/Desktop/assignements/DSA/image/music.jpeg"); 
        
        saveData(); 
        
        if (targetPlaylistName.equals(currentPlaylistName)) {
              loadPlaylist();
        } else {
              JOptionPane.showMessageDialog(this, 
                  mp3File.getName().replace(".mp3", "") + 
                  " added to playlist: " + targetPlaylistName, 
                  "Song Added", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void removeSong() {
        int selectedIndex = songList.getSelectedIndex();
        if (selectedIndex < 0) {
            JOptionPane.showMessageDialog(this, "Please select a song to remove.");
            return;
        }

        if (selectedIndex == currentSongIndex) {
            stopMusic(true);
            playButton.setText("▶ Play");
        }

        LinkedList<String> songs = playlists.get(currentPlaylistName);
        String removedSongPath = songs.remove(selectedIndex);
        
        songImages.remove(removedSongPath);
        saveData(); 
        loadPlaylist();
        
        if (selectedIndex < currentSongIndex) {
            currentSongIndex--;
        }
        else if (currentSongIndex >= listModel.size() && !listModel.isEmpty()) {
             currentSongIndex = listModel.size() - 1;
        } else if (listModel.isEmpty()) {
            currentSongIndex = 0;
        }
    }
    
    private void createNewPlaylist() {
        String newName = JOptionPane.showInputDialog(this, "Enter the name for the new playlist:", "Create New Playlist", JOptionPane.PLAIN_MESSAGE);
        
        if (newName != null && !newName.trim().isEmpty()) {
            newName = newName.trim();
            if (playlists.containsKey(newName)) {
                JOptionPane.showMessageDialog(this, "A playlist named '" + newName + "' already exists.", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                playlists.put(newName, new LinkedList<String>());
                
                playlistSelector.addItem(newName);
                
                playlistSelector.setSelectedItem(newName);
                
                saveData(); 
                
                JOptionPane.showMessageDialog(this, "Playlist '" + newName + "' created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    /**
     * The method you provided to remove the selected playlist.
     */
    private void removePlaylist() {
        String playlistToRemove = (String) playlistSelector.getSelectedItem();
        
        if (playlistToRemove == null) {
            JOptionPane.showMessageDialog(this, "No playlist selected.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (playlists.size() <= 1) {
            JOptionPane.showMessageDialog(this, "Cannot remove the last playlist.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to permanently remove the playlist: '" + playlistToRemove + "'?\n" +
            "This will NOT delete the song files.",
            "Confirm Playlist Removal",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
           
            playlists.remove(playlistToRemove);
            
            
            playlistSelector.removeItem(playlistToRemove);

            
            if (!playlists.isEmpty()) {
                currentPlaylistName = playlists.keySet().iterator().next();
                playlistSelector.setSelectedItem(currentPlaylistName);
                loadPlaylist(); 
            } else {
                
                currentPlaylistName = ""; 
                listModel.clear();
                updateSongDisplay();
            }
            
            
            stopMusic(true);
            playButton.setText("▶ Play");
            
            
            saveData();
            
            JOptionPane.showMessageDialog(this, "Playlist '" + playlistToRemove + "' has been successfully removed.", "Playlist Removed", JOptionPane.INFORMATION_MESSAGE);
        }
    }


    

    /**
     * Save playlists and songImages to dis*k.
     */
    @SuppressWarnings("unchecked")
    private void saveData() {
        try (ObjectOutputStream oos1 = new ObjectOutputStream(new FileOutputStream(PLAYLISTS_FILE));
             ObjectOutputStream oos2 = new ObjectOutputStream(new FileOutputStream(IMAGES_FILE))) {
            oos1.writeObject(playlists);
            oos2.writeObject(songImages);
        } catch (Exception e) {
            System.err.println("Error saving data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Load playlists and songImages from disk. Returns true if successfully loaded.
     */
    @SuppressWarnings("unchecked")
    private boolean loadData() {
        boolean loaded = false;
        try (ObjectInputStream ois1 = new ObjectInputStream(new FileInputStream(PLAYLISTS_FILE));
             ObjectInputStream ois2 = new ObjectInputStream(new FileInputStream(IMAGES_FILE))) {
            Object obj1 = ois1.readObject();
            Object obj2 = ois2.readObject();
            if (obj1 instanceof HashMap && obj2 instanceof HashMap) {
                playlists = (HashMap<String, LinkedList<String>>) obj1;
                songImages = (HashMap<String, String>) obj2;
                listModel = new DefaultListModel<>();
                shuffleQueue = new LinkedList<>();
                 loaded = true;
            }
        } catch (Exception e) {
             playlists = new HashMap<>();
            songImages = new HashMap<>();
            listModel = new DefaultListModel<>();
            shuffleQueue = new LinkedList<>();
            loaded = false;
        }
        return loaded;
    }

    
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
             
        }
        SwingUtilities.invokeLater(() -> {
            MusicPlayerWithAudio app = new MusicPlayerWithAudio();
            app.syncPlaylistSelector();
            app.loadPlaylist();
        });
    }

    
    private void syncPlaylistSelector() {
        if (playlistSelector == null) return;
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        for (String name : playlists.keySet()) model.addElement(name);
        playlistSelector.setModel(model);
        if (playlists.containsKey(currentPlaylistName)) {
            playlistSelector.setSelectedItem(currentPlaylistName);
        } else if (!playlists.isEmpty()) {
            currentPlaylistName = playlists.keySet().iterator().next();
            playlistSelector.setSelectedItem(currentPlaylistName);
        }
    }
}
