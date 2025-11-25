package io.github.myueqf.MoeBlockUI;

import net.minecraft.server.MinecraftServer;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.IOException;
import java.io.InputStream;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.AttributeSet;
import com.mojang.logging.LogQueues;

public class ServerGui extends JFrame {
    private final MinecraftServer server;
    private static final String BACKGROUND_IMAGE_PATH = "/GUI.png";
    private JTextArea logArea;
    private Font customFont;
    private Thread consoleUpdateThread;
    private JScrollPane logScrollPane;
    public ServerGui(MinecraftServer server) {
        this.server = server;
        loadCustomFont();
        initializeGUI();
    }

    private void loadCustomFont() {
        try {
            InputStream fontStream = getClass().getResourceAsStream("/font.ttf");
            if (fontStream != null) {
                customFont = Font.createFont(Font.TRUETYPE_FONT, fontStream).deriveFont(16f);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(customFont);
            } else {
                customFont = new Font("Monospaced", Font.PLAIN, 16);
            }
        } catch (IOException | FontFormatException e) {
            customFont = new Font("Monospaced", Font.PLAIN, 16);
        }
    }

    private class BackgroundPanel extends JPanel {
        private Image backgroundImage;
        public BackgroundPanel() {
            try {
                backgroundImage = javax.imageio.ImageIO.read(getClass().getResource(BACKGROUND_IMAGE_PATH));
            } catch (java.io.IOException ignored) {}
            setLayout(null);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }

    private void initializeGUI() {
        setTitle("Minecraft Server");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(640, 384); //窗口大小
        setResizable(false); //锁定窗口大小
        setLocationRelativeTo(null); // 居中显示

        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
        }

        BackgroundPanel backgroundPanel = new BackgroundPanel();

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setBackground(new Color(0, 0, 0, 0));
        logArea.setForeground(Color.decode("#dbb7c2"));
        logArea.setFont(customFont);
        logArea.setCaretColor(Color.WHITE);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setBorder(null); // 移除边框
        logArea.setFocusable(false); // 去掉蓝色边框
        logArea.setHighlighter(null);

        logScrollPane = new JScrollPane(logArea) {
            @Override
            public void paintComponent(Graphics g) {
            }

            @Override
            public void paintBorder(Graphics g) {
            }
        };
        logScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        logScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        logScrollPane.setBorder(null);
        logScrollPane.setOpaque(false);
        logScrollPane.getViewport().setOpaque(false);

        backgroundPanel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateLogAreaBounds();
            }
        });

        backgroundPanel.add(logScrollPane);

        add(backgroundPanel);

        SwingUtilities.invokeLater(this::updateLogAreaBounds);

        setupServerLogCapture();

        start();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                int XwX = JOptionPane.showConfirmDialog(
                        ServerGui.this,
                        "Are you REALLY sure you want to close? QAQ\n(Closing the window will shut down the entire server.)",
                        "Shutdown Confirmation",
                        JOptionPane.YES_NO_OPTION
                );
                if (XwX == JOptionPane.YES_OPTION) {
                    int result = JOptionPane.showConfirmDialog(
                            ServerGui.this,
                            "But... but are you REALLY REALLY sure?",
                            "QAQ",
                            JOptionPane.YES_NO_OPTION
                    );

                    if (result == JOptionPane.YES_OPTION) {
                        server.execute(() -> {
                            try {
                                server.getCommandManager().getDispatcher().execute(
                                        "stop",
                                        server.getCommandSource().withLevel(4)
                                );
                            } catch (Exception ignored) {
                            }
                            new Thread(() -> {
                                try {
                                    Thread.sleep(900);
                                    System.out.println("====== XwX ======");
                                    Thread.sleep(1500);
                                } catch (InterruptedException ignored) {
                                }
                                // 关掉窗口～
                                SwingUtilities.invokeLater(ServerGui.this::dispose);
                            }, "QAQ").start();
                        });
                    }
                }
            }
        });
    }

    private void updateLogAreaBounds() {
        if (logScrollPane != null) {
            Container parent = logScrollPane.getParent();
            if (parent != null) {
                int parentWidth = parent.getWidth();
                int parentHeight = parent.getHeight();
                int x = 36;
                int y = 130;
                int width = parentWidth - 64;
                int height = parentHeight - 160;

                logScrollPane.setBounds(x, y, width, height);
            }
        }
    }

    private void setupServerLogCapture() {
        this.consoleUpdateThread = new Thread(() -> {
            String logMessage;
            while ((logMessage = LogQueues.getNextLogEvent("ServerGuiConsole")) != null) {
                this.appendToConsole(logMessage);
            }
        });
        this.consoleUpdateThread.setDaemon(true);
    }

    public void start() {
        this.consoleUpdateThread.start();
    }

    public void appendToConsole(String message) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> this.appendToConsole(message));
        } else {
            Document document = logArea.getDocument();
            JScrollBar jScrollBar = logScrollPane.getVerticalScrollBar();
            boolean shouldAutoScroll = false;

            if (logScrollPane.getViewport().getView() == logArea) {
                shouldAutoScroll = (double)jScrollBar.getValue() + jScrollBar.getSize().getHeight() +
                        (double)(customFont.getSize() * 4) > (double)jScrollBar.getMaximum();
            }

            try {
                document.insertString(document.getLength(), message + "\n", (AttributeSet)null);
            } catch (BadLocationException ignored) {

            }

            if (shouldAutoScroll) {
                jScrollBar.setValue(Integer.MAX_VALUE);
            }
        }
    }
}