package net.dzultra.ui_utils_reworked.gui;

import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import net.dzultra.ui_utils_reworked.util.UiPackets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.HashedStack;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.world.inventory.ContainerInput;
import org.jetbrains.annotations.Nullable;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * The "Fabricate Packet" window, with one tab per packet type. Built and updated on the Swing event dispatch thread;
 * the packets themselves are sent on the game thread.
 */
final class FabricatePacketWindow {
    private static final String INVALID_INPUT = "Invalid arguments!";
    private static final String SENT = "Sent successfully!";
    private static final String NOT_CONNECTED = "You must be connected to a server!";

    private FabricatePacketWindow() {
    }

    static void open() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Click Slot", containerClickForm());
        tabs.addTab("Button Click", buttonClickForm());

        JFrame window = new JFrame("Fabricate Packet");
        window.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        window.setContentPane(tabs);
        window.pack();
        window.setMinimumSize(window.getSize());
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    private static JComponent containerClickForm() {
        PacketForm form = new PacketForm();
        JTextField containerId = form.numberField("Sync Id");
        JTextField stateId = form.numberField("Revision");
        JTextField slot = form.numberField("Slot");
        JTextField button = form.numberField("Button");
        JComboBox<ContainerInput> input = form.row("Action", new JComboBox<>(ContainerInput.values()));

        return form.finish(() -> {
            Integer containerIdValue = readInt(containerId, Integer.MIN_VALUE, Integer.MAX_VALUE);
            Integer stateIdValue = readInt(stateId, Integer.MIN_VALUE, Integer.MAX_VALUE);
            Integer slotValue = readInt(slot, Short.MIN_VALUE, Short.MAX_VALUE);
            Integer buttonValue = readInt(button, Byte.MIN_VALUE, Byte.MAX_VALUE);
            ContainerInput inputValue = (ContainerInput) input.getSelectedItem();
            if (containerIdValue == null || stateIdValue == null || slotValue == null || buttonValue == null || inputValue == null) {
                return null;
            }
            // no changed slots and an empty carried item: the server compares them against its own state
            return new ServerboundContainerClickPacket(containerIdValue, stateIdValue, slotValue.shortValue(),
                    buttonValue.byteValue(), inputValue, new Int2ObjectArrayMap<>(), HashedStack.EMPTY);
        });
    }

    private static JComponent buttonClickForm() {
        PacketForm form = new PacketForm();
        JTextField containerId = form.numberField("Sync Id");
        JTextField buttonId = form.numberField("Button Id");

        return form.finish(() -> {
            Integer containerIdValue = readInt(containerId, Integer.MIN_VALUE, Integer.MAX_VALUE);
            Integer buttonIdValue = readInt(buttonId, Integer.MIN_VALUE, Integer.MAX_VALUE);
            if (containerIdValue == null || buttonIdValue == null) {
                return null;
            }
            return new ServerboundContainerButtonClickPacket(containerIdValue, buttonIdValue);
        });
    }

    /** The whole text as an int within [min, max], or null if it is not one. */
    private static @Nullable Integer readInt(JTextField field, int min, int max) {
        try {
            int value = Integer.parseInt(field.getText().trim());
            return value < min || value > max ? null : value;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * A two-column form of labelled inputs, finished by the shared send controls: how often to send, whether to
     * delay, the send button and a status line.
     */
    private static final class PacketForm {
        private static final int STATUS_VISIBLE_MS = 1500;
        private static final Color SUCCESS_COLOR = new Color(0, 130, 0);
        private static final Color FAILURE_COLOR = new Color(180, 0, 0);

        private final JPanel panel = new JPanel(new GridBagLayout());
        private final JLabel status = new JLabel();
        private final Timer statusTimer = new Timer(STATUS_VISIBLE_MS, _ -> status.setText(" "));
        private final List<JTextField> textFields = new ArrayList<>();
        private int rows;

        PacketForm() {
            panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            statusTimer.setRepeats(false);
        }

        JTextField numberField(String label) {
            return numberField(label, "");
        }

        JTextField numberField(String label, String initialText) {
            JTextField field = row(label, new JTextField(initialText, 12));
            textFields.add(field);
            return field;
        }

        <T extends JComponent> T row(String label, T input) {
            GridBagConstraints labelCell = cell(0, rows);
            labelCell.anchor = GridBagConstraints.LINE_START;
            panel.add(new JLabel(label + ":"), labelCell);

            GridBagConstraints inputCell = cell(1, rows);
            inputCell.fill = GridBagConstraints.HORIZONTAL;
            inputCell.weightx = 1;
            panel.add(input, inputCell);

            rows++;
            return input;
        }

        /**
         * Adds the send controls and returns the finished form. {@code packet} reads the inputs and returns the
         * packet to send, or null if an input is invalid.
         */
        JComponent finish(Supplier<@Nullable Packet<?>> packet) {
            JTextField timesToSend = numberField("Times to send", "1");

            JCheckBox delay = new JCheckBox("Delay");
            delay.setToolTipText("Send through the normal path, so the \"Send packets\" and \"Delay packets\" toggles apply");
            JButton send = new JButton("Send");

            ActionListener sendAction = _ -> {
                Packet<?> built = packet.get();
                Integer times = readInt(timesToSend, 1, Integer.MAX_VALUE);
                if (built == null || times == null) {
                    showStatus(false, INVALID_INPUT);
                } else {
                    sendOnGameThread(built, times, delay.isSelected());
                }
            };
            send.addActionListener(sendAction);
            // enter in any field sends as well
            textFields.forEach(field -> field.addActionListener(sendAction));

            JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
            controls.add(send);
            controls.add(Box.createHorizontalStrut(8));
            controls.add(delay);
            GridBagConstraints controlsCell = cell(0, rows++);
            controlsCell.gridwidth = 2;
            controlsCell.anchor = GridBagConstraints.LINE_START;
            controlsCell.insets = new Insets(8, 0, 0, 0);
            panel.add(controls, controlsCell);

            // reserve room for the longest message so the layout does not jump when one appears
            status.setText(NOT_CONNECTED);
            status.setPreferredSize(status.getPreferredSize());
            status.setText(" ");
            GridBagConstraints statusCell = cell(0, rows++);
            statusCell.gridwidth = 2;
            statusCell.anchor = GridBagConstraints.LINE_START;
            panel.add(status, statusCell);

            return panel;
        }

        // "delay" means the normal send path, where the "Send packets" / "Delay packets" toggles apply
        private void sendOnGameThread(Packet<?> packet, int times, boolean delay) {
            Minecraft mc = Minecraft.getInstance();
            mc.execute(() -> {
                ClientPacketListener connection = mc.getConnection();
                if (connection != null) {
                    for (int i = 0; i < times; i++) {
                        if (delay) {
                            connection.send(packet);
                        } else {
                            UiPackets.sendDirectly(connection, packet);
                        }
                    }
                }
                boolean connected = connection != null;
                SwingUtilities.invokeLater(() -> showStatus(connected, connected ? SENT : NOT_CONNECTED));
            });
        }

        private void showStatus(boolean success, String message) {
            status.setForeground(success ? SUCCESS_COLOR : FAILURE_COLOR);
            status.setText(message);
            // restarting means an older message's timer cannot clear a newer one early
            statusTimer.restart();
        }

        private static GridBagConstraints cell(int column, int row) {
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridx = column;
            constraints.gridy = row;
            constraints.insets = new Insets(2, column == 0 ? 0 : 8, 2, 0);
            return constraints;
        }
    }
}
