package br.ufsm.poli.csi.redes.swing;

import br.ufsm.poli.csi.redes.model.StatusUsuario;
import br.ufsm.poli.csi.redes.model.Usuario;
import br.ufsm.poli.csi.redes.service.UDPService;
import br.ufsm.poli.csi.redes.service.UDPServiceImpl;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashSet;
import java.util.Set;

public class ChatClientSwing extends JFrame {

    private Usuario meuUsuario;
    private JList<Usuario> listaChat;
    private DefaultListModel<Usuario> dfListModel;
    private JTabbedPane tabbedPane = new JTabbedPane();
    private Set<Usuario> chatsAbertos = new HashSet<>();
    private UDPService udpService = new UDPServiceImpl();
    private Usuario USER_GERAL = new Usuario("Geral", null, null);

    public ChatClientSwing() throws UnknownHostException {
        setLayout(new GridBagLayout());
        setTitle("Chat P2P - Redes de Computadores");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);

        // Centraliza a janela
        final Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        final int x = (screenSize.width - this.getWidth()) / 2;
        final int y = (screenSize.height - this.getHeight()) / 2;
        this.setLocation(x, y);

        // Menu de status
        setJMenuBar(criaMenuStatus());

        // Lista de usuários e abas de chat
        add(new JScrollPane(criaLista()), new GridBagConstraints(0, 0, 1, 1, 0.1, 1, GridBagConstraints.WEST, GridBagConstraints.BOTH, new Insets(0, 0, 0, 0), 0, 0));
        add(tabbedPane, new GridBagConstraints(1, 0, 1, 1, 1, 1, GridBagConstraints.EAST, GridBagConstraints.BOTH, new Insets(0, 0, 0, 0), 0, 0));

        // Permite fechar abas com botão direito
        tabbedPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON3) {
                    int tab = tabbedPane.getUI().tabForCoordinate(tabbedPane, e.getX(), e.getY());
                    if (tab > 0) { // Não fecha o chat geral
                        JPopupMenu popupMenu = new JPopupMenu();
                        JMenuItem item = new JMenuItem("Fechar");
                        item.addActionListener(ev -> {
                            PainelChatPVT painel = (PainelChatPVT) tabbedPane.getComponentAt(tab);
                            tabbedPane.remove(tab);
                            chatsAbertos.remove(painel.getUsuario());
                        });
                        popupMenu.add(item);
                        popupMenu.show(e.getComponent(), e.getX(), e.getY());
                    }
                }
            }
        });

        // Cria usuário local
        String nomeUsuario = JOptionPane.showInputDialog(this, "Digite seu nome de usuario: ");
        this.meuUsuario = new Usuario(nomeUsuario, StatusUsuario.DISPONIVEL, InetAddress.getLocalHost());

        // Inicializa UDPService
        udpService.usuarioAlterado(meuUsuario);
        udpService.addListenerMensagem(new MensagemListener(tabbedPane));
        udpService.addListenerUsuario(new UsuarioListener(dfListModel));

        setVisible(true);
    }

    private JMenuBar criaMenuStatus() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Status");
        ButtonGroup group = new ButtonGroup();

        for (StatusUsuario status : StatusUsuario.values()) {
            JRadioButtonMenuItem rbMenuItem = new JRadioButtonMenuItem(status.name());
            if (status == StatusUsuario.DISPONIVEL) rbMenuItem.setSelected(true);
            rbMenuItem.addActionListener(e -> {
                this.meuUsuario.setStatus(status);
                udpService.usuarioAlterado(meuUsuario);
            });
            group.add(rbMenuItem);
            menu.add(rbMenuItem);
        }
        menuBar.add(menu);
        return menuBar;
    }

    private JComponent criaLista() {
        dfListModel = new DefaultListModel<>();
        listaChat = new JList<>(dfListModel);

        listaChat.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int index = listaChat.locationToIndex(evt.getPoint());
                    Usuario user = dfListModel.getElementAt(index);
                    if (chatsAbertos.add(user)) {
                        tabbedPane.add(user.toString(), new PainelChatPVT(user, false, udpService, meuUsuario));
                    }
                }
            }
        });

        // Adiciona chat geral
        chatsAbertos.add(USER_GERAL);
        tabbedPane.add("Geral", new PainelChatPVT(USER_GERAL, true, udpService, meuUsuario));
        return listaChat;
    }
}